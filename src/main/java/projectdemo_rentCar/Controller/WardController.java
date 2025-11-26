package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.Ward;
import projectdemo_rentCar.Repository.WardRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class WardController {
    private final WardRepository wardRepository;

    public WardController(WardRepository wardRepository) {
        this.wardRepository = wardRepository;
    }



    @GetMapping("/districts")
    @ResponseBody
    public List<String> getDistricts(String city) {
        return wardRepository.findByCityProvince(city).stream()
                .map(Ward::getDistrict)
                .distinct()
                .collect(Collectors.toList());
    }

    @GetMapping("/wardsByDistrict")
    @ResponseBody
    public List<Map<String, String>> getWardsByDistrict(String district) {
        List<Ward> wards = wardRepository.findByDistrict(district);

        return wards.stream()
                .map(w -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("wardCode", String.valueOf(w.getWardCode()));
                    map.put("ward", w.getWard());
                    return map;
                })
                .collect(Collectors.toList());
    }
}