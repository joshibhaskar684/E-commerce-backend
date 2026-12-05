package cart.service.CartServiceApp.OrderService.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order_Address_Snapshot {

    private Long addressId;

    private String fullName;

    private String phoneNumber;

    private String alternatePhoneNumber;

    private String houseNumber;

    private String street;

    private String landmark;

    private String city;

    private String district;

    private String state;

    private String country;

    private String pincode;

    private String addressType;

    private String fullAddress;
}
