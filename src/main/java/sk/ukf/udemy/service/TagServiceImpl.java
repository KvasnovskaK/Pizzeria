package sk.ukf.udemy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.udemy.dao.PizzaRepository;
import sk.ukf.udemy.entity.Pizza;
import sk.ukf.udemy.entity.Tag;
import sk.ukf.udemy.dao.TagRepository;
import sk.ukf.udemy.service.TagService;

import java.util.List;

@Service
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private PizzaRepository pizzaRepository;

    public TagServiceImpl(TagRepository tagRepository,  PizzaRepository pizzaRepository) {
        this.tagRepository = tagRepository;
        this.pizzaRepository = pizzaRepository;
    }

    @Override
    public List<Tag> findAll() {
        return tagRepository.findAll();
    }


    @Override
    public Tag create(Tag tag) {

        String baseSlug = generateSlug(tag.getName());
        tag.setSlug(generateUniqueSlug(baseSlug));

        return tagRepository.save(tag);
    }

    @Override
    public void delete(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag neexistuje"));

        if (!tag.getPizzas().isEmpty()) {
            throw new IllegalStateException(
                    "Tag je priradený k pizzám. Najprv zrušte jeho priradenia."
            );
        }

        tagRepository.delete(tag);
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found"));

        tag.setActive(!tag.isActive());
        tagRepository.save(tag);
    }

    @Override
    public Tag findById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found"));
    }

    @Override
    @Transactional
    public void assignToPizzas(Long tagId, List<Long> pizzaIds) {
        Tag tag = findById(tagId);

        // odstránime tag zo všetkých pizze
        for (Pizza pizza : tag.getPizzas()) {
            pizza.getTags().remove(tag);
        }
        tag.getPizzas().clear();

        if (pizzaIds != null) {
            List<Pizza> pizzas = pizzaRepository.findAllById(pizzaIds);
            for (Pizza pizza : pizzas) {
                pizza.getTags().add(tag);
            }
            tag.getPizzas().addAll(pizzas);
        }
    }

    private String generateSlug(String name) {
        return name
                .toLowerCase()
                .trim()
                .replaceAll("[áä]", "a")
                .replaceAll("č", "c")
                .replaceAll("ď", "d")
                .replaceAll("é", "e")
                .replaceAll("í", "i")
                .replaceAll("ľ|ĺ", "l")
                .replaceAll("ň", "n")
                .replaceAll("ó|ô", "o")
                .replaceAll("ŕ", "r")
                .replaceAll("š", "s")
                .replaceAll("ť", "t")
                .replaceAll("ú|ý", "u")
                .replaceAll("ž", "z")
                .replaceAll("[^a-z0-9 ]", "")
                .replaceAll("\\s+", "-");
    }

    private String generateUniqueSlug(String baseSlug) {
        String slug = baseSlug;
        int counter = 1;

        while (tagRepository.findBySlug(slug).isPresent()) {
            slug = baseSlug + "-" + counter++;
        }

        return slug;
    }




}
