package sims.db;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class SchemaInitializer {

    private SchemaInitializer() {
    }

    public static void init(Connection c) throws SQLException {
        createTableIfMissing(c, "STUDENT",
                "CREATE TABLE STUDENT (ID VARCHAR(32) PRIMARY KEY, NAME VARCHAR(100) NOT NULL)");
        createTableIfMissing(c, "COURSE",
                "CREATE TABLE COURSE (CODE VARCHAR(32) PRIMARY KEY, TITLE VARCHAR(100) NOT NULL)");
        createTableIfMissing(c, "ENROLLMENT",
                "CREATE TABLE ENROLLMENT (STUDENT_ID VARCHAR(32) NOT NULL, COURSE_CODE VARCHAR(32) NOT NULL, "
                        + "PRIMARY KEY (STUDENT_ID, COURSE_CODE))");
        createTableIfMissing(c, "GRADE",
                "CREATE TABLE GRADE (STUDENT_ID VARCHAR(32) NOT NULL, COURSE_CODE VARCHAR(32) NOT NULL, "
                        + "SCORE INT NOT NULL, PRIMARY KEY (STUDENT_ID, COURSE_CODE))");
    }

    private static void createTableIfMissing(Connection c, String tableName, String ddl) throws SQLException {
        if (tableExists(c, tableName)) {
            return;
        }
        try (Statement statement = c.createStatement()) {
            statement.executeUpdate(ddl);
        }
    }

    private static boolean tableExists(Connection c, String tableName) throws SQLException {
        DatabaseMetaData metaData = c.getMetaData();
        try (ResultSet tables = metaData.getTables(null, null, tableName, new String[]{"TABLE"})) {
            return tables.next();
        }
    }
}
