package uz.pdp.rent_car_2.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModelDto {
    private Long id;
    private String name;
    private Long brandId;
    private String brandName;
}
