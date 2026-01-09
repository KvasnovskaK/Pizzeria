package sk.ukf.udemy.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.udemy.entity.Tag;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    List<Tag> findAllByOrderByNameAsc();

    Optional<Tag> findBySlug(String slug);

    List<Tag> findAllByActiveTrue();

}
