package domain.repository;

import java.util.List;
import java.util.Optional;
import domain.entity.User;

/** Пайдаланушыларды сақтау интерфейсі. Сервистер осыған тәуелді, нақты дерекқорға емес (DIP). */
public interface UserRepository {
    User add(User user);

    Optional<User> findById(int id);

    Optional<User> findByLogin(String login);

    List<User> findAll();
}
