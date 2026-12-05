package cart.service.CartServiceApp.PaymentService.Repository;

import cart.service.CartServiceApp.PaymentService.Entity.PaymentTransaction;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends MongoRepository<PaymentTransaction, String> {

    Optional<PaymentTransaction> findByTransactionNumber(String transactionNumber);

    Optional<PaymentTransaction> findByGatewayPaymentId(String gatewayPaymentId);

    List<PaymentTransaction> findByPaymentIdOrderByCreatedAtDesc(String paymentId);

    List<PaymentTransaction> findByOrderIdOrderByCreatedAtDesc(String orderId);

    List<PaymentTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<PaymentTransaction> findByPaymentIdAndTransactionStatus(String paymentId, PaymentStatus status);
}

