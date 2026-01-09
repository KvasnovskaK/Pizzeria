package sk.ukf.udemy.service;

import sk.ukf.udemy.entity.Tag;

import java.util.List;

public interface TagService {

    Tag create(Tag tag);

    void delete(Long id);

    List<Tag> findAll();

    void toggleActive(Long id);

    Tag findById(Long id);

    void assignToPizzas(Long tagId, List<Long> pizzaIds);

}
