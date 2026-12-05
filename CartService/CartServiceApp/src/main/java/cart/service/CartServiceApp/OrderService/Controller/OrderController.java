package cart.service.CartServiceApp.OrderService.Controller;

import cart.service.CartServiceApp.OrderService.DTO.CreateOrderRequestDTO;
import cart.service.CartServiceApp.OrderService.DTO.OrderResponseDTO;
import cart.service.CartServiceApp.OrderService.DTO.UpdateOrderStatusRequestDTO;
import cart.service.CartServiceApp.OrderService.DTO.UpdatePaymentDetailsRequestDTO;
import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;
import cart.service.CartServiceApp.OrderService.Service.OrderService;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;
import cart.service.CartServiceApp.Security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(@RequestBody CreateOrderRequestDTO request) {
        Long userId = resolveCurrentUserId(request.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(userId, request));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderResponseDTO> getOrderByOrderNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(orderService.getOrderByOrderNumber(orderNumber));
    }

    @GetMapping("/user")
    public ResponseEntity<List<OrderResponseDTO>> getCurrentUserOrders() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersByUserIdAndStatus(
            @PathVariable Long userId,
            @PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByUserIdAndStatus(userId, status));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @GetMapping("/payment-status/{paymentStatus}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersByPaymentStatus(
            @PathVariable PaymentStatus paymentStatus) {
        return ResponseEntity.ok(orderService.getOrdersByPaymentStatus(paymentStatus));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable String orderId,
            @RequestBody UpdateOrderStatusRequestDTO request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, request));
    }

    @PatchMapping("/{orderId}/payment")
    public ResponseEntity<OrderResponseDTO> updatePaymentDetails(
            @PathVariable String orderId,
            @RequestBody UpdatePaymentDetailsRequestDTO request) {
        return ResponseEntity.ok(orderService.updatePaymentDetails(orderId, request));
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponseDTO> cancelOrder(
            @PathVariable String orderId,
            @RequestParam(required = false) String remarks) {
        Long userId = resolveCurrentUserId(null);
        return ResponseEntity.ok(orderService.cancelOrder(orderId, userId, remarks));
    }

    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Long> countUserOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.countUserOrders(userId));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String orderId) {
        orderService.deleteOrder(orderId);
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
