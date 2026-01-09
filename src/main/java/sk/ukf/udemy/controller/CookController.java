package sk.ukf.udemy.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sk.ukf.udemy.config.UserPrincipal;
import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.User;
import sk.ukf.udemy.service.CookService;
import sk.ukf.udemy.service.OrderService;

@Controller
@RequestMapping("/cook/orders")
public class CookController {

    private final CookService cookService;
    private final OrderService orderService;

    public CookController(CookService cookService,
                          OrderService orderService) {
        this.cookService = cookService;
        this.orderService = orderService;
    }

    @GetMapping
    public String orders(
            @AuthenticationPrincipal UserPrincipal principal,
            Model model
    ) {
        User cook = principal.getUser();

        model.addAttribute("pendingOrders", cookService.getPendingOrders());
        model.addAttribute("myOrders", cookService.getMyPreparingOrders(cook));

        return "cook/orders";
    }


    @PostMapping("/{id}/take")
    public String takeOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        cookService.takeOrder(id, principal.getUser());
        return "redirect:/cook/orders";
    }


    @PostMapping("/{id}/finish")
    public String finishOrder(@PathVariable Long id,
                              @AuthenticationPrincipal UserPrincipal principal) {

        cookService.finishOrder(id, principal.getUser());
        return "redirect:/cook/orders";
    }



    @GetMapping("/{id}")
    public String cookOrderDetail(@PathVariable Long id,
                                  Model model) {

        Order order = orderService.findById(id);

        model.addAttribute("order", order);
        model.addAttribute("items", order.getItems());

        return "orders/detail";
    }

}
