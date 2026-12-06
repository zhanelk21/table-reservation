package infrastructure.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import domain.entity.User;
import domain.repository.UserRepository;

/** Жедел жадтағы сақтау (дерекқор қолжетімсіз болғанда ғана; қайта қосқанда деректер жоғалады). */
public class InMemoryUserRepository implements UserRepository {
    private final Map<Integer, User> byId = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public synchronized User add(User user) {
        user.setId(nextId++);
        byId.put(user.getId(), user);
        return user;
    }

    @Override
    public synchronized Optional<User> findById(int id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public synchronized Optional<User> findByLogin(String login) {
        for (User user : byId.values()) {
            if (user.getLogin().equals(login)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized List<User> findAll() {
        return new ArrayList<>(byId.values());
    }
}
