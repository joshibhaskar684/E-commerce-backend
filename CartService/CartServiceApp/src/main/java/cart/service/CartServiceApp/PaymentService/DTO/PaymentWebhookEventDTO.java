package cart.service.CartServiceApp.PaymentService.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentWebhookEventDTO {

    private String id;
    private String gatewayEventId;
    private String gatewayName;
    private String paymentId;
    private String orderId;
    private String eventType;
    private String payload;
    private Boolean processed;
    private String processingError;
    private Instant receivedAt;
    private Instant processedAt;
}

