
package uz.pdp.rent_car_2.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.rent_car_2.dto.BrandCreateRequest;
import uz.pdp.rent_car_2.dto.BrandDto;
import uz.pdp.rent_car_2.entity.Brand;
import uz.pdp.rent_car_2.repository.BrandRepository;
import uz.pdp.rent_car_2.service.BrandService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {
    
    private final BrandRepository brandRepository;
    
    @Override
    @Transactional
    public BrandDto createBrand(BrandCreateRequest request) {
        if (brandRepository.existsByName(request.getName())) {
            throw new RuntimeException("Brand already exists");
        }
        
        Brand brand = Brand.builder()
                .name(request.getName())
                .logoUrl(request.getLogoUrl())
                .description(request.getDescription())
                .build();
        
        brand = brandRepository.save(brand);
        return mapToDto(brand);
    }
    
    @Override
    public BrandDto getBrandById(Long id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        return mapToDto(brand);
    }
    
    @Override
    public List<BrandDto> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public BrandDto updateBrand(Long id, BrandCreateRequest request) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        
        brand.setName(request.getName());
        brand.setLogoUrl(request.getLogoUrl());
        brand.setDescription(request.getDescription());
        
        brand = brandRepository.save(brand);
        return mapToDto(brand);
    }
    
    @Override
    @Transactional
    public void deleteBrand(Long id) {
        if (!brandRepository.existsById(id)) {
            throw new RuntimeException("Brand not found");
        }
        brandRepository.deleteById(id);
    }

    @Override
    public BrandDto findByName(String command) {
        Brand brand = brandRepository.findByName(command)
                .orElseThrow(() -> new RuntimeException("Brand topilmadi: " + command));

        return BrandDto.builder()
                .id(brand.getId())
                .name(brand.getName())
                .description(brand.getDescription())
                .logoUrl(brand.getLogoUrl())
                .build();
    }

    private BrandDto mapToDto(Brand brand) {
        return BrandDto.builder()
                .id(brand.getId())
                .name(brand.getName())
                .logoUrl(brand.getLogoUrl())
                .description(brand.getDescription())
                .build();
    }
}
