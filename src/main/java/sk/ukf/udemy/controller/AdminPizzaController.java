package sk.ukf.udemy.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sk.ukf.udemy.entity.Pizza;
import sk.ukf.udemy.service.FileStorageService;
import sk.ukf.udemy.service.IngredientService;
import sk.ukf.udemy.service.PizzaService;
import sk.ukf.udemy.service.TagService;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin/pizza")
public class AdminPizzaController {

    private final PizzaService pizzaService;
    private final IngredientService ingredientService;
    private final TagService tagService;
    private final FileStorageService fileStorageService;

    public AdminPizzaController(
            PizzaService pizzaService,
            IngredientService ingredientService,
            TagService tagService,
            FileStorageService fileStorageService
    ) {
        this.pizzaService = pizzaService;
        this.ingredientService = ingredientService;
        this.tagService = tagService;
        this.fileStorageService = fileStorageService;
    }

    /* =======================
       ZOZNAM PÍZZ
       ======================= */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("pizzas", pizzaService.findAll());
        return "admin/pizza/list";
    }

    /* =======================
       NOVÁ PIZZA – FORM
       ======================= */
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("pizza", new Pizza());
        model.addAttribute("isEdit", false);

        model.addAttribute("ingredients", ingredientService.getActiveIngredients());
        model.addAttribute("tags", tagService.findAll());

        return "admin/pizza/form";
    }


    /* =======================
       NOVÁ PIZZA – SAVE
       ======================= */
    @PostMapping("/new")
    public String create(
            @ModelAttribute Pizza pizza,
            @RequestParam(required = false) MultipartFile imageFile,
            @RequestParam(required = false) List<Long> ingredientIds,
            @RequestParam(required = false) List<Long> tagIds
    ) throws IOException {

        pizza.setActive(true);

        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = fileStorageService.storePizzaImage(imageFile);
            pizza.setImageUrl(imagePath);
        }

        if (ingredientIds != null) {
            ingredientIds.forEach(i -> pizza.getIngredients().add(ingredientService.getById(i)));
        }

        if (tagIds != null) {
            tagIds.forEach(t -> pizza.getTags().add(tagService.findById(t)));
        }

        pizzaService.save(pizza);
        return "redirect:/admin/pizza";
    }


    /* =======================
       EDIT PIZZY – FORM
       ======================= */
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Pizza pizza = pizzaService.getPizzaById(id);

        model.addAttribute("pizza", pizza);
        model.addAttribute("isEdit", true);

        model.addAttribute("ingredients", ingredientService.getActiveIngredients());
        model.addAttribute("tags", tagService.findAll());

        return "admin/pizza/form";
    }


    /* =======================
       EDIT PIZZY – SAVE
       ======================= */
    @PostMapping("/edit/{id}")
    public String update(
            @PathVariable Long id,
            @ModelAttribute Pizza form,
            @RequestParam(required = false) MultipartFile imageFile,
            @RequestParam(required = false) List<Long> ingredientIds,
            @RequestParam(required = false) List<Long> tagIds
    ) throws IOException {

        Pizza pizza = pizzaService.getPizzaById(id);

        pizza.setName(form.getName());
        pizza.setSlug(form.getSlug());
        pizza.setDescription(form.getDescription());

        // ⬇️ UPLOAD OBRÁZKA
        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = fileStorageService.storePizzaImage(imageFile);
            pizza.setImageUrl(imagePath);
        }

        // INGREDIENCIE
        pizza.getIngredients().clear();
        if (ingredientIds != null) {
            ingredientIds.forEach(i ->
                    pizza.getIngredients().add(ingredientService.getById(i))
            );
        }

        // TAGY
        pizza.getTags().clear();
        if (tagIds != null) {
            tagIds.forEach(t ->
                    pizza.getTags().add(tagService.findById(t))
            );
        }

        pizzaService.save(pizza);
        return "redirect:/admin/pizza";
    }


    /* =======================
       AKTIVÁCIA / DEAKTIVÁCIA
       ======================= */
    @PostMapping("/{id}/activate")
    public String activate(@PathVariable Long id) {
        Pizza pizza = pizzaService.getPizzaById(id);
        pizza.setActive(true);
        pizzaService.save(pizza);
        return "redirect:/admin/pizza";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id) {
        Pizza pizza = pizzaService.getPizzaById(id);
        pizza.setActive(false);
        pizzaService.save(pizza);
        return "redirect:/admin/pizza";
    }


}
