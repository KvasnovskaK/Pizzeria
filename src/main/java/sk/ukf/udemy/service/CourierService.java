package sk.ukf.udemy.service;

import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.User;

import java.util.List;

public interface CourierService {

    List<Order> getReadyOrders();

    List<Order> getMyDeliveringOrders(User courier);

    void takeOrder(Long orderId, User courier);

    void finishOrder(Long orderId, User courier);

    Order getOrderForCourierDetail(Long orderId, User courier);

}
