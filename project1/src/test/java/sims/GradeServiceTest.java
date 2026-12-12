package sims;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import sims.common.EntityNotFoundException;
import sims.model.Course;
import sims.model.Enrollment;
import sims.model.Grade;
import sims.model.Student;
import sims.repository.CourseRepository;
import sims.repository.EnrollmentRepository;
import sims.repository.GradeRepository;
import sims.repository.JdbcCourseRepository;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcGradeRepository;
import sims.repository.JdbcStudentRepository;
import sims.repository.StudentRepository;
import sims.service.GradeService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GradeServiceTest {
    private static Connection connection;
    private static GradeRepository gradeRepo;
    private static StudentRepository studentRepo;
    private static CourseRepository courseRepo;
    private static EnrollmentRepository enrollmentRepo;
    private static GradeService service;

    @BeforeClass
    public static void setUpDatabase() throws SQLException {
        connection = TestDb.create("gradeServiceTest");
        gradeRepo = new JdbcGradeRepository(connection);
        studentRepo = new JdbcStudentRepository(connection);
        courseRepo = new JdbcCourseRepository(connection);
        enrollmentRepo = new JdbcEnrollmentRepository(connection);
        service = new GradeService(gradeRepo, studentRepo, courseRepo, enrollmentRepo);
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
    public void recordGradeStoresScoreReadableThroughTranscript() throws Exception {
        studentRepo.save(new Student("S1", "Alice"));
        courseRepo.save(new Course("C1", "Course One"));
        enrollmentRepo.save(new Enrollment("S1", "C1"));

        service.recordGrade("S1", "C1", 77);

        List<Grade> transcript = service.getTranscript("S1");
        assertEquals(1, transcript.size());
        assertEquals(77, transcript.get(0).getScore());
        assertTrue(gradeRepo.find("S1", "C1").isPresent());
    }

    @Test
    public void scoreBoundariesZeroAndHundredAreAccepted() throws Exception {
        studentRepo.save(new Student("S1", "Alice"));
        studentRepo.save(new Student("S2", "Bob"));
        courseRepo.save(new Course("C1", "Course One"));
        courseRepo.save(new Course("C2", "Course Two"));
        enrollmentRepo.save(new Enrollment("S1", "C1"));
        enrollmentRepo.save(new Enrollment("S2", "C2"));

        service.recordGrade("S1", "C1", 0);
        service.recordGrade("S2", "C2", 100);

        assertEquals(0, gradeRepo.find("S1", "C1").get().getScore());
        assertEquals(100, gradeRepo.find("S2", "C2").get().getScore());
    }

    @Test(expected = IllegalArgumentException.class)
    public void scoreAboveHundredThrowsIllegalArgumentException() throws Exception {
        studentRepo.save(new Student("S1", "Alice"));
        courseRepo.save(new Course("C1", "Course One"));
        enrollmentRepo.save(new Enrollment("S1", "C1"));

        service.recordGrade("S1", "C1", 101);
    }

    @Test(expected = EntityNotFoundException.class)
    public void gradeWithoutEnrollmentThrowsEntityNotFoundException() throws Exception {
        studentRepo.save(new Student("S1", "Alice"));
        courseRepo.save(new Course("C1", "Course One"));

        service.recordGrade("S1", "C1", 60);
    }
}
