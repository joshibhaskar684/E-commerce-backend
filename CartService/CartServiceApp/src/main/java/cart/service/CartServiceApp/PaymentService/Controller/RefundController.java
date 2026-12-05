package cart.service.CartServiceApp.PaymentService.Controller;

import cart.service.CartServiceApp.PaymentService.DTO.RefundRequestDTO;
import cart.service.CartServiceApp.PaymentService.DTO.RefundResponseDTO;
import cart.service.CartServiceApp.PaymentService.Enums.RefundStatus;
import cart.service.CartServiceApp.PaymentService.Service.PaymentService;
import cart.service.CartServiceApp.Security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payment/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<RefundResponseDTO> initiateRefund(@RequestBody RefundRequestDTO request) {
        Long userId = resolveCurrentUserId(request.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiateRefund(userId, request));
    }

    @GetMapping("/{refundId}")
    public ResponseEntity<RefundResponseDTO> getRefundById(@PathVariable String refundId) {
        return ResponseEntity.ok(paymentService.getRefundById(refundId));
    }

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<RefundResponseDTO>> getRefundsByPaymentId(@PathVariable String paymentId) {
        return ResponseEntity.ok(paymentService.getRefundsByPaymentId(paymentId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<RefundResponseDTO>> getRefundsByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(paymentService.getRefundsByOrderId(orderId));
    }

    @GetMapping("/user")
    public ResponseEntity<List<RefundResponseDTO>> getCurrentUserRefunds() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(paymentService.getRefundsByUserId(userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RefundResponseDTO>> getRefundsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getRefundsByUserId(userId));
    }

    @PatchMapping("/{refundId}/status")
    public ResponseEntity<RefundResponseDTO> updateRefundStatus(
            @PathVariable String refundId,
            @RequestParam RefundStatus status,
            @RequestParam(required = false) String failureReason) {
        return ResponseEntity.ok(paymentService.updateRefundStatus(refundId, status, failureReason));
    }

    private Long resolveCurrentUserId(Long fallbackUserId) {
        try {
            return SecurityUtil.getCurrentUserId();
        } catch (Exception ex) {
            return fallbackUserId;
        }
    }
}

