package sims;

import sims.db.SchemaInitializer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class TestDb {
    private TestDb() {
    }

    public static Connection create(String name) throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:derby:memory:" + name + ";create=true");
        SchemaInitializer.init(c);
        return c;
    }

    public static void clear(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM GRADE");
            s.executeUpdate("DELETE FROM ENROLLMENT");
            s.executeUpdate("DELETE FROM STUDENT");
            s.executeUpdate("DELETE FROM COURSE");
        }
    }
}
