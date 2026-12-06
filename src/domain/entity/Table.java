package domain.entity;

/**
 * Абстрактілі үстел класы. Әр түрлі үстелдің депозит сомасы мен сипаттамасы әртүрлі,
 * сондықтан getDepositAmount() және getDescription() туынды кластарда қайта анықталады.
 */
public abstract class Table {
    private int id; // 0 = әлі дерекқорға сақталмаған
    private final int number;
    private final int capacity;
    private final TableType type;

    protected Table(int number, int capacity, TableType type) {
        if (number <= 0 || capacity <= 0) {
            throw new IllegalArgumentException("Үстел нөмірі мен сыйымдылығы оң сан болуы тиіс.");
        }
        this.number = number;
        this.capacity = capacity;
        this.type = type;
    }

    /** Брондау үшін алдын ала төленетін депозит (теңгемен). */
    public abstract double getDepositAmount();

    /** Үстел түрінің атауы. */
    public abstract String getTypeName();

    /** Үстелдің қосымша сипаттамасы. */
    public String getDescription() {
        return "";
    }

    /** Жеке бөлмесі бар ма (тек VIP үстелде true болуы мүмкін). */
    public boolean hasPrivateRoom() {
        return false;
    }

    public boolean canSeat(int guests) {
        return guests > 0 && guests <= capacity;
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

    public int getNumber() {
        return number;
    }

    public int getCapacity() {
        return capacity;
    }

    public TableType getType() {
        return type;
    }

    @Override
    public String toString() {
        String description = getDescription().isEmpty() ? "" : " — " + getDescription();
        return String.format("ID %d | Үстел №%d | %s | %d орын | депозит: %.0f тг%s",
                id, number, getTypeName(), capacity, getDepositAmount(), description);
    }
}
