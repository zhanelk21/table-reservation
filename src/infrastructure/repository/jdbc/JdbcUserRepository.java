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
import domain.entity.Admin;
import domain.entity.Customer;
import domain.entity.User;
import domain.repository.UserRepository;

public class JdbcUserRepository implements UserRepository {
    private static final String SELECT = "SELECT id, login, password_hash, full_name, phone, role FROM app_users";
    private final Database db;

    public JdbcUserRepository(Database db) {
        this.db = db;
    }

    @Override
    public User add(User user) {
        String sql = "INSERT INTO app_users(login, password_hash, full_name, phone, role) VALUES (?,?,?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setString(1, user.getLogin());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRoleCode());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new StorageException("Пайдаланушы сақталмады: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findById(int id) {
        return queryOne(SELECT + " WHERE id = ?", ps -> ps.setInt(1, id));
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return queryOne(SELECT + " WHERE login = ?", ps -> ps.setString(1, login));
    }

    @Override
    public List<User> findAll() {
        List<User> result = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new StorageException("Пайдаланушылар оқылмады: " + e.getMessage(), e);
        }
    }

    private interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    private Optional<User> queryOne(String sql, Binder binder) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new StorageException("Пайдаланушы оқылмады: " + e.getMessage(), e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String login = rs.getString("login");
        String hash = rs.getString("password_hash");
        String name = rs.getString("full_name");
        String phone = rs.getString("phone");
        return "ADMIN".equals(rs.getString("role"))
                ? new Admin(id, login, hash, name, phone)
                : new Customer(id, login, hash, name, phone);
    }
}
