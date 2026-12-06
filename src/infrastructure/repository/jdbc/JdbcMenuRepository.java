package infrastructure.repository.jdbc;

import infrastructure.datasource.Database;
import domain.exception.StorageException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import domain.entity.MenuItem;
import domain.repository.MenuRepository;

/** Мәзір кестесі бойынша Create / Read / Update / Delete. */
public class JdbcMenuRepository implements MenuRepository {
    private static final String SELECT = "SELECT id, name, category, price FROM menu_items";
    private final Database db;

    public JdbcMenuRepository(Database db) {
        this.db = db;
    }

    @Override
    public MenuItem add(MenuItem item) {
        String sql = "INSERT INTO menu_items(name, category, price) VALUES (?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(item.getPrice()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getInt(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new StorageException("Тағам сақталмады: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<MenuItem> findById(int id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new StorageException("Тағам оқылмады: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MenuItem> findAll() {
        List<MenuItem> result = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new StorageException("Мәзір оқылмады: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(MenuItem item) {
        String sql = "UPDATE menu_items SET name = ?, category = ?, price = ? WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(item.getPrice()));
            ps.setInt(4, item.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Тағам жаңартылмады: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM menu_items WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new StorageException("Тағам жойылмады: " + e.getMessage(), e);
        }
    }

    private MenuItem map(ResultSet rs) throws SQLException {
        return MenuItem.restore(rs.getInt("id"), rs.getString("name"), rs.getString("category"), rs.getDouble("price"));
    }
}
