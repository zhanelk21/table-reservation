package domain.observer;

import domain.entity.Reservation;

/** Брондағы өзгеріс туралы оқиға. */
public class ReservationEvent {
    public enum Type {
        CREATED("жасалды"), CONFIRMED("расталды"), CANCELLED("бас тартылды"),
        EXPIRED("төлем уақыты өтіп, автоматты түрде жойылды"), DELETED("жойылды");

        private final String text;

        Type(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }

    private final Type type;
    private final Reservation reservation;

    public ReservationEvent(Type type, Reservation reservation) {
        this.type = type;
        this.reservation = reservation;
    }

    public Type getType() {
        return type;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public String getMessage() {
        return String.format("Бронь №%d (үстел №%d, %s) %s", reservation.getId(),
                reservation.getTable().getNumber(), reservation.getDetails().formatStart(), type.getText());
    }
}
