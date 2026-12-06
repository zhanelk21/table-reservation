package domain.entity;

/** VIP үстел — жеке бөлмеде, депозиті жоғары. */
public class VipTable extends Table {
    private static final double DEPOSIT = 5000;
    private final boolean privateRoom;

    public VipTable(int number, int capacity, boolean privateRoom) {
        super(number, capacity, TableType.VIP);
        this.privateRoom = privateRoom;
    }

    @Override
    public boolean hasPrivateRoom() {
        return privateRoom;
    }

    @Override
    public double getDepositAmount() {
        return DEPOSIT;
    }

    @Override
    public String getTypeName() {
        return "VIP";
    }

    @Override
    public String getDescription() {
        return privateRoom ? "жеке бөлме" : "ашық VIP аймақ";
    }
}
