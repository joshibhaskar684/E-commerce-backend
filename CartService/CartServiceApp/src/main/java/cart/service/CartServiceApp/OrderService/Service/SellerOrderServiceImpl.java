package cart.service.CartServiceApp.OrderService.Service;

import cart.service.CartServiceApp.OrderService.DTO.SellerCancelOrderRequestDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderPageDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderResponseDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderStatsDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerUpdateOrderStatusRequestDTO;
import cart.service.CartServiceApp.OrderService.Entity.Order_Items;
import cart.service.CartServiceApp.OrderService.Entity.Order_Status_History;
import cart.service.CartServiceApp.OrderService.Entity.Orders;
import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;
import cart.service.CartServiceApp.OrderService.Enums.UpdatedByRole;
import cart.service.CartServiceApp.OrderService.Mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import static cart.service.CartServiceApp.OrderService.Enums.OrderStatus.*;

@Service
@RequiredArgsConstructor
public class SellerOrderServiceImpl implements SellerOrderService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_REMARKS_LENGTH = 500;
    private static final int MIN_CANCEL_REASON_LENGTH = 5;

    // Fulfilment steps a seller may take from each status. Cancelling has its own endpoint.
    // RETURN_REQUESTED -> DELIVERED is how a seller rejects a return request.
    private static final Map<OrderStatus, Set<OrderStatus>> SELLER_TRANSITIONS = Map.of(
            PLACED, EnumSet.of(CONFIRMED),
            CONFIRMED, EnumSet.of(PROCESSING, PACKED),
            PROCESSING, EnumSet.of(PACKED),
            PACKED, EnumSet.of(SHIPPED),
            SHIPPED, EnumSet.of(OUT_FOR_DELIVERY, DELIVERED),
            OUT_FOR_DELIVERY, EnumSet.of(DELIVERED),
            RETURN_REQUESTED, EnumSet.of(RETURN_APPROVED, DELIVERED),
            RETURN_APPROVED, EnumSet.of(RETURNED)
    );

    // Once an order has left the seller it can no longer be cancelled by them
    private static final Set<OrderStatus> SELLER_CANCELLABLE = EnumSet.of(PLACED, CONFIRMED, PROCESSING, PACKED);

    private final MongoTemplate mongoTemplate;
    private final OrderMapper orderMapper;

    @Override
    public SellerOrderPageDTO getOrders(Long sellerId, List<OrderStatus> statuses, String search, int pageno, int pagesize) {
        int page = Math.max(pageno, 0);
        int size = Math.min(Math.max(pagesize, 1), MAX_PAGE_SIZE);

        List<Criteria> filters = new ArrayList<>();
        filters.add(Criteria.where("items.sellerId").is(sellerId));
        if (statuses != null && !statuses.isEmpty()) {
            filters.add(Criteria.where("orderStatus").in(statuses.stream().map(Enum::name).toList()));
        }
        if (search != null && !search.isBlank()) {
            String pattern = Pattern.quote(search.trim());
            filters.add(new Criteria().orOperator(
                    Criteria.where("orderNumber").regex(pattern, "i"),
                    Criteria.where("addressSnapshot.fullName").regex(pattern, "i")
            ));
        }
        Criteria criteria = new Criteria().andOperator(filters);

        long total = mongoTemplate.count(new Query(criteria), Orders.class);
        Query pageQuery = new Query(criteria)
                .with(Sort.by(Sort.Direction.DESC, "createdAt"))
                .skip((long) page * size)
                .limit(size);

        List<SellerOrderResponseDTO> content = mongoTemplate.find(pageQuery, Orders.class).stream()
                .map(order -> toSellerDTO(order, sellerId, false))
                .toList();

        return SellerOrderPageDTO.builder()
                .content(content)
                .pageno(page)
                .pagesize(size)
                .totalElements(total)
                .totalPages((int) Math.ceil((double) total / size))
                .build();
    }

    @Override
    public SellerOrderStatsDTO getStats(Long sellerId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("items.sellerId").is(sellerId)),
                Aggregation.group("orderStatus").count().as("count")
        );

        Map<String, Long> counts = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status.name(), 0L);
        }
        long total = 0;
        for (Document row : mongoTemplate.aggregate(aggregation, Orders.class, Document.class)) {
            Object status = row.get("_id");
            long count = ((Number) row.get("count")).longValue();
            if (status != null) {
                counts.put(status.toString(), count);
            }
            total += count;
        }

        // Amounts are summed in Java because BigDecimal may be stored as strings in Mongo
        Query delivered = new Query(Criteria.where("items.sellerId").is(sellerId)
                .and("orderStatus").is(DELIVERED.name()));
        delivered.fields().include("items");
        BigDecimal revenue = mongoTemplate.find(delivered, Orders.class).stream()
                .map(order -> sellerSubtotal(sellerItems(order, sellerId)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return SellerOrderStatsDTO.builder()
                .totalOrders(total)
                .countsByStatus(counts)
                .deliveredRevenue(revenue)
                .build();
    }

    @Override
    public SellerOrderResponseDTO getOrder(Long sellerId, String orderId) {
        return toSellerDTO(findSellerOrderOrThrow(sellerId, orderId), sellerId, true);
    }

    @Override
    public SellerOrderResponseDTO updateOrderStatus(Long sellerId, Long userId, String orderId,
                                                    SellerUpdateOrderStatusRequestDTO request) {
        if (request == null || request.getNewStatus() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New order status is required");
        }
        OrderStatus next = request.getNewStatus();
        if (next == CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use the cancel action to cancel an order");
        }
        String remarks = normaliseRemarks(request.getRemarks());

        Orders order = findSellerOrderOrThrow(sellerId, orderId);
        ensureSellerOwnsWholeOrder(order, sellerId);
        OrderStatus current = currentStatus(order);

        if (!SELLER_TRANSITIONS.getOrDefault(current, Set.of()).contains(next)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order cannot move from " + current + " to " + next);
        }
        if (current == RETURN_REQUESTED && next == DELIVERED && remarks == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A reason is required to reject a return");
        }

        Orders updated = applyStatusChange(order, current, next, remarks, userId);
        return toSellerDTO(updated, sellerId, true);
    }

    @Override
    public SellerOrderResponseDTO cancelOrder(Long sellerId, Long userId, String orderId,
                                              SellerCancelOrderRequestDTO request) {
        String reason = normaliseRemarks(request != null ? request.getReason() : null);
        if (reason == null || reason.length() < MIN_CANCEL_REASON_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Please give a cancellation reason of at least " + MIN_CANCEL_REASON_LENGTH + " characters");
        }

        Orders order = findSellerOrderOrThrow(sellerId, orderId);
        ensureSellerOwnsWholeOrder(order, sellerId);
        OrderStatus current = currentStatus(order);

        if (!SELLER_CANCELLABLE.contains(current)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order cannot be cancelled once it is " + current);
        }

        Orders updated = applyStatusChange(order, current, CANCELLED, reason, userId);
        return toSellerDTO(updated, sellerId, true);
    }

    /**
     * Writes the new status only if the order is still in the status we validated against,
     * so two concurrent updates cannot both succeed.
     */
    private Orders applyStatusChange(Orders order, OrderStatus current, OrderStatus next, String remarks, Long userId) {
        Instant now = Instant.now();
        Order_Status_History history = new Order_Status_History(
                UUID.randomUUID().toString(),
                current.name(),
                next.name(),
                remarks,
                userId,
                UpdatedByRole.SELLER.name(),
                now
        );

        Query query = new Query(Criteria.where("id").is(order.getId()).and("orderStatus").is(current.name()));
        Update update = new Update()
                .set("orderStatus", next.name())
                .set("updatedAt", now)
                .push("statusHistory", history);

        Orders updated = mongoTemplate.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true), Orders.class);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This order was updated by someone else. Refresh and try again.");
        }
        return updated;
    }

    /**
     * Returns 404 both when the order does not exist and when it has none of this seller's items,
     * so sellers cannot probe for other sellers' orders.
     */
    private Orders findSellerOrderOrThrow(Long sellerId, String orderId) {
        Orders order = mongoTemplate.findById(orderId, Orders.class);
        if (order == null || sellerItems(order, sellerId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return order;
    }

    private void ensureSellerOwnsWholeOrder(Orders order, Long sellerId) {
        if (isSharedOrder(order, sellerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This order includes items from other sellers, so its status is managed by the marketplace");
        }
    }

    private OrderStatus currentStatus(Orders order) {
        try {
            return OrderStatus.valueOf(order.getOrderStatus());
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order has an unknown status: " + order.getOrderStatus());
        }
    }

    private String normaliseRemarks(String remarks) {
        if (remarks == null || remarks.isBlank()) {
            return null;
        }
        String trimmed = remarks.trim();
        if (trimmed.length() > MAX_REMARKS_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Remarks must be at most " + MAX_REMARKS_LENGTH + " characters");
        }
        return trimmed;
    }

    private SellerOrderResponseDTO toSellerDTO(Orders order, Long sellerId, boolean includeHistory) {
        List<Order_Items> items = sellerItems(order, sellerId);
        boolean shared = isSharedOrder(order, sellerId);

        List<String> nextStatuses = Collections.emptyList();
        boolean cancellable = false;
        if (!shared) {
            try {
                OrderStatus current = OrderStatus.valueOf(order.getOrderStatus());
                nextStatuses = SELLER_TRANSITIONS.getOrDefault(current, Set.of()).stream()
                        .sorted()
                        .map(Enum::name)
                        .toList();
                cancellable = SELLER_CANCELLABLE.contains(current);
            } catch (IllegalArgumentException | NullPointerException ignored) {
                // Unknown status: offer no actions
            }
        }

        return SellerOrderResponseDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .orderStatus(order.getOrderStatus())
                .paymentStatus(order.getPaymentStatus())
                .paymentMethod(order.getPaymentMethod())
                .addressSnapshot(orderMapper.toAddressSnapshotDTO(order.getAddressSnapshot()))
                .items(orderMapper.toOrderItemResponseDTOList(items))
                .itemCount(items.stream().map(Order_Items::getQuantity).filter(Objects::nonNull).reduce(0, Integer::sum))
                .sellerSubtotal(sellerSubtotal(items))
                .sharedOrder(shared)
                .allowedNextStatuses(nextStatuses)
                .cancellable(cancellable)
                .statusHistory(includeHistory ? orderMapper.toStatusHistoryDTOList(order.getStatusHistory()) : null)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private List<Order_Items> sellerItems(Orders order, Long sellerId) {
        if (order.getItems() == null) {
            return Collections.emptyList();
        }
        return order.getItems().stream()
                .filter(item -> item != null && sellerId.equals(item.getSellerId()))
                .toList();
    }

    private boolean isSharedOrder(Orders order, Long sellerId) {
        return order.getItems() != null && order.getItems().stream()
                .anyMatch(item -> item != null && !sellerId.equals(item.getSellerId()));
    }

    private BigDecimal sellerSubtotal(List<Order_Items> items) {
        return items.stream()
                .map(item -> {
                    if (item.getSubtotal() != null) {
                        return item.getSubtotal();
                    }
                    if (item.getPrice() != null && item.getQuantity() != null) {
                        return item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    }
                    return BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
