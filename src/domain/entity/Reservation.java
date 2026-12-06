package domain.entity;

import domain.exception.ReservationException;
import java.time.LocalDateTime;

/**
 * Негізгі операция — үстел брондау.
 * АССОЦИАЦИЯ: Customer және Table-мен байланысты.
 * КОМПОЗИЦИЯ: ReservationDetails осы класс ішінде жасалады.
 */
public class Reservation {
    private int id; // 0 = әлі дерекқорға сақталмаған
    private final Customer customer;
    private final Table table;
    private final ReservationDetails details;
    private final LocalDateTime createdAt;
    private ReservationStatus status;
    private Payment payment;

    public Reservation(Customer customer, Table table, LocalDateTime start, int guests, String comment) {
        this(0, customer, table, new ReservationDetails(start, guests, comment), // композиция
                ReservationStatus.PENDING, LocalDateTime.now(), null);
    }

    private Reservation(int id, Customer customer, Table table, ReservationDetails details,
                        ReservationStatus status, LocalDateTime createdAt, Payment payment) {
        this.id = id;
        this.customer = customer;
        this.table = table;
        this.details = details;
        this.status = status;
        this.createdAt = createdAt;
        this.payment = payment;
    }

    /** Дерекқордан қалпына келтіру. */
    public static Reservation restore(int id, Customer customer, Table table, LocalDateTime start, int guests,
                                      String comment, ReservationStatus status, LocalDateTime createdAt,
                                      Payment payment) {
        return new Reservation(id, customer, table, new ReservationDetails(start, guests, comment),
                status, createdAt, payment);
    }

    public void confirm(Payment payment) throws ReservationException {
        if (status != ReservationStatus.PENDING) {
            throw new ReservationException("Бұл бронь растауға жатпайды (күйі: " + status.getLabel() + ").");
        }
        this.payment = payment;
        this.status = ReservationStatus.CONFIRMED;
    }

    public void cancel() throws ReservationException {
        if (!isActive()) {
            throw new ReservationException("Бронь бұрыннан бас тартылған немесе мерзімі өткен.");
        }
        this.status = ReservationStatus.CANCELLED;
    }

    /** Төлем уақыты өткендіктен брондау жойылады (фондық ағын шақырады). */
    public void expire() throws ReservationException {
        if (status != ReservationStatus.PENDING) {
            throw new ReservationException("Тек төлем күтіп тұрған бронь ғана мерзімі өте алады.");
        }
        this.status = ReservationStatus.EXPIRED;
    }

    /** Төлем күтіп тұрған бронь берілген минуттан артық күтті ме? */
    public boolean isHoldExpired(LocalDateTime now, int holdMinutes) {
        return status == ReservationStatus.PENDING && createdAt.plusMinutes(holdMinutes).isBefore(now);
    }

    public boolean isActive() {
        return status == ReservationStatus.PENDING || status == ReservationStatus.CONFIRMED;
    }

    /** Берілген үстел осы уақытта осы бронмен бос емес пе? */
    public boolean blocks(Table otherTable, LocalDateTime start) {
        return isActive() && table.getId() == otherTable.getId() && details.overlapsWith(start);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (this.id != 0 && this.id != id) {
            throw new IllegalStateException("ID бұрыннан берілген.");
        }
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Table getTable() {
        return table;
    }

    public ReservationDetails getDetails() {
        return details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Payment getPayment() {
        return payment;
    }

    @Override
    public String toString() {
        return String.format("Бронь №%d | Үстел №%d (%s) | %s | %d қонақ | %s | Депозит: %.0f тг",
                id, table.getNumber(), table.getTypeName(), details.formatStart(),
                details.getGuestsCount(), status.getLabel(), table.getDepositAmount());
    }
}
