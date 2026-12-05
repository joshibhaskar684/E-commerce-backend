package cart.service.CartServiceApp.PaymentService.Repository;

import cart.service.CartServiceApp.PaymentService.Entity.PaymentStatusHistory;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentStatusHistoryRepository extends MongoRepository<PaymentStatusHistory, String> {

    List<PaymentStatusHistory> findByPaymentIdOrderByChangedAtDesc(String paymentId);

    List<PaymentStatusHistory> findByOrderIdOrderByChangedAtDesc(String orderId);

    List<PaymentStatusHistory> findByPaymentIdAndNewStatus(String paymentId, PaymentStatus newStatus);
}

