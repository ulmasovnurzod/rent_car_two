package uz.pdp.rent_car_2.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import uz.pdp.rent_car_2.dto.CarCreateRequest;
import uz.pdp.rent_car_2.dto.CarDto;
import uz.pdp.rent_car_2.dto.CarFilterDto;
import uz.pdp.rent_car_2.dto.CarUpdateRequest;
import uz.pdp.rent_car_2.entity.Car;

import java.util.List;

public interface CarService {
    CarDto createCar(CarCreateRequest request);
    CarDto getCarById(Long id);
    List<CarDto> getAllCars();
    List<CarDto> getAvailableCars();
    List<CarDto> searchCars(CarFilterDto filter);
    CarDto updateCar(Long id, CarUpdateRequest request);
    void deleteCar(Long id);
    Page<CarDto> getAvailableCars(PageRequest pageRequest);
    List<CarDto> getCarsByModelId(Long modelId);
    List<Car> findCarsByModelId(Long modelId);

    CarDto mapToDto(Car car);
}
