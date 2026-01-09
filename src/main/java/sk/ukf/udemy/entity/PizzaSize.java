package sk.ukf.udemy.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "pizza_size")
public class PizzaSize {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pizza_id", nullable = false)
    private Pizza pizza;

    @Column(name = "size_name", nullable = false, length = 10)
    private String sizeName; // S, M, L

    @Column(name = "diameter_cm", nullable = false)
    private Integer diameterCm;

    @Column(name = "price", nullable = false, precision = 6, scale = 2)
    private BigDecimal price;

    public PizzaSize() {}

    /* ===== GETTERY / SETTERY ===== */

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pizza getPizza() {
        return pizza;
    }

    public void setPizza(Pizza pizza) {
        this.pizza = pizza;
    }

    public String getSizeName() {
        return sizeName;
    }

    public void setSizeName(String sizeName) {
        this.sizeName = sizeName;
    }

    public Integer getDiameterCm() {
        return diameterCm;
    }

    public void setDiameterCm(Integer diameterCm) {
        this.diameterCm = diameterCm;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
