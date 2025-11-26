package projectdemo_rentCar.Service;

import projectdemo_rentCar.Entity.CarModel;
import projectdemo_rentCar.Repository.CarModelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CarModelService {

    private final CarModelRepository carModelRepository;

    public CarModelService(CarModelRepository carModelRepository) {
        this.carModelRepository = carModelRepository;
    }

    public List<CarModel> getAllModels() {
        return carModelRepository.findAll();
    }

    public Optional<CarModel> getModelById(Long id) {
        return carModelRepository.findById(id);
    }
    public Optional<CarModel> getModelByName(String name) {
        return carModelRepository.findByName(name);
    }
    public List<CarModel> getModelsByBrandId(Long brandId) {
        return carModelRepository.findByBrandId(brandId);
    }

    public Optional<CarModel> getModelByNameAndBrandId(String name, Long brandId) {
        return carModelRepository.findByNameAndBrandId(name, brandId);
    }

    public List<CarModel> searchModels(String name) {
        return carModelRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional
    public CarModel saveModel(CarModel model) {
        return carModelRepository.save(model);
    }

    @Transactional
    public void deleteModel(Long id) {
        carModelRepository.deleteById(id);
    }

    public boolean existsByNameAndBrandId(String name, Long brandId) {
        return carModelRepository.existsByNameAndBrandId(name, brandId);
    }
} 