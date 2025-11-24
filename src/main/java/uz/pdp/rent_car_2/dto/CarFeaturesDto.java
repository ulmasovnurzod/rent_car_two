package uz.pdp.rent_car_2.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarFeaturesDto {
    private Boolean hasAirConditioning;
    private Boolean hasGps;
    private Boolean hasBluetoothAudio;
    private Boolean hasBackupCamera;
    private Boolean hasSunroof;
    private Boolean hasLeatherSeats;
}
