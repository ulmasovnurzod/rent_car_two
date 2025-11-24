package uz.pdp.rent_car_2.service;

import uz.pdp.rent_car_2.dto.CarCreateRequest;
import uz.pdp.rent_car_2.dto.CarDto;
import uz.pdp.rent_car_2.dto.CarFilterDto;
import uz.pdp.rent_car_2.dto.CarUpdateRequest;

import java.util.List;

public interface CarService {
    CarDto createCar(CarCreateRequest request);
    CarDto getCarById(Long id);
    List<CarDto> getAllCars();
    List<CarDto> getAvailableCars();
    List<CarDto> searchCars(CarFilterDto filter);
    CarDto updateCar(Long id, CarUpdateRequest request);
    void deleteCar(Long id);
}
