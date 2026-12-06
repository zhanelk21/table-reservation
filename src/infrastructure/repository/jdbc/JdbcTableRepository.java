package infrastructure.repository.jdbc;

import infrastructure.datasource.Database;
import domain.exception.StorageException;
import domain.factory.TableFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import domain.entity.Table;
import domain.entity.TableType;
import domain.repository.TableRepository;

public class JdbcTableRepository implements TableRepository {
    private static final String SELECT = "SELECT id, table_number, capacity, table_type, private_room FROM restaurant_tables";
    private final Database db;

    public JdbcTableRepository(Database db) {
        this.db = db;
    }

    @Override
    public Table add(Table table) {
        String sql = "INSERT INTO restaurant_tables(table_number, capacity, table_type, private_room) VALUES (?,?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setInt(1, table.getNumber());
            ps.setInt(2, table.getCapacity());
            ps.setString(3, table.getType().name());
            ps.setBoolean(4, table.hasPrivateRoom());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    table.setId(keys.getInt(1));
                }
            }
            return table;
        } catch (SQLException e) {
            throw new StorageException("Үстел сақталмады: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Table> findById(int id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new StorageException("Үстел оқылмады: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Table> findAll() {
        List<Table> result = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY table_number");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new StorageException("Үстелдер оқылмады: " + e.getMessage(), e);
        }
    }

    private Table map(ResultSet rs) throws SQLException {
        return TableFactory.restore(rs.getInt("id"), TableType.valueOf(rs.getString("table_type")),
                rs.getInt("table_number"), rs.getInt("capacity"), rs.getBoolean("private_room"));
    }
}
