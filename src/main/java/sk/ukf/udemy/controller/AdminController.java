package sk.ukf.udemy.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.udemy.dao.OrderRepository;
import sk.ukf.udemy.dao.RoleRepository;
import sk.ukf.udemy.dao.UserRepository;
import sk.ukf.udemy.dto.PasswordDto;
import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.Role;
import sk.ukf.udemy.entity.User;
import sk.ukf.udemy.service.UserService;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final OrderRepository orderRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository,
                           UserService userService,
                           OrderRepository orderRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.orderRepository = orderRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /* ================= DASHBOARD ================= */

    @GetMapping
    public String dashboard(Model model) {

        model.addAttribute("usersCount", userRepository.count());
        model.addAttribute("ordersPending", orderRepository.countByStatus("pending"));
        model.addAttribute("ordersPreparing", orderRepository.countByStatus("preparing"));
        model.addAttribute("ordersReady", orderRepository.countByStatus("ready"));
        model.addAttribute("ordersDelivering", orderRepository.countByStatus("delivering"));
        model.addAttribute("ordersDelivered", orderRepository.countByStatus("delivered"));

        return "admin/dashboard";
    }

    /* ================= USERS ================= */

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("roles", roleRepository.findAll());
        return "admin/users";
    }


    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam String roleName) {

        var user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Používateľ sa nenašil"));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rola sa nenašla"));

        user.getRoles().clear();
        user.getRoles().add(role);

        userRepository.save(user);

        return "redirect:/admin/users";
    }

    @GetMapping("/users/{id}/edit")
    public String editUserAsAdmin(@PathVariable Long id, Model model) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Používateľ sa nenašil"));

        model.addAttribute("user", user);
        model.addAttribute("adminEdit", true);

        return "account/edit";
    }

    @PostMapping("/users/{id}/edit")
    public String updateUserAsAdmin(
            @PathVariable Long id,
            @RequestParam String email,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
            RedirectAttributes ra
    ) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Používateľ sa nenašiel"));

        String oldEmail = user.getEmail();

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setAddress(address);

        // validácia telefónu
        if (phone != null && !phone.isBlank()) {
            if (!phone.matches("^(09\\d{8}|\\+4219\\d{8})$")) {
                ra.addFlashAttribute(
                        "error",
                        "Telefónne číslo musí byť vo formáte 09XXXXXXXX alebo +4219XXXXXXXX"
                );
                return "redirect:/admin/users/" + id + "/edit";
            }
        }

        // PROFILOVÁ FOTKA
        try {
            if (profileImage != null && !profileImage.isEmpty()) {
                String filename = userService.storeProfileImage(profileImage);
                user.setProfileImage(filename);
            }
        } catch (IOException e) {
            ra.addFlashAttribute("error", "Nepodarilo sa uložiť profilový obrázok.");
            return "redirect:/admin/users/" + id + "/edit";
        }

        // EMAIL – kontrola duplicity
        if (!email.equalsIgnoreCase(oldEmail)) {
            if (userRepository.existsByEmailAndIdNot(email, user.getId())) {
                ra.addFlashAttribute("error", "Tento email je už používaný.");
                return "redirect:/admin/users/" + id + "/edit";
            }
            user.setEmail(email);
        }

        try {
            userService.save(user);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "Tento email je už používaný.");
            return "redirect:/admin/users/" + id + "/edit";
        }

        ra.addFlashAttribute("success", "Profil bol uložený.");
        return "redirect:/admin/users";
    }


    @PostMapping("/users/{id}/password")
    public String adminChangeUserPassword(
            @PathVariable Long id,
            @Valid @ModelAttribute("passwordDto") PasswordDto dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes ra
    ) {
        User user = userService.findById(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("adminEdit", true);
            return "account/password";
        }

        try {
            userService.changePasswordAsAdmin(user, dto);

            ra.addFlashAttribute(
                    "success",
                    "Heslo používateľa bolo úspešne zmenené."
            );

            // ⬅️ DÔLEŽITÉ: redirect späť do admin sekcie
            return "redirect:/admin/users";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            model.addAttribute("adminEdit", true);
            return "account/password";
        }
    }



    @GetMapping("/users/{id}/password")
    public String adminPasswordForm(@PathVariable Long id, Model model) {

        User user = userService.findById(id);

        model.addAttribute("user", user);
        model.addAttribute("passwordDto", new PasswordDto());
        model.addAttribute("adminEdit", true);

        return "account/password";
    }



    /* ================= ORDERS ================= */

    @GetMapping("/orders")
    public String orders(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) List<String> statuses,
            @RequestParam(required = false) BigDecimal priceFrom,
            @RequestParam(required = false) BigDecimal priceTo,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,

            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {

        Pageable pageable = PageRequest.of(
                page,
                15,
                Sort.by("createdAt").descending()
        );

        Page<Order> ordersPage = orderRepository.searchOrders(
                userId,
                statuses == null || statuses.isEmpty() ? null : statuses,
                priceFrom,
                priceTo,
                dateFrom != null ? dateFrom.atStartOfDay() : null,
                dateTo != null ? dateTo.atTime(LocalTime.MAX) : null,
                pageable
        );

        List<User> customers = userRepository.findByRoles_Name("CUSTOMER");

        model.addAttribute("orders", ordersPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", ordersPage.getTotalPages());

        // spätné hodnoty filtrov
        model.addAttribute("users", customers);
        model.addAttribute("selectedUserId", userId);
        model.addAttribute("selectedStatuses", statuses);
        model.addAttribute("priceFrom", priceFrom);
        model.addAttribute("priceTo", priceTo);
        model.addAttribute("dateFrom", dateFrom);
        model.addAttribute("dateTo", dateTo);

        return "admin/orders";
    }


    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("order", order);
        return "admin/order-detail";
    }

    @GetMapping("/orders/{id}/edit")
    public String editOrderAsAdmin(@PathVariable Long id) {
        return "redirect:/orders/edit/" + id;
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrderAsAdmin(@PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow();

        if (!order.getStatus().equals("pending")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        orderRepository.delete(order);

        return "redirect:/admin/orders";
    }


   }

