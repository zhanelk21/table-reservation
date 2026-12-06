package infrastructure.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import domain.entity.Table;
import domain.repository.TableRepository;

public class InMemoryTableRepository implements TableRepository {
    private final Map<Integer, Table> byId = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public synchronized Table add(Table table) {
        table.setId(nextId++);
        byId.put(table.getId(), table);
        return table;
    }

    @Override
    public synchronized Optional<Table> findById(int id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public synchronized List<Table> findAll() {
        return new ArrayList<>(byId.values());
    }
}
