
package uz.pdp.rent_car_2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.pdp.rent_car_2.entity.Booking;
import uz.pdp.rent_car_2.enums.BookingStatus;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);

    List<Booking> findByCarId(Long carId);

    List<Booking> findByStatus(BookingStatus status);


    @Query("""
            SELECT b FROM Booking b
            WHERE b.car.id = :carId
            AND b.status IN :statuses
            AND (b.pickupDate <= :returnDate AND b.returnDate >= :pickupDate)
            """)
    List<Booking> findConflictingBookings(
            @Param("carId") Long carId,
            @Param("pickupDate") LocalDate pickupDate,
            @Param("returnDate") LocalDate returnDate,
            @Param("statuses") List<BookingStatus> statuses
    );


    List<Booking> findByUserIdAndCarId(Long userId, Long carId);

    boolean existsByCarIdAndPickupDateLessThanEqualAndReturnDateGreaterThanEqual(Long carId, LocalDate pickupDateIsLessThan, LocalDate pickupDateIsLessThan1);

    List<Booking> findAllByUserId(Long telegramUserId);
}
