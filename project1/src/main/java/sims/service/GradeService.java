package sims.service;

import sims.common.EntityNotFoundException;
import sims.db.DBManager;
import sims.model.Grade;
import sims.repository.CourseRepository;
import sims.repository.EnrollmentRepository;
import sims.repository.GradeRepository;
import sims.repository.JdbcCourseRepository;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcGradeRepository;
import sims.repository.JdbcStudentRepository;
import sims.repository.StudentRepository;

import java.util.List;

public class GradeService {
    private final GradeRepository gradeRepo;
    private final StudentRepository studentRepo;
    private final CourseRepository courseRepo;
    private final EnrollmentRepository enrollmentRepo;

    public GradeService() {
        this(new JdbcGradeRepository(DBManager.getInstance().getConnection()),
                new JdbcStudentRepository(DBManager.getInstance().getConnection()),
                new JdbcCourseRepository(DBManager.getInstance().getConnection()),
                new JdbcEnrollmentRepository(DBManager.getInstance().getConnection()));
    }

    public GradeService(GradeRepository gradeRepo, StudentRepository studentRepo, CourseRepository courseRepo,
                        EnrollmentRepository enrollmentRepo) {
        this.gradeRepo = gradeRepo;
        this.studentRepo = studentRepo;
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
    }

    public void recordGrade(String studentId, String courseCode, int score) throws EntityNotFoundException {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100: " + score);
        }
        studentRepo.findById(studentId).orElseThrow(() -> new EntityNotFoundException("Student not found: " + studentId));
        courseRepo.findByCode(courseCode).orElseThrow(() -> new EntityNotFoundException("Course not found: " + courseCode));
        if (!enrollmentRepo.exists(studentId, courseCode)) {
            throw new EntityNotFoundException("Student has not enrolled in this course: " + studentId + ", " + courseCode);
        }
        gradeRepo.save(new Grade(studentId, courseCode, score));
    }

    public List<Grade> getTranscript(String studentId) throws EntityNotFoundException {
        studentRepo.findById(studentId).orElseThrow(() -> new EntityNotFoundException("Student not found: " + studentId));
        return gradeRepo.findByStudent(studentId);
    }

    public double getCourseAverage(String courseCode) throws EntityNotFoundException {
        courseRepo.findByCode(courseCode).orElseThrow(() -> new EntityNotFoundException("Course not found: " + courseCode));
        List<Grade> grades = gradeRepo.findByCourse(courseCode);
        if (grades.isEmpty()) {
            return Double.NaN;
        }
        double sum = 0;
        for (Grade g : grades) {
            sum += g.getScore();
        }
        return sum / grades.size();
    }
}
