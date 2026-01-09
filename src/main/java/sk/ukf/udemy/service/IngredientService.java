package sk.ukf.udemy.service;

import sk.ukf.udemy.entity.Ingredient;

import java.util.List;

public interface IngredientService {

    List<Ingredient> getActiveIngredients();

    List<Ingredient> getInactiveIngredients();

    Ingredient save(Ingredient ingredient);

    void delete(Long id);

    Ingredient getById(Long id);

    void activate(Long id);


}
