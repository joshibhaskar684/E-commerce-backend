package cart.service.CartServiceApp.OrderService.Service;

import cart.service.CartServiceApp.OrderService.DTO.*;
import cart.service.CartServiceApp.OrderService.Entity.Order_Items;
import cart.service.CartServiceApp.OrderService.Entity.Order_Status_History;
import cart.service.CartServiceApp.OrderService.Entity.Orders;
import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;
import cart.service.CartServiceApp.OrderService.Enums.UpdatedByRole;
import cart.service.CartServiceApp.OrderService.Mapper.OrderMapper;
import cart.service.CartServiceApp.OrderService.Repository.OrdersRepository;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository ordersRepository;
    private final OrderMapper orderMapper;
    private final OrderItemSellerResolver sellerResolver;

    @Override
    public OrderResponseDTO createOrder(Long userId, CreateOrderRequestDTO request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        Orders order = orderMapper.toOrderEntity(request);
        // Seller and shop come from the catalogue, not the request, so orders reach the right seller
        sellerResolver.assignSellers(order.getItems());
        Long effectiveUserId = userId != null ? userId : request.getUserId();
        order.setUserId(effectiveUserId);
        order.setOrderNumber(generateUniqueOrderNumber());

        BigDecimal totalAmount = order.getItems().stream()
                .map(Order_Items::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = defaultZero(order.getDiscountAmount());
        BigDecimal shipping = defaultZero(order.getShippingCharge());
        BigDecimal tax = defaultZero(order.getTaxAmount());
        BigDecimal finalAmount = totalAmount.subtract(discount).add(shipping).add(tax);

        order.setTotalAmount(totalAmount);
        order.setFinalAmount(finalAmount);
        order.setOrderStatus(OrderStatus.PLACED.name());
        order.setPaymentStatus(PaymentStatus.PENDING.name());

        Instant now = Instant.now();
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        Order_Status_History initialHistory = new Order_Status_History(
                UUID.randomUUID().toString(),
                null,
                OrderStatus.PLACED.name(),
                request.getRemarks() != null ? request.getRemarks() : "Order placed",
                effectiveUserId,
                UpdatedByRole.USER.name(),
                now
        );
        List<Order_Status_History> historyList = new ArrayList<>();
        historyList.add(initialHistory);
        order.setStatusHistory(historyList);

        Orders savedOrder = ordersRepository.save(order);
        return orderMapper.toOrderResponseDTO(savedOrder);
    }

    @Override
    public OrderResponseDTO getOrderById(String orderId) {
        Orders order = findOrderOrThrow(orderId);
        return orderMapper.toOrderResponseDTO(order);
    }

    @Override
    public OrderResponseDTO getOrderByOrderNumber(String orderNumber) {
        Orders order = ordersRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with orderNumber: " + orderNumber));
        return orderMapper.toOrderResponseDTO(order);
    }

    @Override
    public List<OrderResponseDTO> getOrdersByUserId(Long userId) {
        return orderMapper.toOrderResponseDTOList(ordersRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    @Override
    public List<OrderResponseDTO> getOrdersByUserIdAndStatus(Long userId, OrderStatus status) {
        return orderMapper.toOrderResponseDTOList(
                ordersRepository.findByUserIdAndOrderStatus(userId, status.name())
        );
    }

    @Override
    public List<OrderResponseDTO> getOrdersByStatus(OrderStatus status) {
        return orderMapper.toOrderResponseDTOList(ordersRepository.findByOrderStatus(status.name()));
    }

    @Override
    public List<OrderResponseDTO> getOrdersByPaymentStatus(PaymentStatus paymentStatus) {
        return orderMapper.toOrderResponseDTOList(ordersRepository.findByPaymentStatus(paymentStatus.name()));
    }

    @Override
    public List<OrderResponseDTO> getOrdersBySellerId(Long sellerId) {
        return orderMapper.toOrderResponseDTOList(ordersRepository.findByItemsSellerId(sellerId));
    }

    @Override
    public List<OrderResponseDTO> getOrdersByShopId(Long shopId) {
        return orderMapper.toOrderResponseDTOList(ordersRepository.findByItemsShopId(shopId));
    }

    @Override
    public OrderResponseDTO updateOrderStatus(String orderId, UpdateOrderStatusRequestDTO request) {
        if (request == null || request.getNewStatus() == null) {
            throw new IllegalArgumentException("New order status is required");
        }

        Orders order = findOrderOrThrow(orderId);
        String oldStatus = order.getOrderStatus();
        String newStatus = request.getNewStatus().name();

        order.setOrderStatus(newStatus);
        Instant now = Instant.now();
        order.setUpdatedAt(now);

        List<Order_Status_History> historyList = order.getStatusHistory() != null
                ? new ArrayList<>(order.getStatusHistory())
                : new ArrayList<>();

        historyList.add(new Order_Status_History(
                UUID.randomUUID().toString(),
                oldStatus,
                newStatus,
                request.getRemarks(),
                request.getUpdatedBy(),
                request.getUpdatedByRole() != null ? request.getUpdatedByRole().name() : UpdatedByRole.SYSTEM.name(),
                now
        ));
        order.setStatusHistory(historyList);

        return orderMapper.toOrderResponseDTO(ordersRepository.save(order));
    }

    @Override
    public OrderResponseDTO updatePaymentDetails(String orderId, UpdatePaymentDetailsRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Payment details request is required");
        }

        Orders order = findOrderOrThrow(orderId);
        if (request.getPaymentStatus() != null) {
            order.setPaymentStatus(request.getPaymentStatus().name());
        }
        if (request.getPaymentMethod() != null) {
            order.setPaymentMethod(request.getPaymentMethod().name());
        }
        if (request.getPaymentId() != null) {
            order.setPaymentId(request.getPaymentId());
        }
        order.setUpdatedAt(Instant.now());

        return orderMapper.toOrderResponseDTO(ordersRepository.save(order));
    }

    @Override
    public OrderResponseDTO cancelOrder(String orderId, Long userId, String remarks) {
        Orders order = findOrderOrThrow(orderId);
        if (userId != null && order.getUserId() != null && !order.getUserId().equals(userId)) {
            throw new RuntimeException("User is not authorized to cancel this order");
        }
        if (OrderStatus.DELIVERED.name().equals(order.getOrderStatus())
                || OrderStatus.CANCELLED.name().equals(order.getOrderStatus())) {
            throw new IllegalStateException("Order cannot be cancelled in status: " + order.getOrderStatus());
        }

        UpdateOrderStatusRequestDTO statusRequest = UpdateOrderStatusRequestDTO.builder()
                .newStatus(OrderStatus.CANCELLED)
                .remarks(remarks != null ? remarks : "Cancelled by user")
                .updatedBy(userId)
                .updatedByRole(UpdatedByRole.USER)
                .build();

        return updateOrderStatus(orderId, statusRequest);
    }

    @Override
    public List<OrderItemResponseDTO> getOrderItems(String orderId) {
        Orders order = findOrderOrThrow(orderId);
        return orderMapper.toOrderItemResponseDTOList(order.getItems());
    }

    @Override
    public OrderAddressSnapshotDTO getOrderAddress(String orderId) {
        Orders order = findOrderOrThrow(orderId);
        return orderMapper.toAddressSnapshotDTO(order.getAddressSnapshot());
    }

    @Override
    public List<OrderStatusHistoryDTO> getOrderStatusHistory(String orderId) {
        Orders order = findOrderOrThrow(orderId);
        return orderMapper.toStatusHistoryDTOList(order.getStatusHistory());
    }

    @Override
    public long countUserOrders(Long userId) {
        return ordersRepository.countByUserId(userId);
    }

    @Override
    public void deleteOrder(String orderId) {
        Orders order = findOrderOrThrow(orderId);
        ordersRepository.delete(order);
    }

    private Orders findOrderOrThrow(String orderId) {
        return ordersRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }

    private String generateUniqueOrderNumber() {
        String orderNumber;
        do {
            orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (ordersRepository.existsByOrderNumber(orderNumber));
        return orderNumber;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}

