package uz.pdp.rent_car_2.service;

import uz.pdp.rent_car_2.dto.BrandCreateRequest;
import uz.pdp.rent_car_2.dto.BrandDto;
import java.util.List;

public interface BrandService {
    BrandDto createBrand(BrandCreateRequest request);
    BrandDto getBrandById(Long id);
    List<BrandDto> getAllBrands();
    BrandDto updateBrand(Long id, BrandCreateRequest request);
    void deleteBrand(Long id);
    BrandDto findByName(String command);

}
