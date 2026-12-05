package cart.service.CartServiceApp.OrderService.Controller;

import cart.service.CartServiceApp.OrderService.DTO.OrderAddressSnapshotDTO;
import cart.service.CartServiceApp.OrderService.Service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order/address")
@RequiredArgsConstructor
public class OrderAddressController {

    private final OrderService orderService;

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderAddressSnapshotDTO> getOrderAddress(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrderAddress(orderId));
    }
}

