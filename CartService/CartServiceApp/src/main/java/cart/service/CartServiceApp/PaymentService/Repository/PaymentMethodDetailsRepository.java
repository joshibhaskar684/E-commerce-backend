package cart.service.CartServiceApp.PaymentService.Repository;

import cart.service.CartServiceApp.PaymentService.Entity.PaymentMethodDetails;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentMethod;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMethodDetailsRepository extends MongoRepository<PaymentMethodDetails, String> {

    List<PaymentMethodDetails> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<PaymentMethodDetails> findByUserIdAndPaymentMethod(Long userId, PaymentMethod paymentMethod);

    Optional<PaymentMethodDetails> findByUserIdAndIsDefaultTrue(Long userId);

    Optional<PaymentMethodDetails> findByIdAndUserId(String id, Long userId);
}

