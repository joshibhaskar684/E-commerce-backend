package cart.service.CartServiceApp.PaymentService.DTO;

import cart.service.CartServiceApp.PaymentService.Enums.RefundStatus;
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
public class RefundResponseDTO {

    private String id;
    private String refundNumber;
    private String paymentId;
    private String orderId;
    private Long userId;
    private BigDecimal refundAmount;
    private String currency;
    private RefundStatus refundStatus;
    private String refundReason;
    private String gatewayName;
    private String gatewayRefundId;
    private String gatewayTransactionId;
    private String failureReason;
    private Instant requestedAt;
    private Instant processedAt;
    private Instant createdAt;
    private Instant updatedAt;
}

