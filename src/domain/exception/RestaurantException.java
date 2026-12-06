package domain.exception;

/**
 * Жүйедегі барлық бизнес-қателердің негізгі (checked) класы.
 * Барлық нақты қателер осыдан мұраланады.
 */
public class RestaurantException extends Exception {
    public RestaurantException(String message) {
        super(message);
    }
}
