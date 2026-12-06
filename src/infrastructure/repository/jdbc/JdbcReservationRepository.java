package infrastructure.repository.jdbc;

import infrastructure.datasource.Database;
import domain.exception.StorageException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import domain.entity.Customer;
import domain.entity.Payment;
import domain.entity.PaymentMethod;
import domain.entity.Reservation;
import domain.entity.ReservationStatus;
import domain.entity.Table;
import domain.repository.ReservationRepository;
import domain.repository.TableRepository;
import domain.repository.UserRepository;

/** Брондар және олардың төлемдері бойынша CRUD. Күй мен төлем бір транзакцияда жаңартылады. */
public class JdbcReservationRepository implements ReservationRepository {
    private static final String SELECT = "SELECT id, customer_id, table_id, start_time, guests, comment, status, "
            + "created_at FROM reservations";

    private final Database db;
    private final UserRepository users;
    private final TableRepository tables;

    public JdbcReservationRepository(Database db, UserRepository users, TableRepository tables) {
        this.db = db;
        this.users = users;
        this.tables = tables;
    }

    @Override
    public Reservation add(Reservation r) {
        String sql = "INSERT INTO reservations(customer_id, table_id, start_time, guests, comment, status, created_at) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setInt(1, r.getCustomer().getId());
            ps.setInt(2, r.getTable().getId());
            ps.setTimestamp(3, Timestamp.valueOf(r.getDetails().getStartTime()));
            ps.setInt(4, r.getDetails().getGuestsCount());
            ps.setString(5, r.getDetails().getComment());
            ps.setString(6, r.getStatus().name());
            ps.setTimestamp(7, Timestamp.valueOf(r.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    r.setId(keys.getInt(1));
                }
            }
            return r;
        } catch (SQLException e) {
            throw new StorageException("Бронь сақталмады: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Reservation> findById(int id) {
        List<Reservation> found = query(SELECT + " WHERE id = ?", ps -> ps.setInt(1, id));
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }

    @Override
    public List<Reservation> findAll() {
        return query(SELECT + " ORDER BY start_time, id", ps -> { });
    }

    @Override
    public List<Reservation> findByCustomer(int customerId) {
        return query(SELECT + " WHERE customer_id = ? ORDER BY start_time, id", ps -> ps.setInt(1, customerId));
    }

    @Override
    public List<Reservation> findByStatus(ReservationStatus status) {
        return query(SELECT + " WHERE status = ? ORDER BY id", ps -> ps.setString(1, status.name()));
    }

    @Override
    public void update(Reservation r) {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("UPDATE reservations SET status = ? WHERE id = ?")) {
                    ps.setString(1, r.getStatus().name());
                    ps.setInt(2, r.getId());
                    ps.executeUpdate();
                }
                Payment payment = r.getPayment();
                if (payment != null && payment.getId() == 0) {
                    insertPayment(c, r.getId(), payment);
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new StorageException("Бронь жаңартылмады: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM reservations WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0; // payments, orders ON DELETE CASCADE
        } catch (SQLException e) {
            throw new StorageException("Бронь жойылмады: " + e.getMessage(), e);
        }
    }

    private void insertPayment(Connection c, int reservationId, Payment payment) throws SQLException {
        String sql = "INSERT INTO payments(reservation_id, amount, method, account_masked, paid_at) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setInt(1, reservationId);
            ps.setBigDecimal(2, BigDecimal.valueOf(payment.getAmount()));
            ps.setString(3, payment.getMethod().name());
            ps.setString(4, payment.getMaskedAccount());
            ps.setTimestamp(5, Timestamp.valueOf(payment.getPaidAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    payment.setId(keys.getInt(1));
                }
            }
        }
    }

    private interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    private record Row(int id, int customerId, int tableId, Timestamp start, int guests, String comment,
                       String status, Timestamp createdAt) {
    }

    private List<Reservation> query(String sql, Binder binder) {
        List<Row> rows = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Row(rs.getInt("id"), rs.getInt("customer_id"), rs.getInt("table_id"),
                            rs.getTimestamp("start_time"), rs.getInt("guests"), rs.getString("comment"),
                            rs.getString("status"), rs.getTimestamp("created_at")));
                }
            }
            List<Reservation> result = new ArrayList<>();
            for (Row row : rows) {
                result.add(toReservation(c, row));
            }
            return result;
        } catch (SQLException e) {
            throw new StorageException("Брондар оқылмады: " + e.getMessage(), e);
        }
    }

    private Reservation toReservation(Connection c, Row row) throws SQLException {
        Customer customer = users.findById(row.customerId())
                .filter(u -> u instanceof Customer).map(u -> (Customer) u)
                .orElseThrow(() -> new StorageException("Бронь №" + row.id() + ": клиент табылмады."));
        Table table = tables.findById(row.tableId())
                .orElseThrow(() -> new StorageException("Бронь №" + row.id() + ": үстел табылмады."));
        Payment payment = null;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, amount, method, account_masked, paid_at FROM payments WHERE reservation_id = ?")) {
            ps.setInt(1, row.id());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    payment = Payment.restore(rs.getInt("id"), rs.getDouble("amount"),
                            PaymentMethod.valueOf(rs.getString("method")), rs.getString("account_masked"),
                            rs.getTimestamp("paid_at").toLocalDateTime());
                }
            }
        }
        return Reservation.restore(row.id(), customer, table, row.start().toLocalDateTime(), row.guests(),
                row.comment(), ReservationStatus.valueOf(row.status()), row.createdAt().toLocalDateTime(), payment);
    }
}
