package cart.service.CartServiceApp.PaymentService.Controller;

import cart.service.CartServiceApp.PaymentService.DTO.PaymentStatusUpdateDTO;
import cart.service.CartServiceApp.PaymentService.Service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class PaymentWebSocketController {

    private final PaymentService paymentService;

    /**
     * Client sends a STOMP message to /app/payment/poll/{orderId}
     * and receives live status updates on /topic/payment-status/{orderId}.
     */
    @MessageMapping("/payment/poll/{orderId}")
    @SendTo("/topic/payment-status/{orderId}")
    public PaymentStatusUpdateDTO pollPaymentOverWebSocket(@DestinationVariable String orderId) {
        return paymentService.pollPaymentStatus(orderId);
    }
}

