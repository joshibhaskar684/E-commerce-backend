package cart.service.CartServiceApp.PaymentService.Controller;

import cart.service.CartServiceApp.PaymentService.DTO.PaymentStatusHistoryDTO;
import cart.service.CartServiceApp.PaymentService.Service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/payment/status-history")
@RequiredArgsConstructor
public class PaymentStatusHistoryController {

    private final PaymentService paymentService;

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<PaymentStatusHistoryDTO>> getByPaymentId(@PathVariable String paymentId) {
        return ResponseEntity.ok(paymentService.getStatusHistoryByPaymentId(paymentId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<PaymentStatusHistoryDTO>> getByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(paymentService.getStatusHistoryByOrderId(orderId));
    }
}

