package domain.entity;

import domain.exception.PaymentException;
import java.time.LocalDateTime;

/**
 * Депозит төлемі. ReservationService осы класты пайдаланады (ТӘУЕЛДІЛІК).
 * Толық карта нөмірі сақталмайды: төлем өңделгеннен кейін тек соңғы 4 таңба қалады.
 */
public class Payment {
    private int id; // 0 = әлі дерекқорға сақталмаған
    private final double amount;
    private final PaymentMethod method;
    private String account;       // тек process() кезінде қажет, содан кейін өшіріледі
    private String maskedAccount;
    private boolean paid;
    private LocalDateTime paidAt;

    public Payment(double amount, PaymentMethod method, String account) {
        this.amount = amount;
        this.method = method;
        this.account = account;
    }

    private Payment(int id, double amount, PaymentMethod method, String maskedAccount, LocalDateTime paidAt) {
        this.id = id;
        this.amount = amount;
        this.method = method;
        this.maskedAccount = maskedAccount;
        this.paid = true;
        this.paidAt = paidAt;
    }

    /** Дерекқордағы төленген төлемді қалпына келтіру. */
    public static Payment restore(int id, double amount, PaymentMethod method, String maskedAccount,
                                  LocalDateTime paidAt) {
        return new Payment(id, amount, method, maskedAccount, paidAt);
    }

    /** Төлемді өңдейді. Деректер дұрыс болмаса PaymentException лақтырады. */
    public void process() throws PaymentException {
        if (amount <= 0) {
            throw new PaymentException("Төлем сомасы оң болуы тиіс.");
        }
        String digits = account == null ? "" : account.replaceAll("\\s", "");
        if (!digits.matches(method.getPattern())) {
            throw new PaymentException(method.getLabel() + " үшін " + method.getHint() + " енгізіңіз.");
        }
        maskedAccount = "****" + digits.substring(digits.length() - 4);
        account = null; // толық нөмір жадта да қалмайды
        paid = true;
        paidAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public String getMaskedAccount() {
        return maskedAccount;
    }

    public boolean isPaid() {
        return paid;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    @Override
    public String toString() {
        return String.format("Төлем: %.0f тг, %s %s, %s", amount, method.getLabel(),
                maskedAccount == null ? "" : maskedAccount, paid ? "төленді" : "төленбеді");
    }
}
