package sk.ukf.udemy.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import sk.ukf.udemy.config.UserPrincipal;
import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.service.CourierService;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/courier/orders")
public class CourierController {

    private final CourierService courierService;

    public CourierController(CourierService courierService) {
        this.courierService = courierService;
    }

    @GetMapping
    public String orders(@AuthenticationPrincipal UserPrincipal principal,
                         Model model) {

        model.addAttribute("readyOrders",
                courierService.getReadyOrders());

        model.addAttribute("myOrders",
                courierService.getMyDeliveringOrders(principal.getUser()));

        return "courier/orders";
    }

    @PostMapping("/{id}/take")
    public String takeOrder(@PathVariable Long id,
                            @AuthenticationPrincipal UserPrincipal principal) {

        courierService.takeOrder(id, principal.getUser());
        return "redirect:/courier/orders";
    }

    @PostMapping("/{id}/finish")
    public String finishOrder(@PathVariable Long id,
                              @AuthenticationPrincipal UserPrincipal principal) {

        courierService.finishOrder(id, principal.getUser());
        return "redirect:/courier/orders";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id,
                              @AuthenticationPrincipal UserPrincipal principal,
                              Model model) {

        Order order = courierService.getOrderForCourierDetail(id, principal.getUser());

        model.addAttribute("order", order);
        model.addAttribute("items", order.getItems());

        return "orders/detail";
    }


}
