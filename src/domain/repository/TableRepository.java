package domain.repository;

import java.util.List;
import java.util.Optional;
import domain.entity.Table;

public interface TableRepository {
    Table add(Table table);

    Optional<Table> findById(int id);

    List<Table> findAll();
}
