package sk.ukf.udemy.service;

import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.User;

import java.util.List;

public interface CookService {

    List<Order> getPendingOrders();

    List<Order> getMyPreparingOrders(User cook);

    void takeOrder(Long orderId, User cook);

    void finishOrder(Long orderId, User cook);
}

