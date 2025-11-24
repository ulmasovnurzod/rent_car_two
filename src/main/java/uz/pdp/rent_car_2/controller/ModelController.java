
package uz.pdp.rent_car_2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.rent_car_2.dto.ApiResponse;
import uz.pdp.rent_car_2.dto.ModelCreateRequest;
import uz.pdp.rent_car_2.dto.ModelDto;
import uz.pdp.rent_car_2.service.ModelService;

import java.util.List;

@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
@Tag(name = "Model Management", description = "APIs for managing car models")
public class ModelController {
    
    private final ModelService modelService;
    
    @PostMapping
    @Operation(summary = "Create a new model")
    public ResponseEntity<ApiResponse<ModelDto>> createModel(@Valid @RequestBody ModelCreateRequest request) {
        ModelDto model = modelService.createModel(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Model created successfully", model));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get model by ID")
    public ResponseEntity<ApiResponse<ModelDto>> getModelById(@PathVariable Long id) {
        ModelDto model = modelService.getModelById(id);
        return ResponseEntity.ok(ApiResponse.success(model));
    }
    
    @GetMapping
    @Operation(summary = "Get all models")
    public ResponseEntity<ApiResponse<List<ModelDto>>> getAllModels() {
        List<ModelDto> models = modelService.getAllModels();
        return ResponseEntity.ok(ApiResponse.success(models));
    }
    
    @GetMapping("/brand/{brandId}")
    @Operation(summary = "Get models by brand ID")
    public ResponseEntity<ApiResponse<List<ModelDto>>> getModelsByBrandId(@PathVariable Long brandId) {
        List<ModelDto> models = modelService.getModelsByBrandId(brandId);
        return ResponseEntity.ok(ApiResponse.success(models));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update model")
    public ResponseEntity<ApiResponse<ModelDto>> updateModel(
            @PathVariable Long id,
            @Valid @RequestBody ModelCreateRequest request) {
        ModelDto model = modelService.updateModel(id, request);
        return ResponseEntity.ok(ApiResponse.success("Model updated successfully", model));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete model")
    public ResponseEntity<ApiResponse<Void>> deleteModel(@PathVariable Long id) {
        modelService.deleteModel(id);
        return ResponseEntity.ok(ApiResponse.success("Model deleted successfully", null));
    }
}
