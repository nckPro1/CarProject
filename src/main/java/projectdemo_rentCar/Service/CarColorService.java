package projectdemo_rentCar.Service;

import projectdemo_rentCar.Entity.CarColor;
import projectdemo_rentCar.Repository.CarColorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CarColorService {

    private final CarColorRepository carColorRepository;

    public CarColorService(CarColorRepository carColorRepository) {
        this.carColorRepository = carColorRepository;
    }

    public List<CarColor> getAllColors() {
        return carColorRepository.findAll();
    }

    public Optional<CarColor> getColorById(Long id) {
        return carColorRepository.findById(id);
    }

    public Optional<CarColor> getColorByName(String name) {
        return carColorRepository.findByName(name);
    }

    public List<CarColor> searchColors(String name) {
        return carColorRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional
    public CarColor saveColor(CarColor color) {
        return carColorRepository.save(color);
    }

    @Transactional
    public void deleteColor(Long id) {
        carColorRepository.deleteById(id);
    }

    public boolean existsByName(String name) {
        return carColorRepository.existsByName(name);
    }
} 