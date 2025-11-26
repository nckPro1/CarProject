package projectdemo_rentCar.Service;

import projectdemo_rentCar.Entity.CarBrand;
import projectdemo_rentCar.Repository.CarBrandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CarBrandService {

    private final CarBrandRepository carBrandRepository;

    public CarBrandService(CarBrandRepository carBrandRepository) {
        this.carBrandRepository = carBrandRepository;
    }

    public List<CarBrand> getAllBrands() {
        return carBrandRepository.findAll();
    }

    public Optional<CarBrand> getBrandById(Long id) {
        return carBrandRepository.findById(id);
    }

    public Optional<CarBrand> getBrandByName(String name) {
        return carBrandRepository.findByName(name);
    }

    public List<CarBrand> searchBrands(String name) {
        return carBrandRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional
    public CarBrand saveBrand(CarBrand brand) {
        return carBrandRepository.save(brand);
    }

    @Transactional
    public void deleteBrand(Long id) {
        carBrandRepository.deleteById(id);
    }

    public boolean existsByName(String name) {
        return carBrandRepository.existsByName(name);
    }
} 