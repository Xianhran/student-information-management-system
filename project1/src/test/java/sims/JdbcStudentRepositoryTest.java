package sims;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import sims.model.Student;
import sims.repository.JdbcStudentRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class JdbcStudentRepositoryTest {
    private static Connection connection;
    private static JdbcStudentRepository repository;

    @BeforeClass
    public static void setUpDatabase() throws SQLException {
        connection = TestDb.create("jdbcStudentRepositoryTest");
        repository = new JdbcStudentRepository(connection);
    }

    @Before
    public void clearTables() throws SQLException {
        TestDb.clear(connection);
    }

    @AfterClass
    public static void closeDatabase() throws SQLException {
        connection.close();
    }

    @Test
    public void insertThenFindByIdReturnsSavedStudent() {
        repository.save(new Student("S1", "Alice"));

        Student found = repository.findById("S1").orElseThrow(AssertionError::new);
        assertEquals("S1", found.getId());
        assertEquals("Alice", found.getName());
    }

    @Test(expected = RuntimeException.class)
    public void duplicatePrimaryKeyInsertThrowsRuntimeException() {
        repository.save(new Student("S1", "First"));
        repository.save(new Student("S1", "Duplicate"));
    }

    @Test
    public void findAllReturnsStudentsSortedById() {
        repository.save(new Student("S2", "Bob"));
        repository.save(new Student("S1", "Alice"));
        repository.save(new Student("S3", "Carol"));

        List<Student> all = repository.findAll();
        assertEquals(3, all.size());
        assertEquals("S1", all.get(0).getId());
        assertEquals("S2", all.get(1).getId());
        assertEquals("S3", all.get(2).getId());
    }

    @Test
    public void deleteRemovesStudentFromFindById() {
        repository.save(new Student("S1", "Alice"));

        repository.delete("S1");

        assertFalse(repository.findById("S1").isPresent());
    }
}
