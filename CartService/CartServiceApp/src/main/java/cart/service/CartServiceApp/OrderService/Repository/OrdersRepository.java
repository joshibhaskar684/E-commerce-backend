package cart.service.CartServiceApp.OrderService.Repository;

import cart.service.CartServiceApp.OrderService.Entity.Orders;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdersRepository extends MongoRepository<Orders, String> {

    // Find all orders of a user
    List<Orders> findByUserId(Long userId);

    // Find order by order number
    Optional<Orders> findByOrderNumber(String orderNumber);

    // Find orders by status
    List<Orders> findByOrderStatus(String orderStatus);

    // Find orders by payment status
    List<Orders> findByPaymentStatus(String paymentStatus);

    // Find orders of a user by status
    List<Orders> findByUserIdAndOrderStatus(Long userId, String orderStatus);

    // Check whether order number exists
    boolean existsByOrderNumber(String orderNumber);

    // Find order by id and user id
    Optional<Orders> findByIdAndUserId(String id, Long userId);

    // Find order by order number and user id
    Optional<Orders> findByOrderNumberAndUserId(String orderNumber, Long userId);

    // Find all orders of a user ordered by newest first
    List<Orders> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Find orders by payment method
    List<Orders> findByPaymentMethod(String paymentMethod);

    // Find orders of a user by payment status
    List<Orders> findByUserIdAndPaymentStatus(Long userId, String paymentStatus);

    // Find orders containing items from a specific seller
    List<Orders> findByItemsSellerId(Long sellerId);

    // Find orders containing items from a specific shop
    List<Orders> findByItemsShopId(Long shopId);

    // Find orders containing a specific product
    List<Orders> findByItemsProductId(String productId);

    // Count orders for a user
    long countByUserId(Long userId);

    // Count orders by status
    long countByOrderStatus(String orderStatus);

    // Delete order by order number
    void deleteByOrderNumber(String orderNumber);
}