package uz.pdp.rent_car_2.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.rent_car_2.enums.RoleType;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreateRequest {
    
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = true, unique = true)
    private String email;
    
    @NotBlank(message = "Password is required")
    @Column(nullable = true)
    private String password;
    
    private String phone;

    private String address;
    
    @NotNull(message = "Role is required")
    private RoleType role;

    @Column(nullable = false)
    private String source; // "WEB" yoki "TELEGRAM"
}
