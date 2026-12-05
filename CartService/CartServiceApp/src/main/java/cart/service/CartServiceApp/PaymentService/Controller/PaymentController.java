package cart.service.CartServiceApp.PaymentService.Controller;

import cart.service.CartServiceApp.PaymentService.DTO.InitiatePaymentRequestDTO;
import cart.service.CartServiceApp.PaymentService.DTO.PaymentResponseDTO;
import cart.service.CartServiceApp.PaymentService.DTO.PaymentStatusUpdateDTO;
import cart.service.CartServiceApp.PaymentService.DTO.VerifyPaymentRequestDTO;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import cart.service.CartServiceApp.PaymentService.Service.PaymentService;
import cart.service.CartServiceApp.Security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<PaymentResponseDTO> initiatePayment(@RequestBody InitiatePaymentRequestDTO request) {
        Long userId = resolveCurrentUserId(request.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiatePayment(userId, request));
    }

    @PostMapping("/verify")
    public ResponseEntity<PaymentResponseDTO> verifyPaymentMetadata(@RequestBody VerifyPaymentRequestDTO request) {
        return ResponseEntity.ok(paymentService.verifyPaymentMetadata(request));
    }

    @GetMapping("/poll/{orderId}")
    public ResponseEntity<PaymentStatusUpdateDTO> pollPaymentStatus(@PathVariable String orderId) {
        return ResponseEntity.ok(paymentService.pollPaymentStatus(orderId));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponseDTO> getPaymentById(@PathVariable String paymentId) {
        return ResponseEntity.ok(paymentService.getPaymentById(paymentId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponseDTO> getPaymentByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(paymentService.getPaymentByOrderId(orderId));
    }

    @GetMapping("/order-number/{orderNumber}")
    public ResponseEntity<PaymentResponseDTO> getPaymentByOrderNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(paymentService.getPaymentByOrderNumber(orderNumber));
    }

    @GetMapping("/user")
    public ResponseEntity<List<PaymentResponseDTO>> getCurrentUserPayments() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(paymentService.getPaymentsByUserId(userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentResponseDTO>> getPaymentsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getPaymentsByUserId(userId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<PaymentResponseDTO>> getPaymentsByStatus(@PathVariable PaymentStatus status) {
        return ResponseEntity.ok(paymentService.getPaymentsByStatus(status));
    }

    private Long resolveCurrentUserId(Long fallbackUserId) {
        try {
            return SecurityUtil.getCurrentUserId();
        } catch (Exception ex) {
            return fallbackUserId;
        }
    }
}
