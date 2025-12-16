package uz.pdp.rent_car_2.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.rent_car_2.dto.*;
import uz.pdp.rent_car_2.entity.Car;
import uz.pdp.rent_car_2.entity.CarImage;
import uz.pdp.rent_car_2.entity.Model;
import uz.pdp.rent_car_2.repository.CarImageRepository;
import uz.pdp.rent_car_2.repository.CarRepository;
import uz.pdp.rent_car_2.repository.ModelRepository;
import uz.pdp.rent_car_2.service.CarService;
import uz.pdp.rent_car_2.specification.CarSpecification;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {
    
    private final CarRepository carRepository;
    private final ModelRepository modelRepository;
    private final CarImageRepository carImageRepository;
    
    @Override
    @Transactional
    public CarDto createCar(CarCreateRequest request) {
        Model model = modelRepository.findById(request.getModelId())
                .orElseThrow(() -> new RuntimeException("Model not found"));
        
        Car car = Car.builder()
                .model(model)
                .year(request.getYear())
                .color(request.getColor())
                .fuelType(request.getFuelType())
                .transmission(request.getTransmission())
                .seatingCapacity(request.getSeatingCapacity())
                .pricePerDay(request.getPricePerDay())
                .location(request.getLocation())
                .mileage(request.getMileage())
                .plateNumber(request.getPlateNumber())
                .description(request.getDescription())
                .isAvailable(true)
                .rating(0.0)
                .totalRatings(0)
                .hasAirConditioning(request.getHasAirConditioning() != null ? request.getHasAirConditioning() : false)
                .hasGps(request.getHasGps() != null ? request.getHasGps() : false)
                .hasBluetoothAudio(request.getHasBluetoothAudio() != null ? request.getHasBluetoothAudio() : false)
                .hasBackupCamera(request.getHasBackupCamera() != null ? request.getHasBackupCamera() : false)
                .hasSunroof(request.getHasSunroof() != null ? request.getHasSunroof() : false)
                .hasLeatherSeats(request.getHasLeatherSeats() != null ? request.getHasLeatherSeats() : false)
                .build();
        
        car = carRepository.save(car);
        
        // Save images
        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            List<CarImage> images = new ArrayList<>();
            for (int i = 0; i < request.getImageUrls().size(); i++) {
                CarImage image = CarImage.builder()
                        .car(car)
                        .imageUrl(request.getImageUrls().get(i))
                        .isPrimary(i == 0)
                        .displayOrder(i)
                        .build();
                images.add(carImageRepository.save(image));
            }
            car.setImages(images);
        }
        
        return mapToDto(car);
    }
    
    @Override
    public CarDto getCarById(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found"));
        return mapToDto(car);
    }
    
    @Override
    public List<CarDto> getAllCars() {
        return carRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CarDto> getAvailableCars() {
        return carRepository.findByIsAvailable(true).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CarDto> searchCars(CarFilterDto filter) {

        Specification<Car> spec = (root, query, cb) -> cb.conjunction();

        if (filter.getBrandId() != null) {
            spec = spec.and(CarSpecification.hasBrand(filter.getBrandId()));
        }
        if (filter.getModelId() != null) {
            spec = spec.and(CarSpecification.hasModel(filter.getModelId()));
        }
        if (filter.getLocation() != null) {
            spec = spec.and(CarSpecification.hasLocation(filter.getLocation()));
        }
        if (filter.getMinPrice() != null) {
            spec = spec.and(CarSpecification.priceGreaterThanOrEqual(filter.getMinPrice()));
        }
        if (filter.getMaxPrice() != null) {
            spec = spec.and(CarSpecification.priceLessThanOrEqual(filter.getMaxPrice()));
        }
        if (filter.getMinYear() != null) {
            spec = spec.and(CarSpecification.yearGreaterThanOrEqual(filter.getMinYear()));
        }
        if (filter.getMaxYear() != null) {
            spec = spec.and(CarSpecification.yearLessThanOrEqual(filter.getMaxYear()));
        }
        if (filter.getFuelType() != null) {
            spec = spec.and(CarSpecification.hasFuelType(filter.getFuelType()));
        }
        if (filter.getTransmission() != null) {
            spec = spec.and(CarSpecification.hasTransmission(filter.getTransmission()));
        }
        if (filter.getMinSeatingCapacity() != null) {
            spec = spec.and(CarSpecification.seatingCapacityGreaterThanOrEqual(filter.getMinSeatingCapacity()));
        }
        if (filter.getIsAvailable() != null) {
            spec = spec.and(CarSpecification.isAvailable(filter.getIsAvailable()));
        }
        if (filter.getMinRating() != null) {
            spec = spec.and(CarSpecification.ratingGreaterThanOrEqual(filter.getMinRating()));
        }

        return carRepository.findAll(spec)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }



    @Override
    @Transactional
    public CarDto updateCar(Long id, CarUpdateRequest request) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found"));
        
        if (request.getColor() != null) {
            car.setColor(request.getColor());
        }
        if (request.getPricePerDay() != null) {
            car.setPricePerDay(request.getPricePerDay());
        }
        if (request.getLocation() != null) {
            car.setLocation(request.getLocation());
        }
        if (request.getMileage() != null) {
            car.setMileage(request.getMileage());
        }
        if (request.getDescription() != null) {
            car.setDescription(request.getDescription());
        }
        if (request.getIsAvailable() != null) {
            car.setIsAvailable(request.getIsAvailable());
        }
        if (request.getHasAirConditioning() != null) {
            car.setHasAirConditioning(request.getHasAirConditioning());
        }
        if (request.getHasGps() != null) {
            car.setHasGps(request.getHasGps());
        }
        if (request.getHasBluetoothAudio() != null) {
            car.setHasBluetoothAudio(request.getHasBluetoothAudio());
        }
        if (request.getHasBackupCamera() != null) {
            car.setHasBackupCamera(request.getHasBackupCamera());
        }
        if (request.getHasSunroof() != null) {
            car.setHasSunroof(request.getHasSunroof());
        }
        if (request.getHasLeatherSeats() != null) {
            car.setHasLeatherSeats(request.getHasLeatherSeats());
        }
        
        if (request.getImageUrls() != null) {
            carImageRepository.deleteByCarId(id);
            List<CarImage> images = new ArrayList<>();
            for (int i = 0; i < request.getImageUrls().size(); i++) {
                CarImage image = CarImage.builder()
                        .car(car)
                        .imageUrl(request.getImageUrls().get(i))
                        .isPrimary(i == 0)
                        .displayOrder(i)
                        .build();
                images.add(carImageRepository.save(image));
            }
            car.setImages(images);
        }
        
        car = carRepository.save(car);
        return mapToDto(car);
    }
    
    @Override
    @Transactional
    public void deleteCar(Long id) {
        if (!carRepository.existsById(id)) {
            throw new RuntimeException("Car not found");
        }
        carRepository.deleteById(id);
    }

    public CarDto mapToDto(Car car) {
        List<ImageDto> imageDtos = car.getImages() != null
                ? car.getImages().stream()
                .map(img -> ImageDto.builder()
                        .id(img.getId())
                        .imageUrl(img.getImageUrl())
                        .isPrimary(img.getIsPrimary())
                        .displayOrder(img.getDisplayOrder())
                        .build())
                .collect(Collectors.toList())
                : new ArrayList<>();

        CarFeaturesDto features = CarFeaturesDto.builder()
                .hasAirConditioning(car.getHasAirConditioning())
                .hasGps(car.getHasGps())
                .hasBluetoothAudio(car.getHasBluetoothAudio())
                .hasBackupCamera(car.getHasBackupCamera())
                .hasSunroof(car.getHasSunroof())
                .hasLeatherSeats(car.getHasLeatherSeats())
                .build();

        return CarDto.builder()
                .id(car.getId())
                .modelId(car.getModel().getId())
                .modelName(car.getModel().getName())
                .brandName(car.getModel().getBrand().getName())
                .year(car.getYear())
                .color(car.getColor())
                .fuelType(car.getFuelType())
                .transmission(car.getTransmission())
                .seatingCapacity(car.getSeatingCapacity())
                .pricePerDay(car.getPricePerDay())
                .location(car.getLocation())
                .mileage(car.getMileage())
                .plateNumber(car.getPlateNumber())
                .description(car.getDescription())
                .isAvailable(car.getIsAvailable())
                .rating(car.getRating())
                .totalRatings(car.getTotalRatings())
                .images(imageDtos)
                .features(features)
                .build();
    }

    @Override
    public Page<CarDto> getAvailableCars(PageRequest pageRequest) {
        Page<Car> cars = carRepository.findByIsAvailableTrue(pageRequest);
        return cars.map(this::mapToDto);
    }

    @Override
    public List<CarDto> getCarsByModelId(Long modelId) {
        // Masalan, sizda carRepository mavjud bo‘lsa:
        List<Car> cars = carRepository.findByModelIdWithAll(modelId);

        // Entity → DTO ga o‘tkazish
        return cars.stream()
                .map(car -> CarDto.builder()
                        .id(car.getId())
                        .modelName(car.getModel().getName())
                        .pricePerDay(car.getPricePerDay())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<Car> findCarsByModelId(Long modelId) {
        return carRepository.findByModelIdWithAll(modelId);
    }


}
