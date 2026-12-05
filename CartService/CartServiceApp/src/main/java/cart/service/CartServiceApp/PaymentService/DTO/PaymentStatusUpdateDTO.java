package cart.service.CartServiceApp.PaymentService.DTO;

import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentStatusUpdateDTO {

    private String paymentId;
    private String orderId;
    private String orderNumber;
    private String gatewayOrderId;
    private String gatewayPaymentId;
    private PaymentStatus paymentStatus;
    private String orderStatus;
    private String message;
    private Instant updatedAt;
}

