package uz.pdp.rent_car_2.service;

import uz.pdp.rent_car_2.dto.ModelCreateRequest;
import uz.pdp.rent_car_2.dto.ModelDto;

import java.util.List;

public interface ModelService {
    ModelDto createModel(ModelCreateRequest request);
    ModelDto getModelById(Long id);
    List<ModelDto> getAllModels();
    List<ModelDto> getModelsByBrandId(Long brandId);
    ModelDto updateModel(Long id, ModelCreateRequest request);
    void deleteModel(Long id);
    ModelDto findByName(String command);
}
