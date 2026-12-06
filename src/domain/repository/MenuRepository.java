package domain.repository;

import java.util.List;
import java.util.Optional;
import domain.entity.MenuItem;

/** Мәзір бойынша толық CRUD. */
public interface MenuRepository {
    MenuItem add(MenuItem item);

    Optional<MenuItem> findById(int id);

    List<MenuItem> findAll();

    void update(MenuItem item);

    boolean delete(int id);
}
