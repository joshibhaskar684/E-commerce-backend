package cart.service.CartServiceApp.OrderService.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order_Status_History {

    private String id;

    private String oldStatus;

    private String newStatus;

    private String remarks;

    private Long updatedBy;

    private String updatedByRole;

    private Instant changedAt;
}
