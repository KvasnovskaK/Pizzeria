package sk.ukf.udemy.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.server.ResponseStatusException;
import sk.ukf.udemy.config.UserPrincipal;
import sk.ukf.udemy.dao.OrderItemRepository;
import sk.ukf.udemy.dao.OrderRepository;
import sk.ukf.udemy.entity.*;
import sk.ukf.udemy.model.Cart;
import sk.ukf.udemy.service.OrderService;
import sk.ukf.udemy.service.PizzaService;
import sk.ukf.udemy.service.PizzaSizeService;
import sk.ukf.udemy.service.UserService;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/orders")
@SessionAttributes("cart")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PizzaService pizzaService;
    private final PizzaSizeService pizzaSizeService;

    public OrderController(OrderService orderService,
                           UserService userService,
                           OrderRepository orderRepository,
                           OrderItemRepository orderItemRepository,
                           PizzaService pizzaService,
                           PizzaSizeService pizzaSizeService) {
        this.orderService = orderService;
        this.userService = userService;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.pizzaService = pizzaService;
        this.pizzaSizeService = pizzaSizeService;
    }

    @ModelAttribute("cart")
    public Cart cart() {
        return new Cart();
    }

    /* ================= LIST ================= */
    @GetMapping
    public String orders(Model model, Principal principal) {
        User user = userService.findByEmail(principal.getName());

        model.addAttribute(
                "orders",
                orderRepository.findByUserOrderByCreatedAtDesc(user)
        );

        return "orders/list";
    }


    /* ================= DETAIL ================= */
    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id,
                              Model model,
                              @AuthenticationPrincipal UserPrincipal principal) {

        Order order = orderService.findById(id);

        boolean isAdmin = isAdmin(principal);
        boolean isOwner = order.getUser().getId().equals(principal.getUser().getId());

        if (!isAdmin && !isOwner) {
            return "redirect:/orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("items", order.getItems());


        return "orders/detail";
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getUser().hasRole("ADMIN");
    }

    /* ================= CREATE ================= */
    @PostMapping("/create")
    public String createOrder(@ModelAttribute("cart") Cart cart,
                              @AuthenticationPrincipal UserPrincipal principal,
                              SessionStatus sessionStatus) {

        orderService.createOrderFromCart(cart, principal.getUser());
        sessionStatus.setComplete();

        return "redirect:/orders";
    }


    /* ================= EDIT ================= */
    @GetMapping("/{id}/edit")
    public String editOrder(@PathVariable Long id,
                            @AuthenticationPrincipal UserPrincipal principal,
                            Model model) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        boolean isAdmin = isAdmin(principal);
        boolean isOwner = order.getUser().getId().equals(principal.getUser().getId());

        if ((!isAdmin && !isOwner) || !order.getStatus().equals("pending")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        // MAPA veľkostí pre každú pizzu v objednávke
        Map<Long, List<PizzaSize>> pizzaSizes = new HashMap<>();

        for (OrderItem item : order.getItems()) {
            Pizza pizza = pizzaService.findByName(item.getPizzaName());
            pizzaSizes.put(
                    item.getId(),
                    pizzaSizeService.findByPizzaId(pizza.getId())
            );
        }

        model.addAttribute("order", order);
        model.addAttribute("pizzaSizes", pizzaSizes);

        return "orders/edit";
    }



    /* ================= UPDATE ================= */
    @PostMapping("/{id}/update")
    public String updateOrder(@PathVariable Long id,
                              @RequestParam List<Long> itemIds,
                              @RequestParam List<Integer> quantities,
                              @RequestParam List<String> sizes,
                              @AuthenticationPrincipal UserPrincipal principal) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        boolean isAdmin = isAdmin(principal);
        boolean isOwner = order.getUser().getId().equals(principal.getUser().getId());

        if ((!isAdmin && !isOwner) || !order.getStatus().equals("pending")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < itemIds.size(); i++) {

            OrderItem item = orderItemRepository.findById(itemIds.get(i))
                    .orElseThrow();

            // zmena veľkosti → zmena ceny
            if (!item.getSizeName().equals(sizes.get(i))) {

                Pizza pizza = pizzaService.findByName(item.getPizzaName());
                PizzaSize size = pizzaSizeService
                        .findByPizzaAndSize(pizza.getId(), sizes.get(i));

                item.setSizeName(size.getSizeName());
                item.setUnitPrice(size.getPrice());
            }

            item.setQuantity(quantities.get(i));

            BigDecimal itemTotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(itemTotal);
        }

        if (total.compareTo(BigDecimal.ZERO) == 0) {
            orderRepository.delete(order);
            return "redirect:/orders";
        }

        order.setTotalPrice(total);
        orderRepository.save(order);

        if (isAdmin) {
            return "redirect:/admin/orders/" + id;
        }

        return "redirect:/orders/" + id;
    }





    /* ================= DELETE ITEM ================= */

    @PostMapping("/item/{id}/delete")
    public String deleteItem(@PathVariable Long id,
                             @AuthenticationPrincipal UserPrincipal principal) {

        OrderItem item = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Order order = item.getOrder();

        boolean isAdmin = isAdmin(principal);
        boolean isOwner = order.getUser().getId().equals(principal.getUser().getId());

        if ((!isAdmin && !isOwner) || !order.getStatus().equals("pending")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        order.getItems().remove(item);
        orderItemRepository.delete(item);

        BigDecimal newTotal = calculateTotal(order);

        if (newTotal.compareTo(BigDecimal.ZERO) == 0) {
            orderRepository.delete(order);
            return "redirect:/orders";
        }

        order.setTotalPrice(newTotal);
        orderRepository.save(order);

        return "redirect:/orders/" + order.getId() + "/edit";
    }


    private BigDecimal calculateTotal(Order order) {
        return order.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }




    /* ================= CANCEL ================= */

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id,
                              @AuthenticationPrincipal UserPrincipal principal) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        boolean isAdmin = isAdmin(principal);
        boolean isOwner = order.getUser().getId().equals(principal.getUser().getId());

        if ((!isAdmin && !isOwner) || !order.getStatus().equals("pending")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        orderRepository.delete(order);
        return "redirect:/orders";
    }


}




