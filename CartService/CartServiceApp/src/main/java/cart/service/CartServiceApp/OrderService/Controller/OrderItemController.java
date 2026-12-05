package cart.service.CartServiceApp.OrderService.Controller;

import cart.service.CartServiceApp.OrderService.DTO.OrderItemResponseDTO;
import cart.service.CartServiceApp.OrderService.DTO.OrderResponseDTO;
import cart.service.CartServiceApp.OrderService.Service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order/items")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderService orderService;

    @GetMapping("/{orderId}")
    public ResponseEntity<List<OrderItemResponseDTO>> getOrderItems(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrderItems(orderId));
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersBySellerId(@PathVariable Long sellerId) {
        return ResponseEntity.ok(orderService.getOrdersBySellerId(sellerId));
    }

    @GetMapping("/shop/{shopId}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersByShopId(@PathVariable Long shopId) {
        return ResponseEntity.ok(orderService.getOrdersByShopId(shopId));
    }
}

