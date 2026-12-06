package domain.exception;

/** Тіркеу және авторизация кезіндегі қателер (қате логин, құпиясөз, бос өріс және т.б.). */
public class AuthException extends RestaurantException {
    public AuthException(String message) {
        super(message);
    }
}
