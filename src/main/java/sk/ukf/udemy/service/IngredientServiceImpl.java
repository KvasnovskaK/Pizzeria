package sk.ukf.udemy.service;

import org.springframework.stereotype.Service;
import sk.ukf.udemy.entity.Ingredient;
import sk.ukf.udemy.dao.IngredientRepository;
import sk.ukf.udemy.service.IngredientService;

import java.util.List;

@Service
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository ingredientRepository;

    public IngredientServiceImpl(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Override
    public List<Ingredient> getActiveIngredients() {
        return ingredientRepository.findByActiveTrue();
    }

    @Override
    public List<Ingredient> getInactiveIngredients() {
        return ingredientRepository.findByActiveFalse();
    }

    @Override
    public Ingredient save(Ingredient ingredient) {
        return ingredientRepository.save(ingredient);
    }

    @Override
    public void delete(Long id) {
        Ingredient ingredient = getById(id);
        ingredient.setActive(false);
        ingredientRepository.save(ingredient);
    }

    public void activate(Long id) {
        Ingredient ingredient = getById(id);
        ingredient.setActive(true);
        ingredientRepository.save(ingredient);
    }


    public Ingredient getById(Long id) {
        return ingredientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ingrediencia neexistuje"));
    }

}
