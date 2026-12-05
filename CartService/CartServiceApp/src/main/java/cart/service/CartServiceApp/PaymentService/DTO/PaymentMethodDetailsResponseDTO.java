package cart.service.CartServiceApp.PaymentService.DTO;

import cart.service.CartServiceApp.PaymentService.Enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentMethodDetailsResponseDTO {

    private String id;
    private Long userId;
    private PaymentMethod paymentMethod;
    private String providerName;
    private String maskedAccountNumber;
    private String maskedCardNumber;
    private String cardNetwork;
    private String upiIdMasked;
    private Boolean isDefault;
    private Instant createdAt;
    private Instant updatedAt;
}

