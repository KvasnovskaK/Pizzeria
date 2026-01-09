package sk.ukf.udemy.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.udemy.dao.OrderAssignmentRepository;
import sk.ukf.udemy.dao.OrderRepository;
import sk.ukf.udemy.entity.Order;
import sk.ukf.udemy.entity.OrderAssignment;
import sk.ukf.udemy.entity.User;

@Service
@Transactional
public class CourierServiceImpl implements CourierService {

    private final OrderRepository orderRepository;
    private final OrderAssignmentRepository assignmentRepository;

    public CourierServiceImpl(OrderRepository orderRepository,
                              OrderAssignmentRepository assignmentRepository) {
        this.orderRepository = orderRepository;
        this.assignmentRepository = assignmentRepository;
    }

    // všetky READY objednávky
    @Override
    public List<Order> getReadyOrders() {
        return orderRepository.findByStatus("ready");
    }

    // objednávky, ktoré tento kuriér doručuje
    @Override
    public List<Order> getMyDeliveringOrders(User courier) {

        return assignmentRepository
                .findByUserIdAndRoleAtTime(courier.getId(), "COURIER")
                .stream()
                .map(OrderAssignment::getOrder)
                .filter(o -> o.getStatus().equals("delivering"))
                .toList();
    }

    // prevzatie objednávky
    @Override
    public void takeOrder(Long orderId, User courier) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Objednávka neexistuje"));

        if (!order.getStatus().equals("ready")) {
            throw new IllegalStateException("Objednávka nie je pripravená");
        }

        // nájdeme existujúce priradenie (COOK)
        OrderAssignment assignment = assignmentRepository
                .findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Chýba priradenie"));

        // PREPÍŠEME ho
        assignment.setUser(courier);
        assignment.setRoleAtTime("COURIER");
        assignment.setAssignedAt(LocalDateTime.now());

        order.setStatus("delivering");

        assignmentRepository.save(assignment);
        orderRepository.save(order);
    }

    @Override
    public void finishOrder(Long orderId, User courier) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Objednávka neexistuje"));

        if (!order.getStatus().equals("delivering")) {
            throw new IllegalStateException("Objednávka sa nedoručuje");
        }

        // kontrola, že objednávku má priradenú tento kuriér
        OrderAssignment assignment = assignmentRepository
                .findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Chýba priradenie"));

        if (!assignment.getUser().getId().equals(courier.getId())) {
            throw new SecurityException("Nie ste priradený k tejto objednávke");
        }

        order.setStatus("delivered");

        orderRepository.save(order);
    }

    @Override
    public Order getOrderForCourierDetail(Long orderId, User courier) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Objednávka neexistuje"));

        // READY – môže si pozrieť každý kuriér
        if (order.getStatus().equals("ready")) {
            return order;
        }

        // DELIVERING – len ak je priradená tomuto kuriérovi
        if (order.getStatus().equals("delivering")) {

            OrderAssignment assignment = assignmentRepository
                    .findByOrderId(orderId)
                    .orElseThrow(() -> new RuntimeException("Chýba priradenie"));

            if (!assignment.getUser().getId().equals(courier.getId())) {
                throw new AccessDeniedException("Nie ste priradený k tejto objednávke");
            }

            return order;
        }

        throw new AccessDeniedException("Nemáte prístup k tejto objednávke");
    }


}
