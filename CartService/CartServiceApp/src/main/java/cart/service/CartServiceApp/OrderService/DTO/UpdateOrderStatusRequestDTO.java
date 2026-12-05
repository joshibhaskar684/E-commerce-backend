package cart.service.CartServiceApp.OrderService.DTO;

import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;
import cart.service.CartServiceApp.OrderService.Enums.UpdatedByRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateOrderStatusRequestDTO {

    private OrderStatus newStatus;
    private String remarks;
    private Long updatedBy;
    private UpdatedByRole updatedByRole;
}

