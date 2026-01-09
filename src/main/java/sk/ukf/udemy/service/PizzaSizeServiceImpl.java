package sk.ukf.udemy.service;

import org.springframework.stereotype.Service;
import sk.ukf.udemy.dao.PizzaSizeRepository;
import sk.ukf.udemy.entity.PizzaSize;

import java.util.List;

@Service
public class PizzaSizeServiceImpl implements PizzaSizeService {

    private final PizzaSizeRepository pizzaSizeRepository;

    public PizzaSizeServiceImpl(PizzaSizeRepository pizzaSizeRepository) {
        this.pizzaSizeRepository = pizzaSizeRepository;
    }

    @Override
    public PizzaSize findById(Long id) {
        return pizzaSizeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Veľkosť pizze neexistuje"));
    }

    @Override
    public List<PizzaSize> findByPizzaId(Long pizzaId) {
        return pizzaSizeRepository.findByPizzaId(pizzaId);
    }

    @Override
    public PizzaSize findByPizzaAndSize(Long pizzaId, String sizeName) {
        return pizzaSizeRepository
                .findByPizzaIdAndSizeName(pizzaId, sizeName)
                .orElseThrow(() ->
                        new RuntimeException("Veľkosť pizze neexistuje"));
    }
}
