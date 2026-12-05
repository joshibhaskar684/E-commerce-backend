package cart.service.CartServiceApp.PaymentService.Controller;

import cart.service.CartServiceApp.PaymentService.DTO.PaymentMethodDetailsRequestDTO;
import cart.service.CartServiceApp.PaymentService.DTO.PaymentMethodDetailsResponseDTO;
import cart.service.CartServiceApp.PaymentService.Service.PaymentService;
import cart.service.CartServiceApp.Security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payment/methods")
@RequiredArgsConstructor
public class PaymentMethodDetailsController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentMethodDetailsResponseDTO> savePaymentMethod(
            @RequestBody PaymentMethodDetailsRequestDTO request) {
        Long userId = resolveCurrentUserId(request.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.savePaymentMethodDetails(userId, request));
    }

    @GetMapping("/user")
    public ResponseEntity<List<PaymentMethodDetailsResponseDTO>> getCurrentUserPaymentMethods() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(paymentService.getUserPaymentMethods(userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentMethodDetailsResponseDTO>> getUserPaymentMethods(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getUserPaymentMethods(userId));
    }

    @PatchMapping("/{methodDetailsId}/default")
    public ResponseEntity<PaymentMethodDetailsResponseDTO> setDefaultPaymentMethod(
            @PathVariable String methodDetailsId,
            @RequestParam(required = false) Long userId) {
        Long effectiveUserId = resolveCurrentUserId(userId);
        return ResponseEntity.ok(paymentService.setDefaultPaymentMethod(effectiveUserId, methodDetailsId));
    }

    @DeleteMapping("/{methodDetailsId}")
    public ResponseEntity<Void> deletePaymentMethod(
            @PathVariable String methodDetailsId,
            @RequestParam(required = false) Long userId) {
        Long effectiveUserId = resolveCurrentUserId(userId);
        paymentService.deletePaymentMethodDetails(effectiveUserId, methodDetailsId);
        return ResponseEntity.noContent().build();
    }

    private Long resolveCurrentUserId(Long fallbackUserId) {
        try {
            return SecurityUtil.getCurrentUserId();
        } catch (Exception ex) {
            return fallbackUserId;
        }
    }
}

