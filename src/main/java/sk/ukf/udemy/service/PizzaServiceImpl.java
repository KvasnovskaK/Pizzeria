package sk.ukf.udemy.service;

import org.springframework.stereotype.Service;
import sk.ukf.udemy.dao.PizzaSizeRepository;
import sk.ukf.udemy.entity.Pizza;
import sk.ukf.udemy.dao.PizzaRepository;
import sk.ukf.udemy.entity.PizzaSize;
import sk.ukf.udemy.service.PizzaService;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PizzaServiceImpl implements PizzaService {

    private final PizzaRepository pizzaRepository;
    private final PizzaSizeRepository pizzaSizeRepository;

    public PizzaServiceImpl(PizzaRepository pizzaRepository,
                            PizzaSizeRepository pizzaSizeRepository) {
        this.pizzaRepository = pizzaRepository;
        this.pizzaSizeRepository = pizzaSizeRepository;
    }

    @Override
    public List<Pizza> getActivePizzas() {
        return pizzaRepository.findByActiveTrue();
    }

    public Object findAll(){
        return pizzaRepository.findAll();
    }

    @Override
    public Pizza getPizzaBySlug(String slug) {
        return pizzaRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Pizza neexistuje"));
    }
    @Override
    public Pizza getPizzaById(Long id) {
        return pizzaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pizza not found"));
    }

    @Override
    public Pizza save(Pizza pizza) {

        // 1️⃣ automatické generovanie slug-u z názvu
        String baseSlug = generateSlug(pizza.getName());
        pizza.setSlug(generateUniqueSlug(baseSlug));

        // 2️⃣ uloženie pizze
        Pizza savedPizza = pizzaRepository.save(pizza);

        // 3️⃣ automatické vytvorenie veľkostí (S, M, L)
        if (pizzaSizeRepository.findByPizzaId(savedPizza.getId()).isEmpty()) {
            pizzaSizeRepository.saveAll(List.of(
                    createSize(savedPizza, "S", 24, 6.90),
                    createSize(savedPizza, "M", 32, 8.90),
                    createSize(savedPizza, "L", 40, 10.90)
            ));
        }

        return savedPizza;
    }

    private String generateSlug(String name) {
        return name
                .toLowerCase()
                .trim()
                .replaceAll("[áä]", "a")
                .replaceAll("č", "c")
                .replaceAll("ď", "d")
                .replaceAll("é", "e")
                .replaceAll("í", "i")
                .replaceAll("ľ|ĺ", "l")
                .replaceAll("ň", "n")
                .replaceAll("ó|ô", "o")
                .replaceAll("ŕ", "r")
                .replaceAll("š", "s")
                .replaceAll("ť", "t")
                .replaceAll("ú|ý", "u")
                .replaceAll("ž", "z")
                .replaceAll("[^a-z0-9 ]", "")
                .replaceAll("\\s+", "-");
    }

    private String generateUniqueSlug(String baseSlug) {
        String slug = baseSlug;
        int counter = 1;

        while (pizzaRepository.findBySlug(slug).isPresent()) {
            slug = baseSlug + "-" + counter++;
        }

        return slug;
    }




    private PizzaSize createSize(Pizza pizza, String name, int diameter, double price) {
        PizzaSize size = new PizzaSize();
        size.setPizza(pizza);
        size.setSizeName(name);
        size.setDiameterCm(diameter);
        size.setPrice(BigDecimal.valueOf(price));
        return size;
    }


    @Override
    public void delete(Long id) {
        pizzaRepository.deleteById(id);
    }

    public List<Pizza> search(String search, List<Long> tags, List<Long> ingredients) {
        return pizzaRepository.searchPizzas(
                (search == null || search.isBlank()) ? null : search,
                (tags == null || tags.isEmpty()) ? null : tags,
                (ingredients == null || ingredients.isEmpty()) ? null : ingredients
        );
    }

    public Pizza findByName(String name) {
        return pizzaRepository.findByName(name)
                .orElseThrow(() ->
                        new RuntimeException("Pizza s názvom '" + name + "' neexistuje"));
    }



}
