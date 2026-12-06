package domain.entity;

/** Залдағы әдеттегі үстел. */
public class StandardTable extends Table {
    private static final double DEPOSIT = 2000;

    public StandardTable(int number, int capacity) {
        super(number, capacity, TableType.STANDARD);
    }

    @Override
    public double getDepositAmount() {
        return DEPOSIT;
    }

    @Override
    public String getTypeName() {
        return "Стандартты";
    }
}
