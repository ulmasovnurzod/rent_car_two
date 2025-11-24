package uz.pdp.rent_car_2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.rent_car_2.entity.CarImage;

import java.util.List;

@Repository
public interface CarImageRepository extends JpaRepository<CarImage, Long> {
    List<CarImage> findByCarIdOrderByDisplayOrder(Long carId);
    void deleteByCarId(Long carId);
}
