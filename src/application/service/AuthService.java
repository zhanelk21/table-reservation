package application.service;

import domain.exception.AuthException;
import domain.entity.Customer;
import domain.entity.User;
import domain.repository.UserRepository;

/** Тіркеу және авторизация. Пайдаланушылар UserRepository арқылы сақталады (дерекқорда). */
public class AuthService {
    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    /** Жаңа клиентті тіркейді. */
    public synchronized Customer register(String login, String password, String fullName, String phone)
            throws AuthException {
        String key = normalize(login);
        if (users.findByLogin(key).isPresent()) {
            throw new AuthException("«" + key + "» логині бос емес.");
        }
        try {
            Customer customer = new Customer(login, password, fullName, phone);
            users.add(customer);
            return customer;
        } catch (IllegalArgumentException e) {
            throw new AuthException(e.getMessage());
        }
    }

    /** Дайын пайдаланушыны (мысалы, әкімшіні) жүйеге қосады. */
    public synchronized void addUser(User user) throws AuthException {
        if (users.findByLogin(user.getLogin()).isPresent()) {
            throw new AuthException("«" + user.getLogin() + "» логині бос емес.");
        }
        users.add(user);
    }

    /** Логин мен құпиясөзді тексереді. */
    public User login(String login, String password) throws AuthException {
        User user = users.findByLogin(normalize(login))
                .orElseThrow(() -> new AuthException("Мұндай пайдаланушы табылмады."));
        if (!user.checkPassword(password)) {
            throw new AuthException("Құпиясөз қате.");
        }
        return user;
    }

    /** Сессиядағы клиентті ID бойынша табады (controller интерфейстен тек ID алады). */
    public Customer findCustomerById(int id) throws AuthException {
        User user = users.findById(id).orElseThrow(() -> new AuthException("Пайдаланушы табылмады."));
        if (!(user instanceof Customer customer)) {
            throw new AuthException("Бұл әрекет тек клиентке арналған.");
        }
        return customer;
    }

    private static String normalize(String login) {
        return login == null ? "" : login.trim().toLowerCase();
    }
}
