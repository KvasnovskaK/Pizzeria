package sk.ukf.udemy.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
        SELECT o FROM Order o
        LEFT JOIN FETCH o.items
        WHERE o.id = :id
    """)
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    List<Order> findByUser(User user);

    List<Order> findByStatus(String status);

    List<Order> findByIdIn(List<Long> ids);

    long countByStatus(String status);

    List<Order> findByUserOrderByCreatedAtDesc(User user);

    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("""
    SELECT o FROM Order o
    WHERE (:userId IS NULL OR o.user.id = :userId)
      AND (:statuses IS NULL OR o.status IN :statuses)
      AND (:priceFrom IS NULL OR o.totalPrice >= :priceFrom)
      AND (:priceTo IS NULL OR o.totalPrice <= :priceTo)
      AND (:dateFrom IS NULL OR o.createdAt >= :dateFrom)
      AND (:dateTo IS NULL OR o.createdAt <= :dateTo)
    ORDER BY o.createdAt DESC
""")
    Page<Order> searchOrders(
            Long userId,
            List<String> statuses,
            BigDecimal priceFrom,
            BigDecimal priceTo,
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            Pageable pageable
    );



}
