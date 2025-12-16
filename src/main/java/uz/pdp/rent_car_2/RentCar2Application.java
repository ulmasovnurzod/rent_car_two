package uz.pdp.rent_car_2;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "uz.pdp.rent_car_2")
@Slf4j
public class RentCar2Application {

    public static void main(String[] args) {

        SpringApplication.run(RentCar2Application.class, args);
    }
}
