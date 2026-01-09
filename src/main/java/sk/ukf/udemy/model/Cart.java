package sk.ukf.udemy.model;

import sk.ukf.udemy.entity.Pizza;
import sk.ukf.udemy.entity.PizzaSize;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cart {

    private Map<String, CartItem> items = new LinkedHashMap<>();

    public void addPizza(Pizza pizza, PizzaSize size) {
        String key = pizza.getId() + "_" + size.getSizeName();

        CartItem item = items.get(key);

        if (item == null) {
            items.put(key, new CartItem(pizza, size)); // quantity = 1
        } else {
            item.increment();
        }
    }


    public BigDecimal getTotalPrice() {
        return items.values().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, CartItem> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void removePizza(String key) {
        items.remove(key);
    }
    public void clear() {
        items.clear();
    }

    public void updateQuantity(String key, int quantity) {
        CartItem item = items.get(key);
        if (item != null) {
            item.setQuantity(quantity);
        }
    }




}
