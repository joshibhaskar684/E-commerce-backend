package cart.service.CartServiceApp.OrderService.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Order as seen by a seller: only that seller's items and totals,
 * plus the status actions the seller is allowed to take next.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellerOrderResponseDTO {
    private String id;
    private String orderNumber;
    private String orderStatus;
    private String paymentStatus;
    private String paymentMethod;
    private OrderAddressSnapshotDTO addressSnapshot;
    private List<OrderItemResponseDTO> items;
    private Integer itemCount;
    private BigDecimal sellerSubtotal;
    // True when the order also holds items from other sellers. Status is order-level,
    // so a seller cannot change it without affecting those sellers.
    private boolean sharedOrder;
    private List<String> allowedNextStatuses;
    private boolean cancellable;
    private List<OrderStatusHistoryDTO> statusHistory;
    private Instant createdAt;
    private Instant updatedAt;
}
