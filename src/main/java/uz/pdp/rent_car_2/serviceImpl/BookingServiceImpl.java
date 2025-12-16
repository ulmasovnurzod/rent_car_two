package uz.pdp.rent_car_2.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.rent_car_2.dto.BookingCreateRequest;
import uz.pdp.rent_car_2.dto.BookingDto;
import uz.pdp.rent_car_2.dto.BookingRatingRequest;
import uz.pdp.rent_car_2.entity.Booking;
import uz.pdp.rent_car_2.entity.Car;
import uz.pdp.rent_car_2.entity.TelegramUser;
import uz.pdp.rent_car_2.entity.Users;
import uz.pdp.rent_car_2.enums.BookingStatus;
import uz.pdp.rent_car_2.repository.BookingRepository;
import uz.pdp.rent_car_2.repository.CarRepository;
import uz.pdp.rent_car_2.repository.UserRepository;
import uz.pdp.rent_car_2.service.BookingService;
import uz.pdp.rent_car_2.service.TelegramUserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final TelegramUserService telegramUserService;

    @Override
    @Transactional
    public BookingDto createBooking(BookingCreateRequest request) {

        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new RuntimeException("Car not found"));

        Users user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getReturnDate().isBefore(request.getPickupDate())) {
            throw new RuntimeException("Return date must be after pickup date");
        }

        // ENG MUHIM QATOR
        validateCarAvailability(
                request.getCarId(),
                request.getPickupDate(),
                request.getReturnDate()
        );

        long days = ChronoUnit.DAYS.between(
                request.getPickupDate(),
                request.getReturnDate()
        );
        if (days == 0) days = 1;

        BigDecimal totalPrice =
                car.getPricePerDay().multiply(BigDecimal.valueOf(days));

        Booking booking = Booking.builder()
                .car(car)
                .user(user)
                .pickupDate(request.getPickupDate())
                .returnDate(request.getReturnDate())
                .pickupLocation(request.getPickupLocation())
                .returnLocation(request.getReturnLocation())
                .totalPrice(totalPrice)
                .status(BookingStatus.PENDING) // 🔒 BAND HISOBLANADI
                .build();

        bookingRepository.save(booking);

        return mapToDto(booking);
    }

    public void validateCarAvailability(
            Long carId,
            LocalDate pickupDate,
            LocalDate returnDate
    ) {
        List<Booking> conflicts =
                bookingRepository.findConflictingBookings(
                        carId,
                        pickupDate,
                        returnDate,
                        List.of(
                                BookingStatus.PENDING,
                                BookingStatus.CONFIRMED,
                                BookingStatus.ONGOING
                        )
                );

        if (!conflicts.isEmpty()) {
            throw new IllegalStateException(
                    "❌ Bu mashina tanlangan sanalarda band"
            );
        }
    }

    @Override
    public BookingDto getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        return mapToDto(booking);
    }

    @Override
    public List<BookingDto> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDto> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDto> getBookingsByCarId(Long carId) {
        return bookingRepository.findByCarId(carId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookingDto updateBookingStatus(Long id, BookingStatus status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(status);
        booking = bookingRepository.save(booking);

        return mapToDto(booking);
    }

    @Override
    @Transactional
    public BookingDto addRating(Long bookingId, BookingRatingRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new RuntimeException("Can only rate completed bookings");
        }

        booking.setRating(request.getRating());
        booking.setReview(request.getReview());

        // Update car rating
        Car car = booking.getCar();
        int totalRatings = car.getTotalRatings();
        double currentRating = car.getRating();

        double newRating = ((currentRating * totalRatings) + request.getRating()) / (totalRatings + 1);
        car.setRating(newRating);
        car.setTotalRatings(totalRatings + 1);

        carRepository.save(car);
        booking = bookingRepository.save(booking);

        return mapToDto(booking);
    }

    @Override
    @Transactional
    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() == BookingStatus.COMPLETED ||
                booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Cannot cancel this booking");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    private BookingDto mapToDto(Booking booking) {
        return BookingDto.builder()
                .id(booking.getId())
                .carId(booking.getCar().getId())
                .carName(booking.getCar().getModel().getBrand().getName() + " " +
                        booking.getCar().getModel().getName())
                .userId(booking.getUser().getId())
                .userName(booking.getUser().getFullName())
                .pickupDate(booking.getPickupDate())
                .returnDate(booking.getReturnDate())
                .pickupLocation(booking.getPickupLocation())
                .returnLocation(booking.getReturnLocation())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .notes(booking.getNotes())
                .rating(booking.getRating())
                .review(booking.getReview())
                .build();
    }

    @Override
    public List<BookingDto> getUserBookings(Long userId) {
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        return bookings.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isCarBookedByUser(Long userId, Long carId) {
        // User allaqachon faol bron qilgan mashinani tekshiradi
        List<Booking> bookings = bookingRepository.findByUserIdAndCarId(userId, carId);
        for (Booking b : bookings) {
            if (b.getStatus() != BookingStatus.CANCELLED && b.getStatus() != BookingStatus.COMPLETED) {
                return true; // Faol bron mavjud
            }
        }
        return false;
    }

    @Override
    public boolean isCarCurrentlyBooked(Long carId) {
        LocalDate today = LocalDate.now();
        return bookingRepository.existsByCarIdAndPickupDateLessThanEqualAndReturnDateGreaterThanEqual(carId, today, today);

    }

    @Override
    public List<BookingDto> getBookingsByTelegramUserId(Long chatId) {

        TelegramUser telegramUser = telegramUserService.findByChatId(chatId);
        if (telegramUser == null) {
            return Collections.emptyList();
        }

        Long userId = telegramUser.getId(); // 🔥 ASOSIY TUZATISH

        return bookingRepository.findAllByUserId(userId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }


}
