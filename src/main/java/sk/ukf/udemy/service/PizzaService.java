package sk.ukf.udemy.service;

import sk.ukf.udemy.entity.Pizza;

import java.util.List;

public interface PizzaService {

    List<Pizza> getActivePizzas();

    Pizza getPizzaBySlug(String slug);

    Pizza getPizzaById(Long id);

    Pizza save(Pizza pizza);

    void delete(Long id);

    Object findAll();

    List<Pizza> search(String search, List<Long> tags, List<Long> ingredients);

     Pizza findByName(String name);


}
