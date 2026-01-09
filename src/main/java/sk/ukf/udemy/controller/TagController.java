package sk.ukf.udemy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.udemy.entity.Tag;
import sk.ukf.udemy.service.PizzaService;
import sk.ukf.udemy.service.TagService;

import java.util.List;

@Controller
@RequestMapping("/admin/tags")
public class TagController {

    @Autowired
    private TagService tagService;
    private PizzaService pizzaService;

    public TagController(TagService tagService, PizzaService pizzaService) {
        this.tagService = tagService;
        this.pizzaService = pizzaService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        return "tags/list";
    }

    @GetMapping("/new")
    public String newTag(Model model) {
        model.addAttribute("tag", new Tag());
        return "tags/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Tag tag) {
        tagService.create(tag);
        return "redirect:/admin/tags";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                            RedirectAttributes redirectAttributes) {

        try {
            tagService.delete(id);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Tag bol úspešne zmazaný."
            );
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/tags";
    }


    @PostMapping("/toggle/{id}")
    public String toggleActive(@PathVariable Long id) {
        tagService.toggleActive(id);
        return "redirect:/admin/tags";
    }

    @GetMapping("/assign/{id}")
    public String assignForm(@PathVariable Long id, Model model) {
        Tag tag = tagService.findById(id);
        model.addAttribute("tag", tag);
        model.addAttribute("pizzas", pizzaService.getActivePizzas());
        return "tags/assign";
    }

    @PostMapping("/assign/{id}")
    public String assignSubmit(
            @PathVariable Long id,
            @RequestParam(required = false) List<Long> pizzaIds
    ) {
        tagService.assignToPizzas(id, pizzaIds);
        return "redirect:/admin/tags";
    }






}
