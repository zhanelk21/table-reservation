package domain.entity;

import domain.exception.ReservationException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Расталған брондағы тағамға тапсырыс. */
public class Order {
    private int id; // 0 = әлі дерекқорға сақталмаған
    private final Reservation reservation;
    private final LocalDateTime createdAt;
    private final List<OrderItem> items = new ArrayList<>();

    public Order(Reservation reservation) {
        this(0, reservation, LocalDateTime.now());
    }

    private Order(int id, Reservation reservation, LocalDateTime createdAt) {
        this.id = id;
        this.reservation = reservation;
        this.createdAt = createdAt;
    }

    /** Дерекқордан қалпына келтіру (тағамдар кейін addItem арқылы қосылады). */
    public static Order restore(int id, Reservation reservation, LocalDateTime createdAt) {
        return new Order(id, reservation, createdAt);
    }

    public void addItem(MenuItem menuItem, int quantity) throws ReservationException {
        if (quantity <= 0) {
            throw new ReservationException("Тағам саны 0-ден көп болуы тиіс.");
        }
        items.add(new OrderItem(menuItem, quantity)); // композиция
    }

    public double getTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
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

    public Reservation getReservation() {
        return reservation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Тапсырыс №%d (Бронь №%d, үстел №%d)%n",
                id, reservation.getId(), reservation.getTable().getNumber()));
        for (OrderItem item : items) {
            sb.append(item).append(System.lineSeparator());
        }
        sb.append(String.format("   Барлығы: %.0f тг", getTotal()));
        return sb.toString();
    }
}
