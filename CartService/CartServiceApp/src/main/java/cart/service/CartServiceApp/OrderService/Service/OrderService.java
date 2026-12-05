package cart.service.CartServiceApp.OrderService.Service;

import cart.service.CartServiceApp.OrderService.DTO.*;
import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;
import cart.service.CartServiceApp.PaymentService.Enums.PaymentStatus;

import java.util.List;

public interface OrderService {

    OrderResponseDTO createOrder(Long userId, CreateOrderRequestDTO request);

    OrderResponseDTO getOrderById(String orderId);

    OrderResponseDTO getOrderByOrderNumber(String orderNumber);

    List<OrderResponseDTO> getOrdersByUserId(Long userId);

    List<OrderResponseDTO> getOrdersByUserIdAndStatus(Long userId, OrderStatus status);

    List<OrderResponseDTO> getOrdersByStatus(OrderStatus status);

    List<OrderResponseDTO> getOrdersByPaymentStatus(PaymentStatus paymentStatus);

    List<OrderResponseDTO> getOrdersBySellerId(Long sellerId);

    List<OrderResponseDTO> getOrdersByShopId(Long shopId);

    OrderResponseDTO updateOrderStatus(String orderId, UpdateOrderStatusRequestDTO request);

    OrderResponseDTO updatePaymentDetails(String orderId, UpdatePaymentDetailsRequestDTO request);

    OrderResponseDTO cancelOrder(String orderId, Long userId, String remarks);

    List<OrderItemResponseDTO> getOrderItems(String orderId);

    OrderAddressSnapshotDTO getOrderAddress(String orderId);

    List<OrderStatusHistoryDTO> getOrderStatusHistory(String orderId);

    long countUserOrders(Long userId);

    void deleteOrder(String orderId);
}

