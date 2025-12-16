
package uz.pdp.rent_car_2.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.rent_car_2.entity.Car;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {
    List<Car> findByIsAvailable(Boolean isAvailable);
    List<Car> findByLocation(String location);
    List<Car> findByModelId(Long modelId);
    Page<Car> findByIsAvailableTrue(Pageable pageable);

    @Query("""
        SELECT DISTINCT c FROM Car c
        JOIN FETCH c.model m
        JOIN FETCH m.brand
        LEFT JOIN FETCH c.images
        WHERE m.id = :modelId
        """)
    List<Car> findByModelIdWithAll(@Param("modelId") Long modelId);


}
