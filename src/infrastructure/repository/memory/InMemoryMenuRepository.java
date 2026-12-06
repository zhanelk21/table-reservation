package infrastructure.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import domain.entity.MenuItem;
import domain.repository.MenuRepository;

public class InMemoryMenuRepository implements MenuRepository {
    private final Map<Integer, MenuItem> byId = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public synchronized MenuItem add(MenuItem item) {
        item.setId(nextId++);
        byId.put(item.getId(), item);
        return item;
    }

    @Override
    public synchronized Optional<MenuItem> findById(int id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public synchronized List<MenuItem> findAll() {
        return new ArrayList<>(byId.values());
    }

    @Override
    public synchronized void update(MenuItem item) {
        byId.put(item.getId(), item);
    }

    @Override
    public synchronized boolean delete(int id) {
        return byId.remove(id) != null;
    }
}
