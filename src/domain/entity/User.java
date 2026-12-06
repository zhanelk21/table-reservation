package domain.entity;

import domain.util.PasswordHasher;

/**
 * Абстрактілі пайдаланушы класы (АБСТРАКЦИЯ).
 * Барлық өрістер private (ИНКАПСУЛЯЦИЯ), қолжетімділік getters/setters арқылы.
 * Customer және Admin осы класстан мұраланады (МҰРАГЕРЛІК).
 * Құпиясөз тек хэш түрінде сақталады.
 */
public abstract class User {
    private int id; // 0 = әлі дерекқорға сақталмаған
    private final String login;
    private String passwordHash;
    private String fullName;
    private String phone;

    /** Жаңа пайдаланушы: деректер тексеріледі, құпиясөз хэштеледі. */
    protected User(String login, String password, String fullName, String phone) {
        this(0, requireLogin(login), PasswordHasher.hash(requirePassword(password)),
                requireFullName(fullName), requirePhone(phone));
    }

    /** Дерекқордан қалпына келтіру (дайын хэшпен). */
    protected User(int id, String login, String passwordHash, String fullName, String phone) {
        this.id = id;
        this.login = login;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
    }

    /** Рөлдің атауы — әр туынды класс өзінше анықтайды (ПОЛИМОРФИЗМ). */
    public abstract String getRole();

    /** Дерекқорда сақталатын рөл коды. */
    public abstract String getRoleCode();

    public boolean checkPassword(String input) {
        return PasswordHasher.matches(input, passwordHash);
    }

    public int getId() {
        return id;
    }

    /** ID-ді дерекқор бір рет береді. */
    public void setId(int id) {
        if (this.id != 0 && this.id != id) {
            throw new IllegalStateException("ID бұрыннан берілген.");
        }
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public final void setFullName(String fullName) {
        this.fullName = requireFullName(fullName);
    }

    public String getPhone() {
        return phone;
    }

    public final void setPhone(String phone) {
        this.phone = requirePhone(phone);
    }

    public final void setPassword(String password) {
        this.passwordHash = PasswordHasher.hash(requirePassword(password));
    }

    private static String requireLogin(String login) {
        if (login == null || login.trim().length() < 3 || login.trim().contains(" ")) {
            throw new IllegalArgumentException("Логин кемінде 3 таңба болуы және бос орынсыз жазылуы тиіс.");
        }
        return login.trim().toLowerCase();
    }

    private static String requirePassword(String password) {
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Құпиясөз кемінде 4 таңба болуы тиіс.");
        }
        return password;
    }

    private static String requireFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Аты-жөні бос болмауы тиіс.");
        }
        return fullName.trim();
    }

    private static String requirePhone(String phone) {
        String digits = phone == null ? "" : phone.replaceAll("[\\s+\\-()]", "");
        if (!digits.matches("\\d{10,11}")) {
            throw new IllegalArgumentException("Телефон нөмірі 10-11 саннан тұруы тиіс.");
        }
        return digits;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (логин: %s, тел: %s)", getRole(), fullName, login, phone);
    }
}
