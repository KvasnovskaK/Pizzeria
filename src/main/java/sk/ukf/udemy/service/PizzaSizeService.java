package sk.ukf.udemy.service;

import sk.ukf.udemy.entity.PizzaSize;

import java.util.List;

public interface PizzaSizeService {
    PizzaSize findById(Long id);
    List<PizzaSize> findByPizzaId(Long pizzaId);
    PizzaSize findByPizzaAndSize(Long pizzaId, String sizeName);
}
