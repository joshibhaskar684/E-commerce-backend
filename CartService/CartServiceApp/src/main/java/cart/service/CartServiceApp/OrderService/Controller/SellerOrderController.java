package cart.service.CartServiceApp.OrderService.Controller;

import cart.service.CartServiceApp.OrderService.DTO.SellerCancelOrderRequestDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderPageDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderResponseDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderStatsDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerUpdateOrderStatusRequestDTO;
import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;
import cart.service.CartServiceApp.OrderService.Service.SellerOrderService;
import cart.service.CartServiceApp.Security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/**
 * Order management for sellers. Every endpoint is scoped to the seller in the JWT:
 * a seller only sees orders that contain their items, and only their own items in them.
 */
@RestController
@RequestMapping("/order/seller")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SELLER')")
public class SellerOrderController {

    private final SellerOrderService sellerOrderService;

    @GetMapping
    public ResponseEntity<SellerOrderPageDTO> getOrders(
            @RequestParam(defaultValue = "0") int pageno,
            @RequestParam(defaultValue = "10") int pagesize,
            @RequestParam(required = false) List<OrderStatus> status,
            @RequestParam(required = false) String search) {

        return ResponseEntity.ok(sellerOrderService.getOrders(currentSellerId(), status, search, pageno, pagesize));
    }

    @GetMapping("/stats")
    public ResponseEntity<SellerOrderStatsDTO> getStats() {
        return ResponseEntity.ok(sellerOrderService.getStats(currentSellerId()));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<SellerOrderResponseDTO> getOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(sellerOrderService.getOrder(currentSellerId(), orderId));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<SellerOrderResponseDTO> updateOrderStatus(
            @PathVariable String orderId,
            @RequestBody SellerUpdateOrderStatusRequestDTO request) {
        return ResponseEntity.ok(sellerOrderService.updateOrderStatus(
                currentSellerId(), SecurityUtil.getCurrentUserId(), orderId, request));
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<SellerOrderResponseDTO> cancelOrder(
            @PathVariable String orderId,
            @RequestBody SellerCancelOrderRequestDTO request) {
        return ResponseEntity.ok(sellerOrderService.cancelOrder(
                currentSellerId(), SecurityUtil.getCurrentUserId(), orderId, request));
    }

    private Long currentSellerId() {
        Long sellerId = SecurityUtil.getCurrentSellerId();
        if (sellerId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No seller account is linked to this session. Please sign in again as a seller.");
        }
        return sellerId;
    }

    // Spring's default error body hides the reason, so return it for the seller UI to show
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleStatus(ResponseStatusException ex) {
        String message = ex.getReason() != null ? ex.getReason() : "Request failed";
        return ResponseEntity.status(ex.getStatusCode())
                .body(Map.of("status", ex.getStatusCode().value(), "message", message));
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, Object>> handleBadInput(Exception ex) {
        return ResponseEntity.badRequest()
                .body(Map.of("status", 400, "message", "Invalid request: check the order status and request body"));
    }
}
