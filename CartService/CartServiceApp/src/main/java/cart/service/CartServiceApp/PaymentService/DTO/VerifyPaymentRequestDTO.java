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
public class VerifyPaymentRequestDTO {

    private String orderId;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
    private PaymentMethod paymentMethod;
}

