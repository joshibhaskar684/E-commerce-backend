package cart.service.CartServiceApp.OrderService.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellerOrderStatsDTO {
    private long totalOrders;
    private Map<String, Long> countsByStatus;
    // Sum of this seller's item subtotals across delivered orders
    private BigDecimal deliveredRevenue;
}
