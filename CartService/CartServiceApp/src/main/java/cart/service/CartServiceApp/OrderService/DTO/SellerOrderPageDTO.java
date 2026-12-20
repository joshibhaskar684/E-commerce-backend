package cart.service.CartServiceApp.OrderService.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellerOrderPageDTO {
    private List<SellerOrderResponseDTO> content;
    private int pageno;
    private int pagesize;
    private long totalElements;
    private int totalPages;
}
