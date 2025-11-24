
package uz.pdp.rent_car_2.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarCreateRequest {
    
    @NotNull(message = "Model ID is required")
    private Long modelId;
    
    @NotNull(message = "Year is required")
    @Min(value = 1900, message = "Year must be after 1900")
    @Max(value = 2100, message = "Year must be before 2100")
    private Integer year;
    
    @NotBlank(message = "Color is required")
    private String color;
    
    @NotBlank(message = "Fuel type is required")
    private String fuelType;
    
    @NotBlank(message = "Transmission is required")
    private String transmission;
    
    @NotNull(message = "Seating capacity is required")
    @Min(value = 1, message = "Seating capacity must be at least 1")
    private Integer seatingCapacity;
    
    @NotNull(message = "Price per day is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal pricePerDay;
    
    @NotBlank(message = "Location is required")
    private String location;
    
    private Integer mileage;
    private String plateNumber;
    private String description;
    
    private List<String> imageUrls;
    
    private Boolean hasAirConditioning;
    private Boolean hasGps;
    private Boolean hasBluetoothAudio;
    private Boolean hasBackupCamera;
    private Boolean hasSunroof;
    private Boolean hasLeatherSeats;
}
