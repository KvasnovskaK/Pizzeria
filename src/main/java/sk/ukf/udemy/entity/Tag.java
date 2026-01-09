package sk.ukf.udemy.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tag")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 60)
    private String slug;

    @Column(name = "active", nullable = false)
    private boolean active;

    @ManyToMany(mappedBy = "tags", fetch = FetchType.LAZY)
    private Set<Pizza> pizzas = new HashSet<>();

    public Tag() {}

    /* ===== GETTERY / SETTERY ===== */

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Zobrazovaný názov (napr. Pikantná)
     */
    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    /**
     * URL-safe identifikátor (napr. pikantna)
     */
    public void setSlug(String slug) {
        this.slug = slug;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }


    public Set<Pizza> getPizzas() {
        return pizzas;
    }

    public void setPizzas(Set<Pizza> pizzas) {
        this.pizzas = pizzas;
    }

    public boolean getActive() {
        return active;
    }
}
