package domain.entity;

/**
 * Клиент — үстел броньдайтын пайдаланушы.
 * АССОЦИАЦИЯ: Reservation клиентке сілтейді (клиенттің брондары дерекқордан сұралады).
 */
public class Customer extends User {

    public Customer(String login, String password, String fullName, String phone) {
        super(login, password, fullName, phone);
    }

    public Customer(int id, String login, String passwordHash, String fullName, String phone) {
        super(id, login, passwordHash, fullName, phone);
    }

    @Override
    public String getRole() {
        return "Клиент";
    }

    @Override
    public String getRoleCode() {
        return "CUSTOMER";
    }
}
