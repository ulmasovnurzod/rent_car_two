
package uz.pdp.rent_car_2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModelCreateRequest {
    
    @NotBlank(message = "Model name is required")
    private String name;
    
    @NotNull(message = "Brand ID is required")
    private Long brandId;
}
