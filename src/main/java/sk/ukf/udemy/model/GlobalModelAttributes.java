package sk.ukf.udemy.model;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import sk.ukf.udemy.service.OrderService;

@ControllerAdvice
public class GlobalModelAttributes {

    private final OrderService orderService;

    public GlobalModelAttributes(OrderService orderService) {
        this.orderService = orderService;
    }

    @ModelAttribute("pendingOrdersCount")
    public Long pendingOrdersCount(Authentication authentication) {

        if (authentication == null) {
            return 0L;
        }

        boolean isCook = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_COOK"));

        if (!isCook) {
            return 0L;
        }

        return orderService.countPendingOrders();
    }


    @ModelAttribute("readyOrdersCount")
    public Long readyOrdersCount(Authentication authentication) {

        if (authentication == null) {
            return 0L;
        }

        boolean isCourier = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_COURIER"));

        if (!isCourier) {
            return 0L;
        }

        return orderService.countReadyOrders();
    }

}
