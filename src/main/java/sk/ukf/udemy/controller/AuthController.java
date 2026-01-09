package sk.ukf.udemy.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import sk.ukf.udemy.dto.UserRegisterDto;
import sk.ukf.udemy.entity.User;
import sk.ukf.udemy.service.UserService;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Login stránka (Spring Security)
     */
    @GetMapping("/login")
    public String showLoginPage() {
        return "auth/login";
    }

    /**
     * Registračný formulár
     */
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegisterDto());
        return "auth/register";
    }


    /**
     * Spracovanie registrácie
     */
    @PostMapping("/register")
    public String createUser(
            @Valid @ModelAttribute("user") UserRegisterDto dto,
            BindingResult bindingResult
    ) {

        // ===== VALIDÁCIA TELEFÓNU (IBA RAZ) =====
        if (!bindingResult.hasFieldErrors("phone")) {
            String phone = dto.getPhone();
            if (phone == null || !phone.matches("^(09\\d{8}|\\+4219\\d{8})$")) {
                bindingResult.rejectValue(
                        "phone",
                        "phone.invalid",
                        "Telefónne číslo musí byť vo formáte 09xxxxxxxx alebo +4219xxxxxxxx"
                );
            }
        }


        // ===== VALIDÁCIA FORMULÁRA =====
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.register(dto);
            return "redirect:/auth/login?register=true";

        } catch (IllegalArgumentException e) {

            bindingResult.rejectValue(
                    "email",
                    "email.exists",
                    e.getMessage()
            );

            return "auth/register";
        }
    }



    /**
     * Access denied / error stránka
     */
    @GetMapping("/error")
    public String showErrorPage() {
        return "auth/error";
    }
}
