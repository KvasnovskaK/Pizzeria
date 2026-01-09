package sk.ukf.udemy.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.udemy.entity.Pizza;

import java.util.List;
import java.util.Optional;

public interface PizzaRepository extends JpaRepository<Pizza, Long> {

    Optional<Pizza> findBySlug(String slug);

    List<Pizza> findByActiveTrue();

    Optional<Pizza> findByName(String name);

    List<Pizza> findByNameContainingIgnoreCase(String keyword);

    @Query("""
        SELECT DISTINCT p FROM Pizza p
        LEFT JOIN p.tags t
        LEFT JOIN p.ingredients i
        WHERE p.active = true
          AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:tagIds IS NULL OR t.id IN :tagIds)
          AND (:ingredientIds IS NULL OR i.id IN :ingredientIds)
    """)
    List<Pizza> searchPizzas(
            @Param("search") String search,
            @Param("tagIds") List<Long> tagIds,
            @Param("ingredientIds") List<Long> ingredientIds
    );
}
