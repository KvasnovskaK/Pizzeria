package sk.ukf.udemy.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.udemy.entity.OrderItem;

import java.math.BigDecimal;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
    SELECT COALESCE(SUM(i.unitPrice * i.quantity), 0)
    FROM OrderItem i
    WHERE i.order.id = :orderId
""")
    BigDecimal calculateTotalForOrder(@Param("orderId") Long orderId);


}
