
package uz.pdp.rent_car_2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.rent_car_2.dto.ApiResponse;
import uz.pdp.rent_car_2.dto.BookingCreateRequest;
import uz.pdp.rent_car_2.dto.BookingDto;
import uz.pdp.rent_car_2.dto.BookingRatingRequest;
import uz.pdp.rent_car_2.enums.BookingStatus;
import uz.pdp.rent_car_2.service.BookingService;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Booking Management", description = "APIs for managing car bookings")
public class BookingController {
    
    private final BookingService bookingService;
    
    @PostMapping
    @Operation(summary = "Create a new booking")
    public ResponseEntity<ApiResponse<BookingDto>> createBooking(@Valid @RequestBody BookingCreateRequest request) {
        BookingDto booking = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", booking));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get booking by ID")
    public ResponseEntity<ApiResponse<BookingDto>> getBookingById(@PathVariable Long id) {
        BookingDto booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(ApiResponse.success(booking));
    }
    
    @GetMapping
    @Operation(summary = "Get all bookings")
    public ResponseEntity<ApiResponse<List<BookingDto>>> getAllBookings() {
        List<BookingDto> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get bookings by user ID")
    public ResponseEntity<ApiResponse<List<BookingDto>>> getBookingsByUserId(@PathVariable Long userId) {
        List<BookingDto> bookings = bookingService.getBookingsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }
    
    @GetMapping("/car/{carId}")
    @Operation(summary = "Get bookings by car ID")
    public ResponseEntity<ApiResponse<List<BookingDto>>> getBookingsByCarId(@PathVariable Long carId) {
        List<BookingDto> bookings = bookingService.getBookingsByCarId(carId);
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "Update booking status")
    public ResponseEntity<ApiResponse<BookingDto>> updateBookingStatus(
            @PathVariable Long id,
            @RequestParam BookingStatus status) {
        BookingDto booking = bookingService.updateBookingStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Booking status updated successfully", booking));
    }
    
    @PostMapping("/{id}/rating")
    @Operation(summary = "Add rating to booking")
    public ResponseEntity<ApiResponse<BookingDto>> addRating(
            @PathVariable Long id,
            @Valid @RequestBody BookingRatingRequest request) {
        BookingDto booking = bookingService.addRating(id, request);
        return ResponseEntity.ok(ApiResponse.success("Rating added successfully", booking));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel booking")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully", null));
    }
}
