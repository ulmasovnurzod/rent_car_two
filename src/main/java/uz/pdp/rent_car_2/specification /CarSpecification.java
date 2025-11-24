
package uz.pdp.rent_car_2.specification;

import org.springframework.data.jpa.domain.Specification;
import uz.pdp.rent_car_2.entity.Car;

import java.math.BigDecimal;

public class CarSpecification {
    
    public static Specification<Car> hasBrand(Long brandId) {
        return (root, query, cb) -> cb.equal(root.get("model").get("brand").get("id"), brandId);
    }
    
    public static Specification<Car> hasModel(Long modelId) {
        return (root, query, cb) -> cb.equal(root.get("model").get("id"), modelId);
    }
    
    public static Specification<Car> hasLocation(String location) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("location")), "%" + location.toLowerCase() + "%");
    }
    
    public static Specification<Car> priceGreaterThanOrEqual(BigDecimal minPrice) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("pricePerDay"), minPrice);
    }
    
    public static Specification<Car> priceLessThanOrEqual(BigDecimal maxPrice) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("pricePerDay"), maxPrice);
    }
    
    public static Specification<Car> yearGreaterThanOrEqual(Integer minYear) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("year"), minYear);
    }
    
    public static Specification<Car> yearLessThanOrEqual(Integer maxYear) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("year"), maxYear);
    }
    
    public static Specification<Car> hasFuelType(String fuelType) {
        return (root, query, cb) -> cb.equal(root.get("fuelType"), fuelType);
    }
    
    public static Specification<Car> hasTransmission(String transmission) {
        return (root, query, cb) -> cb.equal(root.get("transmission"), transmission);
    }
    
    public static Specification<Car> seatingCapacityGreaterThanOrEqual(Integer minCapacity) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("seatingCapacity"), minCapacity);
    }
    
    public static Specification<Car> isAvailable(Boolean isAvailable) {
        return (root, query, cb) -> cb.equal(root.get("isAvailable"), isAvailable);
    }
    
    public static Specification<Car> ratingGreaterThanOrEqual(Double minRating) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("rating"), minRating);
    }
}
