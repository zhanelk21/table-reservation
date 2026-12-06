package domain.exception;

/** Деректер қорымен жұмыс кезіндегі техникалық қате (қосылу, SQL). Unchecked: бизнес-қате емес. */
public class StorageException extends RuntimeException {
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public StorageException(String message) {
        super(message);
    }
}
