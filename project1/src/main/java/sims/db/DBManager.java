package sims.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBManager {

    private static DBManager instance;

    private final Connection connection;

    private DBManager() {
        try {
            this.connection = DriverManager.getConnection("jdbc:derby:directory:db/simsdb;create=true");
            SchemaInitializer.init(this.connection);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to connect to and initialize Derby database", e);
        }
    }

    public static synchronized DBManager getInstance() {
        if (instance == null) {
            instance = new DBManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public static void shutdownDerby() {
        try (Connection ignored = DriverManager.getConnection("jdbc:derby:;shutdown=true")) {
            // Derby always throws an SQLException to signal a successful shutdown.
        } catch (SQLException e) {
            if (!"XJ015".equals(e.getSQLState())) {
                throw new IllegalStateException("Failed to shut down Derby", e);
            }
        }
    }
}
