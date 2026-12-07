package sims.service;

import sims.common.DuplicateEnrollmentException;
import sims.common.EntityNotFoundException;
import sims.common.Validator;
import sims.db.DBManager;
import sims.model.Enrollment;
import sims.repository.CourseRepository;
import sims.repository.EnrollmentRepository;
import sims.repository.JdbcCourseRepository;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcStudentRepository;
import sims.repository.StudentRepository;

import java.util.List;

public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepo;
    private final StudentRepository studentRepo;
    private final CourseRepository courseRepo;

    public EnrollmentService() {
        this(new JdbcEnrollmentRepository(DBManager.getInstance().getConnection()),
                new JdbcStudentRepository(DBManager.getInstance().getConnection()),
                new JdbcCourseRepository(DBManager.getInstance().getConnection()));
    }

    public EnrollmentService(EnrollmentRepository enrollmentRepo, StudentRepository studentRepo, CourseRepository courseRepo) {
        this.enrollmentRepo = enrollmentRepo;
        this.studentRepo = studentRepo;
        this.courseRepo = courseRepo;
    }

    public void enroll(String studentId, String courseCode) throws EntityNotFoundException, DuplicateEnrollmentException {
        Validator.validateStudentId(studentId);
        Validator.validateCourseCode(courseCode);
        studentRepo.findById(studentId).orElseThrow(() -> new EntityNotFoundException("Student not found: " + studentId));
        courseRepo.findByCode(courseCode).orElseThrow(() -> new EntityNotFoundException("Course not found: " + courseCode));
        if (enrollmentRepo.exists(studentId, courseCode)) {
            throw new DuplicateEnrollmentException("Student already enrolled in this course");
        }
        enrollmentRepo.save(new Enrollment(studentId, courseCode));
    }

    public void drop(String studentId, String courseCode) throws EntityNotFoundException {
        if (!enrollmentRepo.exists(studentId, courseCode)) {
            throw new EntityNotFoundException("Enrollment record not found");
        }
        enrollmentRepo.delete(studentId, courseCode);
    }

    public List<Enrollment> getEnrollmentsByStudent(String studentId) {
        return enrollmentRepo.findByStudentId(studentId);
    }

    public List<Enrollment> getStudentsByCourse(String courseCode) {
        return enrollmentRepo.findByCourseCode(courseCode);
    }
}
