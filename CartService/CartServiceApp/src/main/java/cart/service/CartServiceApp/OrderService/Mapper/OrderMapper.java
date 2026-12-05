package cart.service.CartServiceApp.OrderService.Mapper;

import cart.service.CartServiceApp.OrderService.DTO.*;
import cart.service.CartServiceApp.OrderService.Entity.Order_Address_Snapshot;
import cart.service.CartServiceApp.OrderService.Entity.Order_Items;
import cart.service.CartServiceApp.OrderService.Entity.Order_Status_History;
import cart.service.CartServiceApp.OrderService.Entity.Orders;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
public class OrderMapper {

    /**
     * Maps a CreateOrderRequestDTO to an Orders entity (items, address snapshot, and initial fields).
     */
    public Orders toOrderEntity(CreateOrderRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Orders order = new Orders();
        order.setUserId(dto.getUserId());
        order.setDiscountAmount(defaultZero(dto.getDiscountAmount()));
        order.setShippingCharge(defaultZero(dto.getShippingCharge()));
        order.setTaxAmount(defaultZero(dto.getTaxAmount()));
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setPaymentId(dto.getPaymentId());
        order.setShippingAddressId(dto.getShippingAddressId());
        order.setAddressSnapshot(toAddressSnapshotEntity(dto.getAddressSnapshot()));
        order.setItems(toOrderItemEntityList(dto.getItems()));
        return order;
    }

    /**
     * Maps an Orders entity to OrderResponseDTO.
     */
    public OrderResponseDTO toOrderResponseDTO(Orders order) {
        if (order == null) {
            return null;
        }
        return OrderResponseDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount())
                .shippingCharge(order.getShippingCharge())
                .taxAmount(order.getTaxAmount())
                .finalAmount(order.getFinalAmount())
                .orderStatus(order.getOrderStatus())
                .paymentStatus(order.getPaymentStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentId(order.getPaymentId())
                .shippingAddressId(order.getShippingAddressId())
                .addressSnapshot(toAddressSnapshotDTO(order.getAddressSnapshot()))
                .items(toOrderItemResponseDTOList(order.getItems()))
                .statusHistory(toStatusHistoryDTOList(order.getStatusHistory()))
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    /**
     * Maps a list of Orders entities to a list of OrderResponseDTOs.
     */
    public List<OrderResponseDTO> toOrderResponseDTOList(List<Orders> orders) {
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyList();
        }
        return orders.stream()
                .map(this::toOrderResponseDTO)
                .toList();
    }

    /**
     * Maps OrderAddressSnapshotDTO to Order_Address_Snapshot entity.
     */
    public Order_Address_Snapshot toAddressSnapshotEntity(OrderAddressSnapshotDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Order_Address_Snapshot(
                dto.getAddressId(),
                dto.getFullName(),
                dto.getPhoneNumber(),
                dto.getAlternatePhoneNumber(),
                dto.getHouseNumber(),
                dto.getStreet(),
                dto.getLandmark(),
                dto.getCity(),
                dto.getDistrict(),
                dto.getState(),
                dto.getCountry(),
                dto.getPincode(),
                dto.getAddressType(),
                dto.getFullAddress()
        );
    }

    /**
     * Maps Order_Address_Snapshot entity to OrderAddressSnapshotDTO.
     */
    public OrderAddressSnapshotDTO toAddressSnapshotDTO(Order_Address_Snapshot entity) {
        if (entity == null) {
            return null;
        }
        return OrderAddressSnapshotDTO.builder()
                .addressId(entity.getAddressId())
                .fullName(entity.getFullName())
                .phoneNumber(entity.getPhoneNumber())
                .alternatePhoneNumber(entity.getAlternatePhoneNumber())
                .houseNumber(entity.getHouseNumber())
                .street(entity.getStreet())
                .landmark(entity.getLandmark())
                .city(entity.getCity())
                .district(entity.getDistrict())
                .state(entity.getState())
                .country(entity.getCountry())
                .pincode(entity.getPincode())
                .addressType(entity.getAddressType())
                .fullAddress(entity.getFullAddress())
                .build();
    }

    /**
     * Maps OrderItemRequestDTO to Order_Items entity.
     */
    public Order_Items toOrderItemEntity(OrderItemRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        BigDecimal price = defaultZero(dto.getPrice());
        int qty = dto.getQuantity() != null ? dto.getQuantity() : 1;
        BigDecimal discount = defaultZero(dto.getDiscountAmount());
        BigDecimal subtotal = dto.getSubtotal() != null
                ? dto.getSubtotal()
                : price.multiply(BigDecimal.valueOf(qty)).subtract(discount);

        Order_Items item = new Order_Items();
        item.setId(UUID.randomUUID().toString());
        item.setProductId(dto.getProductId());
        item.setSellerId(dto.getSellerId());
        item.setShopId(dto.getShopId());
        item.setProductName(dto.getProductName());
        item.setProductImages(dto.getProductImages());
        item.setColor(dto.getColor());
        item.setPrice(price);
        item.setOriginalPrice(dto.getOriginalPrice());
        item.setQuantity(qty);
        item.setDiscountAmount(discount);
        item.setSubtotal(subtotal);
        item.setCreatedAt(Instant.now());
        return item;
    }

    /**
     * Maps a list of OrderItemRequestDTOs to Order_Items entities.
     */
    public List<Order_Items> toOrderItemEntityList(List<OrderItemRequestDTO> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
                .map(this::toOrderItemEntity)
                .toList();
    }

    /**
     * Maps Order_Items entity to OrderItemResponseDTO.
     */
    public OrderItemResponseDTO toOrderItemResponseDTO(Order_Items item) {
        if (item == null) {
            return null;
        }
        return OrderItemResponseDTO.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .sellerId(item.getSellerId())
                .shopId(item.getShopId())
                .productName(item.getProductName())
                .productImages(item.getProductImages())
                .color(item.getColor())
                .price(item.getPrice())
                .originalPrice(item.getOriginalPrice())
                .quantity(item.getQuantity())
                .discountAmount(item.getDiscountAmount())
                .subtotal(item.getSubtotal())
                .createdAt(item.getCreatedAt())
                .build();
    }

    /**
     * Maps a list of Order_Items entities to OrderItemResponseDTOs.
     */
    public List<OrderItemResponseDTO> toOrderItemResponseDTOList(List<Order_Items> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
                .map(this::toOrderItemResponseDTO)
                .toList();
    }

    /**
     * Maps Order_Status_History entity to OrderStatusHistoryDTO.
     */
    public OrderStatusHistoryDTO toStatusHistoryDTO(Order_Status_History history) {
        if (history == null) {
            return null;
        }
        return OrderStatusHistoryDTO.builder()
                .id(history.getId())
                .oldStatus(history.getOldStatus())
                .newStatus(history.getNewStatus())
                .remarks(history.getRemarks())
                .updatedBy(history.getUpdatedBy())
                .updatedByRole(history.getUpdatedByRole())
                .changedAt(history.getChangedAt())
                .build();
    }

    /**
     * Maps a list of Order_Status_History entities to OrderStatusHistoryDTOs.
     */
    public List<OrderStatusHistoryDTO> toStatusHistoryDTOList(List<Order_Status_History> histories) {
        if (histories == null || histories.isEmpty()) {
            return Collections.emptyList();
        }
        return histories.stream()
                .map(this::toStatusHistoryDTO)
                .toList();
    }

    /**
     * Maps OrderStatusHistoryDTO to Order_Status_History entity.
     */
    public Order_Status_History toStatusHistoryEntity(OrderStatusHistoryDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Order_Status_History(
                dto.getId() != null ? dto.getId() : UUID.randomUUID().toString(),
                dto.getOldStatus(),
                dto.getNewStatus(),
                dto.getRemarks(),
                dto.getUpdatedBy(),
                dto.getUpdatedByRole(),
                dto.getChangedAt() != null ? dto.getChangedAt() : Instant.now()
        );
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}

