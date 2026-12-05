package cart.service.CartServiceApp.OrderService.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderRequestDTO {

    private Long userId;
    private BigDecimal discountAmount;
    private BigDecimal shippingCharge;
    private BigDecimal taxAmount;
    private String paymentMethod;
    private String paymentId;
    private Long shippingAddressId;
    private OrderAddressSnapshotDTO addressSnapshot;
    private List<OrderItemRequestDTO> items;
    private String remarks;
}

