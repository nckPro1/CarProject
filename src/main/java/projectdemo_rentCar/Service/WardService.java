package projectdemo_rentCar.Service;

import projectdemo_rentCar.Repository.WardRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WardService {
    private final WardRepository wardRepository;

    
    public WardService(WardRepository wardRepository) {
        this.wardRepository = wardRepository;
    }

    public List<String> getAllLocationSuggestions(String keyword) {
        String searchTerm = "%" + keyword + "%";
        List<String> suggestions = wardRepository.findAllLocationSuggestions(searchTerm);
        return suggestions.size() > 10 ? suggestions.subList(0, 20) : suggestions; // Giới hạn 10 gợi ý
    }
}