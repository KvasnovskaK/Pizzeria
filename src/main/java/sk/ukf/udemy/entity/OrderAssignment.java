package sk.ukf.udemy.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_assignment")
public class OrderAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Objednávka, ku ktorej priradenie patrí
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * Používateľ (kuchár / kuriér)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Rola používateľa v čase priradenia
     */
    @Column(name = "role_at_time", nullable = false, length = 30)
    private String roleAtTime;

    /**
     * Čas priradenia – spravuje databáza
     */
    @Column(name = "assigned_at", updatable = false)
    private LocalDateTime assignedAt;

    public OrderAssignment() {}

    /* ===== GETTERY / SETTERY ===== */

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public User getUser() {
        return user;
    }

    /**
     * Kuchár alebo kuriér
     */
    public void setUser(User user) {
        this.user = user;
    }

    public String getRoleAtTime() {
        return roleAtTime;
    }

    /**
     * COOK / COURIER
     */
    public void setRoleAtTime(String roleAtTime) {
        this.roleAtTime = roleAtTime;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
}
