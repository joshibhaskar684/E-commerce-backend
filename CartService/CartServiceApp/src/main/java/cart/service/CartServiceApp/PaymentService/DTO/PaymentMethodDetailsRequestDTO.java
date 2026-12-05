package cart.service.CartServiceApp.PaymentService.DTO;

import cart.service.CartServiceApp.PaymentService.Enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentMethodDetailsRequestDTO {

    private Long userId;
    private PaymentMethod paymentMethod;
    private String providerName;
    private String maskedAccountNumber;
    private String maskedCardNumber;
    private String cardNetwork;
    private String upiIdMasked;
    private Boolean isDefault;
}

