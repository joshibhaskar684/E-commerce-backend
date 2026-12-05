package cart.service.CartServiceApp.PaymentService.Repository;

import cart.service.CartServiceApp.PaymentService.Entity.PaymentWebhookEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentWebhookEventRepository extends MongoRepository<PaymentWebhookEvent, String> {

    Optional<PaymentWebhookEvent> findByGatewayEventId(String gatewayEventId);

    boolean existsByGatewayEventId(String gatewayEventId);

    List<PaymentWebhookEvent> findByOrderIdOrderByReceivedAtDesc(String orderId);

    List<PaymentWebhookEvent> findByPaymentIdOrderByReceivedAtDesc(String paymentId);

    List<PaymentWebhookEvent> findByProcessedFalseOrderByReceivedAtAsc();
}

