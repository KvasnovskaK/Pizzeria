package sk.ukf.udemy.model;

import sk.ukf.udemy.entity.Pizza;
import sk.ukf.udemy.entity.PizzaSize;

import java.math.BigDecimal;

public class CartItem {

    private Pizza pizza;
    private PizzaSize size;
    private int quantity;
    private BigDecimal unitPrice;

    public CartItem(Pizza pizza, PizzaSize size) {
        this.pizza = pizza;
        this.size = size;
        this.quantity = 1;
        this.unitPrice = size.getPrice(); // cena z DB
    }

    public BigDecimal getTotalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // getters / setters

    public PizzaSize getSize() {
        return size;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public Pizza getPizza() {
        return pizza;
    }

    public int getQuantity() {
        return quantity;
    }

    public void increment() {
        this.quantity++;
    }

    public void setQuantity(int quantity) {
        if (quantity < 1) {
            this.quantity = 1;
        } else {
            this.quantity = quantity;
        }
    }


}
