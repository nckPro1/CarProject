package projectdemo_rentCar.Controller;

import projectdemo_rentCar.Entity.Address;
import projectdemo_rentCar.Entity.Ward;
import projectdemo_rentCar.Repository.AddressRepository;
import projectdemo_rentCar.Repository.WardRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class AddressController {
    private final WardRepository wardRepository;
    private final AddressRepository addressRepository;

    public AddressController(WardRepository wardRepository, AddressRepository addressRepository) {
        this.wardRepository = wardRepository;
        this.addressRepository = addressRepository;
    }



    @PostMapping("/address")
    public String saveAddress(@RequestParam("city") String city,
                              @RequestParam("district") String district,
                              @RequestParam("ward") String wardName,
                              @RequestParam("addressNumber") String addressNumber) {
        Ward ward = wardRepository.findByWard(wardName)
                .orElseThrow(() -> new IllegalArgumentException("Invalid ward name: " + wardName));
        Address address = new Address();

        address.setWard(ward);
        address.setAddressNumber(addressNumber);
        addressRepository.save(address);
        return "redirect:/address";
    }


}
