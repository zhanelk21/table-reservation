package domain.exception;

/** Үстел таңдалған уақытта бос болмаған жағдайда лақтырылады. */
public class TableUnavailableException extends ReservationException {
    public TableUnavailableException(int tableNumber, String time) {
        super("Үстел №" + tableNumber + " " + time + " уақытында бос емес.");
    }
}
