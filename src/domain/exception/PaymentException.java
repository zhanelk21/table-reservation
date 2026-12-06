package domain.exception;

/** Төлем өңдеу кезіндегі қателер (қате карта нөмірі, қате сома және т.б.). */
public class PaymentException extends RestaurantException {
    public PaymentException(String message) {
        super(message);
    }
}
