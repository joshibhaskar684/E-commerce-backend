package cart.service.CartServiceApp.OrderService.DTO;

import cart.service.CartServiceApp.PaymentService.Enums.PaymentMethod;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePaymentDetailsRequestDTO {

    private PaymentStatus paymentStatus;
    private PaymentMethod paymentMethod;
    private String paymentId;
}

