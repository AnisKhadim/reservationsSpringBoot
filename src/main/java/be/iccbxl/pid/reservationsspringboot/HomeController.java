package be.iccbxl.pid.reservationsspringboot;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index(
            @RequestParam(required = false) final Boolean accessDenied,
            final Model model) {

        if (accessDenied == Boolean.TRUE) {
            model.addAttribute("errorMessage", "Accès refusé : cette action est réservée aux administrateurs.");
        }

        return "home";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/terms")
    public String terms() {
        return "terms";
    }
}