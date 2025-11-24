package uz.pdp.rent_car_2.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarFilterDto {
    private Long brandId;
    private Long modelId;
    private String location;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minYear;
    private Integer maxYear;
    private String fuelType;
    private String transmission;
    private Integer minSeatingCapacity;
    private Boolean isAvailable;
    private Double minRating;
}
