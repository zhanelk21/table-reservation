package domain.factory;

import domain.entity.StandardTable;
import domain.entity.Table;
import domain.entity.TableType;
import domain.entity.TerraceTable;
import domain.entity.VipTable;

/**
 * ПАТТЕРН: Factory.
 * Мәселе: дерекқор жолынан (table_type = 'VIP') қай класстың объектісін жасау керегін
 * репозиторийлер мен DataSeeder ішінде if/switch арқылы қайталамау.
 * Жаңа үстел түрі қосылса, тек осы класс өзгереді (Open/Closed).
 */
public final class TableFactory {
    private TableFactory() {
    }

    public static Table create(TableType type, int number, int capacity, boolean privateRoom) {
        return switch (type) {
            case STANDARD -> new StandardTable(number, capacity);
            case VIP -> new VipTable(number, capacity, privateRoom);
            case TERRACE -> new TerraceTable(number, capacity);
        };
    }

    /** Дерекқордан оқылған үстел: ID беріледі. */
    public static Table restore(int id, TableType type, int number, int capacity, boolean privateRoom) {
        Table table = create(type, number, capacity, privateRoom);
        table.setId(id);
        return table;
    }
}
