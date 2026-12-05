package cart.service.CartServiceApp.PaymentService.Controller;

import cart.service.CartServiceApp.PaymentService.DTO.PaymentWebhookEventDTO;
import cart.service.CartServiceApp.PaymentService.Service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payment/webhook")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final PaymentService paymentService;

    @PostMapping("/razorpay")
    public ResponseEntity<PaymentWebhookEventDTO> handleRazorpayWebhook(
            @RequestBody String rawPayload,
            @RequestHeader("X-Razorpay-Signature") String razorpaySignature,
            @RequestHeader(value = "X-Razorpay-Event-Id", required = false) String eventId) {
        return ResponseEntity.ok(paymentService.handleRazorpayWebhook(rawPayload, razorpaySignature, eventId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<PaymentWebhookEventDTO>> getWebhookEventsByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(paymentService.getWebhookEventsByOrderId(orderId));
    }

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<PaymentWebhookEventDTO>> getWebhookEventsByPaymentId(@PathVariable String paymentId) {
        return ResponseEntity.ok(paymentService.getWebhookEventsByPaymentId(paymentId));
    }
}

