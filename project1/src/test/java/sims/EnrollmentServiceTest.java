package sims;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import sims.common.DuplicateEnrollmentException;
import sims.common.EntityNotFoundException;
import sims.model.Course;
import sims.model.Student;
import sims.repository.CourseRepository;
import sims.repository.EnrollmentRepository;
import sims.repository.JdbcCourseRepository;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcStudentRepository;
import sims.repository.StudentRepository;
import sims.service.EnrollmentService;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class EnrollmentServiceTest {
    private static Connection connection;
    private static EnrollmentRepository enrollmentRepo;
    private static StudentRepository studentRepo;
    private static CourseRepository courseRepo;
    private static EnrollmentService service;

    @BeforeClass
    public static void setUpDatabase() throws SQLException {
        connection = TestDb.create("enrollmentServiceTest");
        enrollmentRepo = new JdbcEnrollmentRepository(connection);
        studentRepo = new JdbcStudentRepository(connection);
        courseRepo = new JdbcCourseRepository(connection);
        service = new EnrollmentService(enrollmentRepo, studentRepo, courseRepo);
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
    public void enrollSucceedsAndIsQueryableFromBothSides() throws Exception {
        studentRepo.save(new Student("S1", "Alice"));
        courseRepo.save(new Course("C1", "Course One"));

        service.enroll("S1", "C1");

        assertTrue(enrollmentRepo.exists("S1", "C1"));
        assertEquals(1, service.getEnrollmentsByStudent("S1").size());
        assertEquals(1, service.getStudentsByCourse("C1").size());
    }

    @Test(expected = DuplicateEnrollmentException.class)
    public void duplicateEnrollmentThrowsDuplicateEnrollmentException() throws Exception {
        studentRepo.save(new Student("S1", "Alice"));
        courseRepo.save(new Course("C1", "Course One"));
        service.enroll("S1", "C1");
        service.enroll("S1", "C1");
    }

    @Test(expected = EntityNotFoundException.class)
    public void enrollWithMissingStudentThrowsEntityNotFoundException() throws Exception {
        courseRepo.save(new Course("C1", "Course One"));

        service.enroll("S404", "C1");
    }
}
