package uz.pdp.rent_car_2.dto;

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
public class CarUpdateRequest {
    private String color;
    private BigDecimal pricePerDay;
    private String location;
    private Integer mileage;
    private String description;
    private Boolean isAvailable;
    private List<String> imageUrls;
    private Boolean hasAirConditioning;
    private Boolean hasGps;
    private Boolean hasBluetoothAudio;
    private Boolean hasBackupCamera;
    private Boolean hasSunroof;
    private Boolean hasLeatherSeats;
}
