package sk.ukf.udemy.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import sk.ukf.udemy.dao.OrderItemRepository;
import sk.ukf.udemy.entity.*;
import sk.ukf.udemy.dao.OrderRepository;
import sk.ukf.udemy.model.Cart;
import sk.ukf.udemy.model.CartItem;
import sk.ukf.udemy.service.OrderService;

import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;


import java.math.BigDecimal;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PizzaService pizzaService;
    private final PizzaSizeService pizzaSizeService;

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            PizzaService pizzaService,
                            PizzaSizeService pizzaSizeService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.pizzaService = pizzaService;
        this.pizzaSizeService = pizzaSizeService;
    }

    @Override
    public Order createOrder(User user,
                             Set<OrderItem> items,
                             String deliveryAddress) {

        Order order = new Order();
        order.setUser(user);
        order.setStatus("pending");
        order.setDeliveryAddress(deliveryAddress);
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            item.setOrder(order);
            total = total.add(
                    item.getUnitPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        order.setItems(items);
        order.setTotalPrice(total);

        return orderRepository.save(order);
    }

    @Override
    public void changeStatus(Order order, String newStatus) {
        order.setStatus(newStatus);
        orderRepository.save(order);
    }
    @Override
    public List<Order> findByUser(User user) {
        return orderRepository.findByUser(user);
    }

    @Override
    public Order findById(Long id) {
        return orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new RuntimeException("Objednávka neexistuje"));
    }

    public Order getOrderForDetail(Long id, User user) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Objednávka neexistuje"));

        boolean isEmployee = user.hasRole("COOK")
                || user.hasRole("COURIER")
                || user.hasRole("ADMIN");

        if (!isEmployee && !order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Nemáš prístup");
        }

        return order;
    }


    public long countPendingOrders() {
        return orderRepository.countByStatus("pending");
    }

    public long countReadyOrders() {
        return orderRepository.countByStatus("ready");
    }


    @Transactional
    public void createOrderFromCart(Cart cart, User user) {

        Order order = new Order();
        order.setUser(user);
        order.setStatus("pending");
        order.setCreatedAt(LocalDateTime.now());
        order.setDeliveryAddress(user.getAddress());

        Set<OrderItem> items = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems().values()) {

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setPizzaName(cartItem.getPizza().getName());
            item.setSizeName(cartItem.getSize().getSizeName());
            item.setUnitPrice(cartItem.getUnitPrice());
            item.setQuantity(cartItem.getQuantity());

            items.add(item);

            total = total.add(
                    cartItem.getUnitPrice()
                            .multiply(BigDecimal.valueOf(cartItem.getQuantity()))
            );
        }

        order.setItems(items);
        order.setTotalPrice(total);

        orderRepository.save(order); // ⬅️ uloží aj order_item
    }


    @Transactional
    public void updatePendingOrder(
            Long orderId,
            List<Long> itemIds,
            List<Integer> quantities,
            List<String> sizes
    ) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Objednávka neexistuje"));

        if (!order.getStatus().equals("pending")) {
            throw new IllegalStateException("Objednávku už nie je možné upravovať");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < itemIds.size(); i++) {

            OrderItem item = orderItemRepository.findById(itemIds.get(i))
                    .orElseThrow(() -> new RuntimeException("Položka neexistuje"));

            // 🔁 zmena veľkosti → zmena ceny
            if (!item.getSizeName().equals(sizes.get(i))) {

                Pizza pizza = pizzaService.findByName(item.getPizzaName());
                PizzaSize size = pizzaSizeService
                        .findByPizzaAndSize(pizza.getId(), sizes.get(i));

                item.setSizeName(size.getSizeName());
                item.setUnitPrice(size.getPrice());
            }

            item.setQuantity(quantities.get(i));

            BigDecimal itemTotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(itemTotal);
        }

        order.setTotalPrice(total);
        orderRepository.save(order);
    }

    @Override
    public List<Order> searchOrders(
            Long userId,
            List<String> statuses,
            BigDecimal priceFrom,
            BigDecimal priceTo,
            LocalDate dateFrom,
            LocalDate dateTo
    ) {
        return orderRepository.searchOrders(
                userId,
                (statuses == null || statuses.isEmpty()) ? null : statuses,
                priceFrom,
                priceTo,
                dateFrom != null ? dateFrom.atStartOfDay() : null,
                dateTo != null ? dateTo.atTime(23, 59, 59) : null,
                Pageable.unpaged()
        ).getContent();
    }




}
