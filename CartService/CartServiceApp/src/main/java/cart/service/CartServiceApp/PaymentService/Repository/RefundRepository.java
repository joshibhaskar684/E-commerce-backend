package cart.service.CartServiceApp.PaymentService.Repository;

import cart.service.CartServiceApp.PaymentService.Entity.Refund;
import cart.service.CartServiceApp.PaymentService.Enums.RefundStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefundRepository extends MongoRepository<Refund, String> {

    Optional<Refund> findByRefundNumber(String refundNumber);

    Optional<Refund> findByGatewayRefundId(String gatewayRefundId);

    List<Refund> findByPaymentIdOrderByCreatedAtDesc(String paymentId);

    List<Refund> findByOrderIdOrderByCreatedAtDesc(String orderId);

    List<Refund> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Refund> findByRefundStatus(RefundStatus refundStatus);
}

