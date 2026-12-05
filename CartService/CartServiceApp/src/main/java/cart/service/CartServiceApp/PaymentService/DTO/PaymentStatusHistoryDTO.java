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
public class PaymentStatusHistoryDTO {

    private String id;
    private String paymentId;
    private String orderId;
    private PaymentStatus oldStatus;
    private PaymentStatus newStatus;
    private String remarks;
    private String source;
    private Instant changedAt;
}

