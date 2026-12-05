package cart.service.CartServiceApp.PaymentService.Controller;

import cart.service.CartServiceApp.PaymentService.DTO.PaymentTransactionDTO;
import cart.service.CartServiceApp.PaymentService.Service.PaymentService;
import cart.service.CartServiceApp.Security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/payment/transactions")
@RequiredArgsConstructor
public class PaymentTransactionController {

    private final PaymentService paymentService;

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<PaymentTransactionDTO>> getByPaymentId(@PathVariable String paymentId) {
        return ResponseEntity.ok(paymentService.getTransactionsByPaymentId(paymentId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<PaymentTransactionDTO>> getByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(paymentService.getTransactionsByOrderId(orderId));
    }

    @GetMapping("/user")
    public ResponseEntity<List<PaymentTransactionDTO>> getCurrentUserTransactions() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(paymentService.getTransactionsByUserId(userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentTransactionDTO>> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getTransactionsByUserId(userId));
    }

    @GetMapping("/number/{transactionNumber}")
    public ResponseEntity<PaymentTransactionDTO> getByTransactionNumber(@PathVariable String transactionNumber) {
        return ResponseEntity.ok(paymentService.getTransactionByNumber(transactionNumber));
    }
}

