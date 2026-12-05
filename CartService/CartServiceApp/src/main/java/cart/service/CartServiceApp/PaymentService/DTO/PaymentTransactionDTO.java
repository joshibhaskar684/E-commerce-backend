package cart.service.CartServiceApp.PaymentService.DTO;

import cart.service.CartServiceApp.PaymentService.Enums.PaymentMethod;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentTransactionDTO {

    private String id;
    private String paymentId;
    private String orderId;
    private Long userId;
    private String transactionNumber;
    private PaymentMethod paymentMethod;
    private PaymentStatus transactionStatus;
    private BigDecimal amount;
    private String currency;
    private String gatewayName;
    private String gatewayTransactionId;
    private String gatewayOrderId;
    private String gatewayPaymentId;
    private String failureCode;
    private String failureMessage;
    private Instant initiatedAt;
    private Instant completedAt;
    private Instant createdAt;
}

