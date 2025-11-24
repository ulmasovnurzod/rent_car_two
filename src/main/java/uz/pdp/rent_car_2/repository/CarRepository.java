
package uz.pdp.rent_car_2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import uz.pdp.rent_car_2.entity.Car;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {
    List<Car> findByIsAvailable(Boolean isAvailable);
    List<Car> findByLocation(String location);
    List<Car> findByModelId(Long modelId);
}
