package infrastructure.repository;

import domain.repository.MenuRepository;
import domain.repository.OrderRepository;
import domain.repository.ReservationRepository;
import domain.repository.TableRepository;
import domain.repository.UserRepository;
import infrastructure.datasource.Database;
import infrastructure.repository.jdbc.JdbcMenuRepository;
import infrastructure.repository.jdbc.JdbcOrderRepository;
import infrastructure.repository.jdbc.JdbcReservationRepository;
import infrastructure.repository.jdbc.JdbcTableRepository;
import infrastructure.repository.jdbc.JdbcUserRepository;
import infrastructure.repository.memory.InMemoryMenuRepository;
import infrastructure.repository.memory.InMemoryOrderRepository;
import infrastructure.repository.memory.InMemoryReservationRepository;
import infrastructure.repository.memory.InMemoryTableRepository;
import infrastructure.repository.memory.InMemoryUserRepository;

/** Барлық репозиторийлерді бір жиынға біріктіреді: не PostgreSQL, не (қор жоқ болса) жедел жад. */
public record RepositorySet(UserRepository users, TableRepository tables, MenuRepository menu,
                            ReservationRepository reservations, OrderRepository orders) {

    public static RepositorySet jdbc(Database db) {
        UserRepository users = new JdbcUserRepository(db);
        TableRepository tables = new JdbcTableRepository(db);
        return new RepositorySet(users, tables, new JdbcMenuRepository(db),
                new JdbcReservationRepository(db, users, tables), new JdbcOrderRepository(db));
    }

    public static RepositorySet inMemory() {
        return new RepositorySet(new InMemoryUserRepository(), new InMemoryTableRepository(),
                new InMemoryMenuRepository(), new InMemoryReservationRepository(), new InMemoryOrderRepository());
    }
}
