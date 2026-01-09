package sk.ukf.udemy.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import sk.ukf.udemy.dao.TagRepository;
import sk.ukf.udemy.service.IngredientService;
import sk.ukf.udemy.service.PizzaService;
import sk.ukf.udemy.service.TagService;

import java.util.List;

@Controller
@RequestMapping("/pizza")
public class PizzaController {

    private final PizzaService pizzaService;
    private final TagService tagService;
    private final IngredientService ingredientService;
    private final TagRepository tagRepository;

    public PizzaController(
            PizzaService pizzaService,
            TagService tagService,
            IngredientService ingredientService,
            TagRepository tagRepository) {
        this.pizzaService = pizzaService;
        this.tagService = tagService;
        this.ingredientService = ingredientService;
        this.tagRepository = tagRepository;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Long> tags,
            @RequestParam(required = false) List<Long> ingredients,
            Model model) {

        model.addAttribute("pizzas", pizzaService.search(search, tags, ingredients));
        model.addAttribute("tags", tagRepository.findAllByActiveTrue());

        model.addAttribute("allIngredients", ingredientService.getActiveIngredients());

        model.addAttribute("search", search);
        model.addAttribute("selectedTags", tags);
        model.addAttribute("selectedIngredients", ingredients);

        return "pizza/list";
    }


    @GetMapping("/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        model.addAttribute("pizza", pizzaService.getPizzaBySlug(slug));
        return "pizza/detail";
    }
}
