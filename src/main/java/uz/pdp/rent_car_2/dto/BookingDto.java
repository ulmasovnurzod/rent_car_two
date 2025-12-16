package uz.pdp.rent_car_2.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.rent_car_2.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDto {
    private Long id;
    private Long carId;
    private String carName;
    private Long userId;
    private String userName;
    private LocalDate pickupDate;
    private LocalDate returnDate;
    private String pickupLocation;
    private String returnLocation;
    private BigDecimal totalPrice;
    private BookingStatus status;
    private String notes;
    private Integer rating;
    private String review;
    private String carBrand;
    private String carModel;

}
