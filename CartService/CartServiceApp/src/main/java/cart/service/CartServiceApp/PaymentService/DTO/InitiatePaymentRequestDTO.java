package cart.service.CartServiceApp.PaymentService.DTO;

import cart.service.CartServiceApp.PaymentService.Enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InitiatePaymentRequestDTO {

    private String orderId;
    private Long userId;
    private PaymentMethod paymentMethod;
    private String currency;
}

