package cart.service.CartServiceApp.OrderService.Service;

import cart.service.CartServiceApp.OrderService.Entity.Order_Items;
import cart.service.CartServiceApp.OrderService.Entity.Orders;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Checkout used to save order items without a seller, so those orders never
 * reached the seller's order list. On startup, fill in any missing seller and
 * shop from the product catalogue. Items that already have a seller are left
 * alone, so running this again changes nothing.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderSellerBackfill implements ApplicationRunner {

    private final MongoTemplate mongoTemplate;
    private final OrderItemSellerResolver sellerResolver;

    @Override
    public void run(ApplicationArguments args) {
        try {
            Query withoutSeller = new Query(Criteria.where("items").elemMatch(Criteria.where("sellerId").is(null)));
            List<Orders> orders = mongoTemplate.find(withoutSeller, Orders.class);
            if (orders.isEmpty()) {
                return;
            }

            int fixed = 0;
            for (Orders order : orders) {
                List<Order_Items> missing = order.getItems().stream()
                        .filter(item -> item != null && item.getSellerId() == null)
                        .toList();
                if (sellerResolver.assignSellers(missing)) {
                    // Only the items field is written, so concurrent status or payment updates are kept
                    mongoTemplate.updateFirst(
                            new Query(Criteria.where("id").is(order.getId())),
                            new Update().set("items", order.getItems()),
                            Orders.class);
                    fixed++;
                }
            }
            log.info("Order seller backfill: filled in the seller on {} of {} orders", fixed, orders.size());
        } catch (Exception ex) {
            // Never block startup over this; it runs again on the next start
            log.error("Order seller backfill failed: {}", ex.getMessage(), ex);
        }
    }
}
