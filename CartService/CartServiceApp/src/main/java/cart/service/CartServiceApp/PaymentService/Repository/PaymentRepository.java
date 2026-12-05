package cart.service.CartServiceApp.PaymentService.Repository;

import cart.service.CartServiceApp.PaymentService.Entity.Payment;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentMethod;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {

    Optional<Payment> findByPaymentNumber(String paymentNumber);

    Optional<Payment> findByOrderId(String orderId);

    Optional<Payment> findByOrderNumber(String orderNumber);

    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

    Optional<Payment> findByGatewayPaymentId(String gatewayPaymentId);

    List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);

    List<Payment> findByPaymentStatusIn(List<PaymentStatus> statuses);

    List<Payment> findByUserIdAndPaymentStatus(Long userId, PaymentStatus paymentStatus);

    List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);

    boolean existsByPaymentNumber(String paymentNumber);

    boolean existsByOrderIdAndPaymentStatus(String orderId, PaymentStatus paymentStatus);
}

