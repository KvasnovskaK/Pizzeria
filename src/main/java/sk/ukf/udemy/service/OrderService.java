package sk.ukf.udemy.service;

import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.OrderItem;
import sk.ukf.udemy.entity.User;
import sk.ukf.udemy.model.Cart;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface OrderService {

    void createOrderFromCart(Cart cart, User user);

    Order createOrder(User user,
                      Set<OrderItem> items,
                      String deliveryAddress);

    void changeStatus(Order order, String newStatus);

    List<Order> findByUser(User user);

    Order findById(Long id);

    Order getOrderForDetail(Long id, User user);

    List<Order> searchOrders(
            Long userId,
            List<String> statuses,
            BigDecimal priceFrom,
            BigDecimal priceTo,
            LocalDate dateFrom,
            LocalDate dateTo
    );
    long countPendingOrders();

    long countReadyOrders();

}
