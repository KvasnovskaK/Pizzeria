package sk.ukf.udemy.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.udemy.entity.PizzaSize;

import java.util.List;
import java.util.Optional;

public interface PizzaSizeRepository extends JpaRepository<PizzaSize, Long> {
    List<PizzaSize> findByPizzaId(Long pizzaId);

    Optional<PizzaSize> findByPizzaIdAndSizeName(Long pizzaId, String sizeName);

}
