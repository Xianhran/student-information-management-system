package sims.service;

import sims.common.EntityNotFoundException;
import sims.db.DBManager;
import sims.model.Grade;
import sims.repository.JdbcCourseRepository;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcGradeRepository;
import sims.repository.JdbcStudentRepository;

import java.util.List;

public class GradeService {
    private JdbcGradeRepository gradeRepo = new JdbcGradeRepository(DBManager.getInstance().getConnection());
    private JdbcStudentRepository studentRepo = new JdbcStudentRepository(DBManager.getInstance().getConnection());
    private JdbcCourseRepository courseRepo = new JdbcCourseRepository(DBManager.getInstance().getConnection());
    private JdbcEnrollmentRepository enrollmentRepo = new JdbcEnrollmentRepository(DBManager.getInstance().getConnection());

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
