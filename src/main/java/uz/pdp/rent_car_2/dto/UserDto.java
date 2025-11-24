package uz.pdp.rent_car_2.dto;

import lombok.*;
import uz.pdp.rent_car_2.enums.RoleType;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private RoleType role;
    private Boolean isActive;
}
