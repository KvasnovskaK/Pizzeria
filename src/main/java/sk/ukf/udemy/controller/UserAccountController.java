package sk.ukf.udemy.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.udemy.dao.UserRepository;
import sk.ukf.udemy.dto.PasswordDto;
import sk.ukf.udemy.entity.User;
import sk.ukf.udemy.service.FileStorageService;
import sk.ukf.udemy.service.UserService;
import org.springframework.web.multipart.MultipartFile;


import java.security.Principal;

@Controller
public class UserAccountController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    public UserAccountController(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 UserService userService,
                                 FileStorageService fileStorageService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.fileStorageService = fileStorageService;

    }

    /* ================= DETAIL ÚČTU ================= */

    @GetMapping("/account")
    public String account(@AuthenticationPrincipal UserDetails userDetails,
                          Model model) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);
        return "account/detail";
    }

    /* ================= EDIT PROFIL ================= */

    @GetMapping("/account/edit")
    public String editForm(@AuthenticationPrincipal UserDetails userDetails,
                           @RequestParam(required = false) Long userId,
                           Model model) {

        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        User user;

        if (isAdmin && userId != null) {
            user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            model.addAttribute("adminEdit", true);
        } else {
            user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        model.addAttribute("user", user);
        return "account/edit";
    }



    @PostMapping("/account/edit")
    public String saveEdit(@AuthenticationPrincipal UserDetails userDetails,
                           @ModelAttribute("user") User formUser,
                           @RequestParam(required = false) Boolean adminEdit,
                           @RequestParam(required = false) Long userId,
                           @RequestParam(required = false) MultipartFile profileImageFile,
                           RedirectAttributes ra) {


        User user;


        // ===== KTO UPRAVUJE =====
        if (Boolean.TRUE.equals(adminEdit) && userId != null) {
            // ADMIN upravuje cudzieho používateľa
            user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            // používateľ upravuje seba
            user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        String originalEmail = user.getEmail();


        // ===== ULOŽENIE BEŽNÝCH POLÍ =====
        user.setFirstName(formUser.getFirstName());
        user.setLastName(formUser.getLastName());
        user.setPhone(formUser.getPhone());
        user.setAddress(formUser.getAddress());

        // ===== VALIDÁCIA TELEFÓNNEHO ČÍSLA =====
        // ===== VALIDÁCIA TELEFÓNNEHO ČÍSLA =====
        String phone = formUser.getPhone();

        if (phone != null && !phone.isBlank()) {

            // povolené formáty:
            // 09XXXXXXXX
            // +4219XXXXXXXX
            String phoneRegex = "^(09\\d{8}|\\+4219\\d{8})$";

            if (!phone.matches(phoneRegex)) {
                ra.addFlashAttribute(
                        "error",
                        "Telefónne číslo musí byť vo formáte 09XXXXXXXX alebo +4219XXXXXXXX"
                );

                return Boolean.TRUE.equals(adminEdit)
                        ? "redirect:/admin/users/" + user.getId() + "/edit"
                        : "redirect:/account/edit";
            }
        }

        // ===== PROFILOVÁ FOTKA =====
        if (profileImageFile != null && !profileImageFile.isEmpty()) {
            try {
                String filename = fileStorageService.storeProfileImage(profileImageFile);
                user.setProfileImage(filename);
            } catch (Exception e) {
                ra.addFlashAttribute("error", "Nepodarilo sa uložiť profilovú fotku.");
                return Boolean.TRUE.equals(adminEdit)
                        ? "redirect:/admin/users/" + user.getId() + "/edit"
                        : "redirect:/account/edit";
            }
        }


        // ===== EMAIL =====
        String newEmail = formUser.getEmail();
        if (newEmail != null && !newEmail.equals(user.getEmail())) {

            if (userRepository.existsByEmailAndIdNot(newEmail, user.getId())) {
                ra.addFlashAttribute(
                        "error",
                        "Tento e-mail je už používaný iným používateľom."
                );
                return Boolean.TRUE.equals(adminEdit)
                        ? "redirect:/admin/users/" + user.getId() + "/edit"
                        : "redirect:/account/edit";
            }

            user.setEmail(newEmail);
        }


        userRepository.save(user);

// ===== ADMIN =====
        if (Boolean.TRUE.equals(adminEdit)) {
            ra.addFlashAttribute("success", "Profil bol uložený.");
            return "redirect:/admin/users";
        }

// ===== EMAIL SA ZMENIL → PRESMEROVAŤ NA INFO STRÁNKU =====
        if (!originalEmail.equals(user.getEmail())) {
            return "redirect:/account/email-changed";
        }

// ===== BEŽNÝ UPDATE BEZ ZMENY EMAILU =====
        ra.addFlashAttribute("success", "Profil bol uložený.");
        return "redirect:/account";

    }



    /* ================= ZMENA HESLA ================= */

    @GetMapping("/account/password")
    public String passwordForm(Model model) {
        model.addAttribute("passwordDto", new PasswordDto());
        return "account/password";
    }

    @PostMapping("/account/password")
    public String changeOwnPassword(
            @Valid @ModelAttribute("passwordDto") PasswordDto dto,
            BindingResult bindingResult,
            Authentication authentication,
            Model model
    ) {

        if (bindingResult.hasErrors()) {
            return "account/password";
        }

        try {
            userService.changePassword(authentication.getName(), dto);
            return "redirect:/account/password-success";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "account/password";
        }
    }

    @GetMapping("/account/password-success")
    public String passwordSuccess() {
        return "account/password-success";
    }

    @GetMapping("/account/email-changed")
    public String emailChanged() {
        return "account/email-changed";
    }



}
