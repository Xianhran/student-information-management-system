package sims;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import sims.common.DuplicateEntryException;
import sims.model.Course;
import sims.model.Student;
import sims.repository.CourseRepository;
import sims.repository.EnrollmentRepository;
import sims.repository.GradeRepository;
import sims.repository.JdbcCourseRepository;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcGradeRepository;
import sims.repository.JdbcStudentRepository;
import sims.repository.StudentRepository;
import sims.service.EnrollmentService;
import sims.service.GradeService;
import sims.service.StudentService;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class StudentServiceTest {
    private static Connection connection;
    private static StudentRepository studentRepo;
    private static CourseRepository courseRepo;
    private static EnrollmentRepository enrollmentRepo;
    private static GradeRepository gradeRepo;
    private static StudentService service;
    private static EnrollmentService enrollmentService;
    private static GradeService gradeService;

    @BeforeClass
    public static void setUpDatabase() throws SQLException {
        connection = TestDb.create("studentServiceTest");
        studentRepo = new JdbcStudentRepository(connection);
        courseRepo = new JdbcCourseRepository(connection);
        enrollmentRepo = new JdbcEnrollmentRepository(connection);
        gradeRepo = new JdbcGradeRepository(connection);
        service = new StudentService(studentRepo, enrollmentRepo, gradeRepo);
        enrollmentService = new EnrollmentService(enrollmentRepo, studentRepo, courseRepo);
        gradeService = new GradeService(gradeRepo, studentRepo, courseRepo, enrollmentRepo);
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
    public void addStudentSavesStudentVisibleThroughSearch() throws Exception {
        service.addStudent("S1", "Alice");

        Student found = service.searchStudent("S1");
        assertNotNull(found);
        assertEquals("Alice", found.getName());
    }

    @Test(expected = DuplicateEntryException.class)
    public void addStudentWithDuplicateIdThrowsDuplicateEntryException() throws Exception {
        service.addStudent("S1", "Alice");
        service.addStudent("S1", "Duplicate");
    }

    @Test(expected = IllegalArgumentException.class)
    public void addStudentWithBlankIdThrowsIllegalArgumentException() throws Exception {
        service.addStudent("   ", "No Name");
    }

    @Test
    public void deleteStudentCascadesEnrollmentAndGradeRemoval() throws Exception {
        courseRepo.save(new Course("C1", "Course One"));
        service.addStudent("S1", "Alice");
        enrollmentService.enroll("S1", "C1");
        gradeService.recordGrade("S1", "C1", 88);
        assertTrue(gradeRepo.find("S1", "C1").isPresent());
        assertEquals(1, enrollmentRepo.findByStudentId("S1").size());

        service.deleteStudent("S1");

        assertNull(service.searchStudent("S1"));
        assertTrue(enrollmentRepo.findByStudentId("S1").isEmpty());
        assertTrue(gradeRepo.findByStudent("S1").isEmpty());
    }
}
