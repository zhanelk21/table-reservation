package domain.entity;

/** Террасадағы үстел — ашық ауада. */
public class TerraceTable extends Table {
    private static final double DEPOSIT = 3000;

    public TerraceTable(int number, int capacity) {
        super(number, capacity, TableType.TERRACE);
    }

    @Override
    public double getDepositAmount() {
        return DEPOSIT;
    }

    @Override
    public String getTypeName() {
        return "Терраса";
    }

    @Override
    public String getDescription() {
        return "ашық ауада, ауа райына тәуелді";
    }
}
