package cart.service.CartServiceApp.OrderService.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDTO {

    private String id;
    private String orderNumber;
    private Long userId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal shippingCharge;
    private BigDecimal taxAmount;
    private BigDecimal finalAmount;
    private String orderStatus;
    private String paymentStatus;
    private String paymentMethod;
    private String paymentId;
    private Long shippingAddressId;
    private OrderAddressSnapshotDTO addressSnapshot;
    private List<OrderItemResponseDTO> items;
    private List<OrderStatusHistoryDTO> statusHistory;
    private Instant createdAt;
    private Instant updatedAt;
}

