package cart.service.CartServiceApp.OrderService.Controller;

import cart.service.CartServiceApp.OrderService.DTO.OrderStatusHistoryDTO;
import cart.service.CartServiceApp.OrderService.Service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order/status-history")
@RequiredArgsConstructor
public class OrderStatusHistoryController {

    private final OrderService orderService;

    @GetMapping("/{orderId}")
    public ResponseEntity<List<OrderStatusHistoryDTO>> getOrderStatusHistory(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrderStatusHistory(orderId));
    }
}

