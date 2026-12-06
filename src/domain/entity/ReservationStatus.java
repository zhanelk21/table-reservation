package domain.entity;

/** Брондың күйі. */
public enum ReservationStatus {
    PENDING("Төлем күтілуде"),
    CONFIRMED("Расталды"),
    CANCELLED("Бас тартылды"),
    EXPIRED("Төлем уақыты өтті");

    private final String label;

    ReservationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
