package uz.pdp.rent_car_2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BrandCreateRequest {
    
    @NotBlank(message = "Brand name is required")
    private String name;
    
    private String logoUrl;

    private String description;
}
