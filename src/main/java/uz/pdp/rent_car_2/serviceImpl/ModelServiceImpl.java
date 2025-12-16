package uz.pdp.rent_car_2.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.rent_car_2.dto.ModelCreateRequest;
import uz.pdp.rent_car_2.dto.ModelDto;
import uz.pdp.rent_car_2.entity.Brand;
import uz.pdp.rent_car_2.entity.Model;
import uz.pdp.rent_car_2.repository.BrandRepository;
import uz.pdp.rent_car_2.repository.ModelRepository;
import uz.pdp.rent_car_2.service.ModelService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModelServiceImpl implements ModelService {

    private final ModelRepository modelRepository;
    private final BrandRepository brandRepository;

    @Override
    @Transactional
    public ModelDto createModel(ModelCreateRequest request) {
        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new RuntimeException("Brand not found"));

        Model model = Model.builder()
                .name(request.getName())
                .brand(brand)
                .build();

        model = modelRepository.save(model);
        return mapToDto(model);
    }

    @Override
    public ModelDto getModelById(Long id) {
        Model model = modelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Model not found"));
        return mapToDto(model);
    }

    @Override
    public List<ModelDto> getAllModels() {
        return modelRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ModelDto> getModelsByBrandId(Long brandId) {
        return modelRepository.findByBrandId(brandId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ModelDto updateModel(Long id, ModelCreateRequest request) {
        Model model = modelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Model not found"));

        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new RuntimeException("Brand not found"));

        model.setName(request.getName());
        model.setBrand(brand);

        model = modelRepository.save(model);
        return mapToDto(model);
    }

    @Override
    @Transactional
    public void deleteModel(Long id) {
        if (!modelRepository.existsById(id)) {
            throw new RuntimeException("Model not found");
        }
        modelRepository.deleteById(id);
    }

    @Override
    public ModelDto findByName(String command) {

        Model model = modelRepository.findByName(command)
                .orElseThrow(() -> new RuntimeException("Model not found with name: " + command));
        return mapToDto(model);
    }

    private ModelDto mapToDto(Model model) {
        return ModelDto.builder()
                .id(model.getId())
                .name(model.getName())
                .brandId(model.getBrand().getId())
                .brandName(model.getBrand().getName())
                .build();
    }
}
