package sk.ukf.udemy.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import sk.ukf.udemy.entity.Pizza;
import sk.ukf.udemy.entity.PizzaSize;
import sk.ukf.udemy.model.Cart;
import sk.ukf.udemy.service.PizzaService;
import sk.ukf.udemy.service.PizzaSizeService;

import java.util.List;


@Controller
@RequestMapping("/cart")
@SessionAttributes("cart")
public class CartController {

    private final PizzaService pizzaService;
    private final PizzaSizeService pizzaSizeService;

    public CartController(PizzaService pizzaService,
                          PizzaSizeService pizzaSizeService) {
        this.pizzaService = pizzaService;
        this.pizzaSizeService = pizzaSizeService;
    }

    @ModelAttribute("cart")
    public Cart cart() {
        return new Cart();
    }

    @GetMapping
    public String viewCart(@ModelAttribute("cart") Cart cart, Model model) {
        model.addAttribute("cart", cart);
        return "cart/index";
    }

    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long pizzaId,
            @RequestParam String sizeName,
            @ModelAttribute("cart") Cart cart
    ) {
        Pizza pizza = pizzaService.getPizzaById(pizzaId);
        PizzaSize size = pizzaSizeService.findByPizzaAndSize(pizzaId, sizeName);

        if (!pizza.isOrderable()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pizza obsahuje neaktívne ingrediencie"
            );
        }
        cart.addPizza(pizza, size);

        return "redirect:/cart";
    }


    @PostMapping("/update")
    public String updateCart(@RequestParam List<String> keys,
                             @RequestParam List<Integer> quantities,
                             @ModelAttribute("cart") Cart cart) {

        for (int i = 0; i < keys.size(); i++) {
            int quantity = quantities.get(i);

            if (quantity <= 0) {
                cart.removePizza(keys.get(i));
            } else {
                cart.updateQuantity(keys.get(i), quantity);
            }
        }

        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam String key,
                                 @ModelAttribute("cart") Cart cart) {

        cart.removePizza(key);
        return "redirect:/cart";
    }



}
