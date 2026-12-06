package infrastructure.datasource;

import domain.exception.StorageException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * ПАТТЕРН: Singleton.
 * Мәселе: қосылу баптаулары (URL, логин, құпиясөз) бір рет оқылып, барлық репозиторийге ортақ
 * болуы керек; әр класс өз бетінше db.properties оқымауы тиіс.
 * Баптаулар: resources/db.properties файлы (git-ке жүктелмейді) немесе DB_URL / DB_USER / DB_PASSWORD орта айнымалылары.
 */
public final class Database {
    private static Database instance;

    private final String url;
    private final String user;
    private final String password;

    private Database() {
        Properties props = new Properties();
        Path file = findConfigFile();
        if (file != null) {
            try (InputStream in = new FileInputStream(file.toFile())) {
                props.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new StorageException("db.properties оқылмады", e);
            }
        }
        this.url = pick("DB_URL", props, "db.url", "jdbc:postgresql://localhost:5432/restaurant");
        this.user = pick("DB_USER", props, "db.user", "postgres");
        this.password = pick("DB_PASSWORD", props, "db.password", "");
    }

    /** Баптау файлын іздейді: алдымен resources/db.properties, содан соң жұмыс папкасындағы db.properties. */
    private static Path findConfigFile() {
        for (String name : new String[]{"resources/db.properties", "db.properties"}) {
            Path path = Path.of(name);
            if (Files.exists(path)) {
                return path;
            }
        }
        return null;
    }

    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    private static String pick(String envName, Properties props, String propName, String defaultValue) {
        String env = System.getenv(envName);
        if (env != null && !env.isEmpty()) {
            return env;
        }
        return props.getProperty(propName, defaultValue);
    }

    /** Әр операцияға жаңа қосылу: ағындар арасында ортақ Connection болмайды, сондықтан қауіпсіз. */
    public Connection getConnection() throws SQLException {
        DriverManager.setLoginTimeout(5);
        return DriverManager.getConnection(url, user, password);
    }

    /** Кестелерді жасайды (бар болса, тимейді). Қосылу сәтсіз болса StorageException лақтырады. */
    public void initSchema() {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : Schema.STATEMENTS) {
                statement.execute(sql);
            }
        } catch (SQLException e) {
            throw new StorageException("PostgreSQL-ге қосылу немесе кесте жасау мүмкін болмады: " + e.getMessage(), e);
        }
    }

    public String getUrl() {
        return url;
    }
}
