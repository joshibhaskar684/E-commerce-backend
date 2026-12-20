package cart.service.CartServiceApp.OrderService.Service;

import cart.service.CartServiceApp.Entity.ProductsdataSnapshot;
import cart.service.CartServiceApp.OrderService.Entity.Order_Items;
import cart.service.CartServiceApp.Repository.ProductsdataSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Sets the seller and shop on order items from the product catalogue snapshot.
 * The checkout request is never trusted for these: they decide which seller
 * can see and manage the order.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderItemSellerResolver {

    private final ProductsdataSnapshotRepository productsdataSnapshotRepository;

    /** Returns true if any item's seller or shop changed. */
    public boolean assignSellers(List<Order_Items> items) {
        if (items == null) {
            return false;
        }
        boolean changed = false;
        for (Order_Items item : items) {
            if (item == null) {
                continue;
            }
            Optional<ProductsdataSnapshot> product = item.getProductId() != null
                    ? productsdataSnapshotRepository.findByProductId(item.getProductId())
                    : Optional.empty();
            if (product.isEmpty()) {
                log.warn("No catalogue entry for product {}; order item has no seller", item.getProductId());
            }

            Long sellerId = product.map(ProductsdataSnapshot::getSellerId).orElse(null);
            Long shopId = product.map(ProductsdataSnapshot::getShopId).orElse(null);
            if (!Objects.equals(sellerId, item.getSellerId()) || !Objects.equals(shopId, item.getShopId())) {
                item.setSellerId(sellerId);
                item.setShopId(shopId);
                changed = true;
            }
        }
        return changed;
    }
}
