package sk.ukf.udemy.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sk.ukf.udemy.entity.Ingredient;
import sk.ukf.udemy.entity.Pizza;
import sk.ukf.udemy.service.IngredientService;
import sk.ukf.udemy.service.PizzaService;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;
    private final PizzaService pizzaService;

    public IngredientController(IngredientService ingredientService, PizzaService pizzaService) {
        this.ingredientService = ingredientService;
        this.pizzaService = pizzaService;
    }

    /* =======================
       LIST
       ======================= */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("activeIngredients", ingredientService.getActiveIngredients());
        model.addAttribute("inactiveIngredients", ingredientService.getInactiveIngredients());
        return "ingredient/list";
    }


    /* =======================
       CREATE (FORM)
       ======================= */
    @GetMapping("/new")
    public String createForm(Model model) {
        Ingredient ingredient = new Ingredient();
        ingredient.setActive(true);

        model.addAttribute("ingredient", ingredient);
        model.addAttribute("pizzas", pizzaService.getActivePizzas()); // aktívne pizze
        model.addAttribute("selectedPizzaIds", List.of());

        return "ingredient/form";
    }

    /* =======================
       CREATE (SUBMIT)
       ======================= */
    @PostMapping("/create")
    public String create(
            @ModelAttribute("ingredient") Ingredient ingredient,
            @RequestParam(value = "pizzaIds", required = false) List<Long> pizzaIds
    ) {
        // defaulty pri novej ingrediencii
        ingredient.setActive(true);

        Ingredient saved = ingredientService.save(ingredient);
        syncIngredientToPizzas(saved, pizzaIds);

        return "redirect:/admin/ingredients";
    }

    /* =======================
       EDIT (FORM)
       ======================= */
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Ingredient ingredient = ingredientService.getById(id);

        List<Long> selectedPizzaIds = ingredient.getPizzas() == null
                ? List.of()
                : ingredient.getPizzas().stream()
                .map(Pizza::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        model.addAttribute("ingredient", ingredient);
        model.addAttribute("pizzas", pizzaService.getActivePizzas());
        model.addAttribute("selectedPizzaIds", selectedPizzaIds);

        return "ingredient/form";
    }

    /* =======================
       UPDATE (SUBMIT)
       ======================= */
    @PostMapping("/update/{id}")
    public String update(
            @PathVariable Long id,
            @ModelAttribute("ingredient") Ingredient formIngredient,
            @RequestParam(value = "pizzaIds", required = false) List<Long> pizzaIds
    ) {
        Ingredient existing = ingredientService.getById(id);

        // update len povolených polí
        existing.setName(formIngredient.getName());
        existing.setAllergenInfo(formIngredient.getAllergenInfo());
        existing.setVegan(formIngredient.isVegan());
        // active nemeníme cez form (len cez deactivate), ale ak ho v šablóne posielaš, môžeš to povoliť:
        // existing.setActive(formIngredient.isActive());

        Ingredient saved = ingredientService.save(existing);
        syncIngredientToPizzas(saved, pizzaIds);

        return "redirect:/admin/ingredients";
    }

    /* =======================
       SOFT DELETE (active=false)
       ======================= */
    @PostMapping("/deactivate/{id}")
    public String deactivate(@PathVariable Long id) {
        ingredientService.delete(id); // vo vašom service to nastaví active=false
        return "redirect:/admin/ingredients";
    }

    /* =======================
       HELPERS: sync do pizza_ingredient
       (v JPA sa to robí cez owning side = Pizza)
       ======================= */
    private void syncIngredientToPizzas(Ingredient ingredient, List<Long> pizzaIds) {
        Set<Long> selected = (pizzaIds == null) ? Set.of() : new HashSet<>(pizzaIds);

        // pracujeme len s aktívnymi pizzami (podľa zadania)
        List<Pizza> pizzas = pizzaService.getActivePizzas();

        for (Pizza pizza : pizzas) {
            boolean shouldHave = selected.contains(pizza.getId());

            if (shouldHave) {
                addIngredientIfMissing(pizza, ingredient);
            } else {
                removeIngredientIfPresent(pizza, ingredient.getId());
            }

            pizzaService.save(pizza);
        }
    }

    private void addIngredientIfMissing(Pizza pizza, Ingredient ingredient) {
        if (pizza.getIngredients() == null) {
            pizza.setIngredients(new HashSet<>());
        }

        boolean exists = pizza.getIngredients().stream()
                .anyMatch(i -> i.getId() != null && i.getId().equals(ingredient.getId()));

        if (!exists) {
            pizza.getIngredients().add(ingredient);
        }
    }

    private void removeIngredientIfPresent(Pizza pizza, Long ingredientId) {
        if (pizza.getIngredients() == null || ingredientId == null) return;

        pizza.getIngredients().removeIf(i -> i.getId() != null && i.getId().equals(ingredientId));
    }

    @PostMapping("/activate/{id}")
    public String activate(@PathVariable Long id) {
        ingredientService.activate(id);
        return "redirect:/admin/ingredients";
    }

}
