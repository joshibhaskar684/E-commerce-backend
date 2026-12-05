package cart.service.CartServiceApp.OrderService.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderStatusHistoryDTO {

    private String id;
    private String oldStatus;
    private String newStatus;
    private String remarks;
    private Long updatedBy;
    private String updatedByRole;
    private Instant changedAt;
}

