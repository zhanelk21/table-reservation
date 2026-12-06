package infrastructure.repository.jdbc;

import infrastructure.datasource.Database;
import domain.exception.ReservationException;
import domain.exception.StorageException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import domain.entity.MenuItem;
import domain.entity.Order;
import domain.entity.OrderItem;
import domain.entity.Reservation;
import domain.repository.OrderRepository;

/** Тапсырыс және оның жолдары (баға мен атау тапсырыс сәтінде көшірме ретінде сақталады). */
public class JdbcOrderRepository implements OrderRepository {
    private final Database db;

    public JdbcOrderRepository(Database db) {
        this.db = db;
    }

    @Override
    public Order add(Order order) {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO orders(reservation_id, created_at) VALUES (?,?)", new String[]{"id"})) {
                    ps.setInt(1, order.getReservation().getId());
                    ps.setTimestamp(2, Timestamp.valueOf(order.getCreatedAt()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            order.setId(keys.getInt(1));
                        }
                    }
                }
                String itemSql = "INSERT INTO order_items(order_id, menu_item_id, item_name, category, unit_price, "
                        + "quantity) VALUES (?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(itemSql)) {
                    for (OrderItem item : order.getItems()) {
                        MenuItem menuItem = item.getMenuItem();
                        ps.setInt(1, order.getId());
                        ps.setInt(2, menuItem.getId());
                        ps.setString(3, menuItem.getName());
                        ps.setString(4, menuItem.getCategory());
                        ps.setBigDecimal(5, BigDecimal.valueOf(menuItem.getPrice()));
                        ps.setInt(6, item.getQuantity());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
                return order;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new StorageException("Тапсырыс сақталмады: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Order> findByReservation(Reservation reservation) {
        List<Order> result = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id, created_at FROM orders WHERE reservation_id = ? ORDER BY id")) {
            ps.setInt(1, reservation.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(Order.restore(rs.getInt("id"), reservation, rs.getTimestamp("created_at").toLocalDateTime()));
                }
            }
            for (Order order : result) {
                loadItems(c, order);
            }
            return result;
        } catch (SQLException | ReservationException e) {
            throw new StorageException("Тапсырыстар оқылмады: " + e.getMessage(), e);
        }
    }

    private void loadItems(Connection c, Order order) throws SQLException, ReservationException {
        String sql = "SELECT menu_item_id, item_name, category, unit_price, quantity FROM order_items "
                + "WHERE order_id = ? ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, order.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MenuItem item = MenuItem.restore(rs.getInt("menu_item_id"), rs.getString("item_name"),
                            rs.getString("category"), rs.getDouble("unit_price"));
                    order.addItem(item, rs.getInt("quantity"));
                }
            }
        }
    }
}
