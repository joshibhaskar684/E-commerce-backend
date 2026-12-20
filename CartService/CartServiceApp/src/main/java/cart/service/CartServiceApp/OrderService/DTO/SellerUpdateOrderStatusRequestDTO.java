package cart.service.CartServiceApp.OrderService.DTO;

import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellerUpdateOrderStatusRequestDTO {
    private OrderStatus newStatus;
    private String remarks;
}
