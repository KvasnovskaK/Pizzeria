package sk.ukf.udemy.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.OrderAssignment;
import sk.ukf.udemy.entity.User;

import java.util.List;
import java.util.Optional;

public interface OrderAssignmentRepository
        extends JpaRepository<OrderAssignment, Long> {

    List<OrderAssignment> findByUser(User user);

    List<OrderAssignment> findByUserId(Long userId);

    Optional<OrderAssignment> findByOrderAndUser(Order order, User user);

    Optional<OrderAssignment> findByOrderIdAndUserId(Long orderId, Long userId);

    Optional<OrderAssignment> findByOrderId(Long orderId);

    List<OrderAssignment> findByUserIdAndRoleAtTime(Long userId, String roleAtTime);

}