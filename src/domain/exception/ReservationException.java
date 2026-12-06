package domain.exception;

/** Брондау, растау, бас тарту және тапсырыс беру кезіндегі бизнес-логика қателері. */
public class ReservationException extends RestaurantException {
    public ReservationException(String message) {
        super(message);
    }
}
