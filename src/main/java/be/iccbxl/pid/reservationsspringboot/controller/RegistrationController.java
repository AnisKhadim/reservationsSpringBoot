package be.iccbxl.pid.reservationsspringboot.controller;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import be.iccbxl.pid.reservationsspringboot.dto.UserRegistrationDto;
import be.iccbxl.pid.reservationsspringboot.service.EmailService;
import be.iccbxl.pid.reservationsspringboot.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class RegistrationController {

    private final UserService userService;
    private final EmailService emailService;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "authentication/register";
    }

    // Appelé par register.js pendant que l'internaute écrit
    @PostMapping("/register/check")
    @ResponseBody
    public Map<String, Boolean> checkAvailability(@RequestParam(required = false) String login,
                                                  @RequestParam(required = false) String email) {
        boolean available = (login == null || userService.isLoginAvailable(login))
                && (email == null || userService.isEmailAvailable(email));
        return Map.of("available", available);
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto dto,
                               BindingResult result, Model model, RedirectAttributes redirAttrs) {

        // Vérification de doublons : l'erreur s'affiche sous le bon champ
        if (!userService.isLoginAvailable(dto.getLogin())) {
            result.rejectValue("login", "login.used", "Ce login est déjà utilisé");
        }
        if (!userService.isEmailAvailable(dto.getEmail())) {
            result.rejectValue("email", "email.used", "Cet email est déjà utilisé");
        }

        if (result.hasErrors()) {
            model.addAttribute("errorMessage", "Erreurs de validation !");
            return "authentication/register";
        }

        userService.registerFromDto(dto);
        emailService.sendRegistrationMail(dto.getEmail(), dto.getFirstname());
        redirAttrs.addFlashAttribute("successMessage",
                "Inscription réussie ! Un email de confirmation vous a été envoyé. Vous pouvez vous connecter.");
        return "redirect:/login";
    }
}