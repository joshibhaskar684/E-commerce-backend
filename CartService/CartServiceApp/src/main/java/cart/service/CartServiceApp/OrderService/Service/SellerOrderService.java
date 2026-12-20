package cart.service.CartServiceApp.OrderService.Service;

import cart.service.CartServiceApp.OrderService.DTO.SellerCancelOrderRequestDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderPageDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderResponseDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerOrderStatsDTO;
import cart.service.CartServiceApp.OrderService.DTO.SellerUpdateOrderStatusRequestDTO;
import cart.service.CartServiceApp.OrderService.Enums.OrderStatus;

import java.util.List;

public interface SellerOrderService {

    SellerOrderPageDTO getOrders(Long sellerId, List<OrderStatus> statuses, String search, int pageno, int pagesize);

    SellerOrderStatsDTO getStats(Long sellerId);

    SellerOrderResponseDTO getOrder(Long sellerId, String orderId);

    SellerOrderResponseDTO updateOrderStatus(Long sellerId, Long userId, String orderId,
                                             SellerUpdateOrderStatusRequestDTO request);

    SellerOrderResponseDTO cancelOrder(Long sellerId, Long userId, String orderId,
                                       SellerCancelOrderRequestDTO request);
}
