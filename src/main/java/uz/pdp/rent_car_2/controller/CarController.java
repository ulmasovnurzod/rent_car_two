package uz.pdp.rent_car_2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.rent_car_2.dto.*;
import uz.pdp.rent_car_2.service.CarService;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
@Tag(name = "Car Management", description = "APIs for managing cars")
public class CarController {
    
    private final CarService carService;
    
    @PostMapping
    @Operation(summary = "Create a new car")
    public ResponseEntity<ApiResponse<CarDto>> createCar(@Valid @RequestBody CarCreateRequest request) {
        CarDto car = carService.createCar(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Car created successfully", car));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get car by ID")
    public ResponseEntity<ApiResponse<CarDto>> getCarById(@PathVariable Long id) {
        CarDto car = carService.getCarById(id);
        return ResponseEntity.ok(ApiResponse.success(car));
    }
    
    @GetMapping
    @Operation(summary = "Get all cars")
    public ResponseEntity<ApiResponse<List<CarDto>>> getAllCars() {
        List<CarDto> cars = carService.getAllCars();
        return ResponseEntity.ok(ApiResponse.success(cars));
    }
    
    @GetMapping("/available")
    @Operation(summary = "Get all available cars")
    public ResponseEntity<ApiResponse<List<CarDto>>> getAvailableCars() {
        List<CarDto> cars = carService.getAvailableCars();
        return ResponseEntity.ok(ApiResponse.success(cars));
    }
    
    @PostMapping("/search")
    @Operation(summary = "Search cars with filters")
    public ResponseEntity<ApiResponse<List<CarDto>>> searchCars(@RequestBody CarFilterDto filter) {
        List<CarDto> cars = carService.searchCars(filter);
        return ResponseEntity.ok(ApiResponse.success(cars));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update car")
    public ResponseEntity<ApiResponse<CarDto>> updateCar(
            @PathVariable Long id,
            @Valid @RequestBody CarUpdateRequest request) {
        CarDto car = carService.updateCar(id, request);
        return ResponseEntity.ok(ApiResponse.success("Car updated successfully", car));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete car")
    public ResponseEntity<ApiResponse<Void>> deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return ResponseEntity.ok(ApiResponse.success("Car deleted successfully", null));
    }
}
