package sk.ukf.udemy.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.OrderAssignment;
import sk.ukf.udemy.entity.User;
import sk.ukf.udemy.dao.OrderAssignmentRepository;
import sk.ukf.udemy.dao.OrderRepository;
import sk.ukf.udemy.service.CookService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CookServiceImpl implements CookService {

    private final OrderRepository orderRepository;
    private final OrderAssignmentRepository orderAssignmentRepository;

    public CookServiceImpl(
            OrderRepository orderRepository,
            OrderAssignmentRepository orderAssignmentRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderAssignmentRepository = orderAssignmentRepository;
    }

    @Override
    public List<Order> getPendingOrders() {
        return orderRepository.findByStatus("pending");
    }

    @Override
    public List<Order> getMyPreparingOrders(User cook) {
        if (cook == null) {
            return List.of();
        }

        List<OrderAssignment> assignments =
                orderAssignmentRepository.findByUserId(cook.getId());

        if (assignments.isEmpty()) {
            return List.of();
        }

        List<Long> orderIds = assignments.stream()
                .map(a -> a.getOrder().getId())
                .toList();

        return orderRepository.findByIdIn(orderIds);
    }



    @Override
    public void takeOrder(Long orderId, User cook) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Objednávka neexistuje"));

        if (!order.getStatus().equals("pending")) {
            throw new RuntimeException("Objednávku nie je možné prevziať");
        }

        order.setStatus("preparing");
        orderRepository.save(order);

        OrderAssignment assignment = new OrderAssignment();
        assignment.setOrder(order);
        assignment.setUser(cook);
        assignment.setRoleAtTime("COOK");

        orderAssignmentRepository.save(assignment);

    }

    @Override
    @Transactional
    public void finishOrder(Long orderId, User cook) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Objednávka neexistuje"));

        // kontrola, že ju tento kuchár naozaj pripravuje
        OrderAssignment assignment = orderAssignmentRepository
                .findByOrderIdAndUserId(orderId, cook.getId())
                .orElseThrow(() -> new AccessDeniedException("Objednávka nepatrí tomuto kuchárovi"));

        if (!order.getStatus().equals("preparing")) {
            throw new IllegalStateException("Objednávka nie je v stave preparing");
        }

        order.setStatus("ready");
        orderRepository.save(order);
    }

}
