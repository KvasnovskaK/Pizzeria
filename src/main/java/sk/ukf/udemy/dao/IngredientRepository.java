package sk.ukf.udemy.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.udemy.entity.Ingredient;

import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    List<Ingredient> findByActiveTrue();

    List<Ingredient> findByActiveFalse();
}
