package projectdemo_rentCar.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/termOfUser")
public class TermOfUserController {
    @GetMapping("/showTerm")
    public String showTermOfUser(){
        return "termOfUser";
    }
}
