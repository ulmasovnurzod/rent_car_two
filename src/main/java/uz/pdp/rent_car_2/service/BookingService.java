package uz.pdp.rent_car_2.service;

import uz.pdp.rent_car_2.dto.BookingCreateRequest;
import uz.pdp.rent_car_2.dto.BookingDto;
import uz.pdp.rent_car_2.dto.BookingRatingRequest;
import uz.pdp.rent_car_2.enums.BookingStatus;

import java.util.List;

public interface BookingService {
    BookingDto createBooking(BookingCreateRequest request);
    BookingDto getBookingById(Long id);
    List<BookingDto> getAllBookings();
    List<BookingDto> getBookingsByUserId(Long userId);
    List<BookingDto> getBookingsByCarId(Long carId);
    BookingDto updateBookingStatus(Long id, BookingStatus status);
    BookingDto addRating(Long bookingId, BookingRatingRequest request);
    void cancelBooking(Long id);
    List<BookingDto> getUserBookings(Long userId);
    boolean isCarBookedByUser(Long chatId, Long id);
    boolean isCarCurrentlyBooked(Long id);
    List<BookingDto> getBookingsByTelegramUserId(Long telegramUserId);}
