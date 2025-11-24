package uz.pdp.rent_car_2.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarDto {
    private Long id;
    private Long modelId;
    private String modelName;
    private String brandName;
    private Integer year;
    private String color;
    private String fuelType;
    private String transmission;
    private Integer seatingCapacity;
    private BigDecimal pricePerDay;
    private String location;
    private Integer mileage;
    private String plateNumber;
    private String description;
    private Boolean isAvailable;
    private Double rating;
    private Integer totalRatings;
    private List<ImageDto> images;
    private CarFeaturesDto features;
}
