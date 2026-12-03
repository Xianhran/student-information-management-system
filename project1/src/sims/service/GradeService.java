package sims.service;

import sims.common.EntityNotFoundException;
import sims.model.Grade;
import sims.repository.CsvCourseRepository;
import sims.repository.CsvEnrollmentRepository;
import sims.repository.CsvGradeRepository;
import sims.repository.CsvStudentRepository;

import java.util.List;

public class GradeService {
    private CsvGradeRepository gradeRepo = new CsvGradeRepository();
    private CsvStudentRepository studentRepo = new CsvStudentRepository();
    private CsvCourseRepository courseRepo = new CsvCourseRepository();
    private CsvEnrollmentRepository enrollmentRepo = new CsvEnrollmentRepository();

    public void recordGrade(String studentId, String courseCode, int score) throws EntityNotFoundException {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100: " + score);
        }
        if (studentRepo.findById(studentId) == null) {
            throw new EntityNotFoundException("Student not found: " + studentId);
        }
        if (courseRepo.findByCode(courseCode) == null) {
            throw new EntityNotFoundException("Course not found: " + courseCode);
        }
        if (!enrollmentRepo.exists(studentId, courseCode)) {
            throw new EntityNotFoundException("Student has not enrolled in this course: " + studentId + ", " + courseCode);
        }
        gradeRepo.save(new Grade(studentId, courseCode, score));
    }

    public List<Grade> getTranscript(String studentId) throws EntityNotFoundException {
        if (studentRepo.findById(studentId) == null) {
            throw new EntityNotFoundException("Student not found: " + studentId);
        }
        return gradeRepo.findByStudent(studentId);
    }

    public double getCourseAverage(String courseCode) throws EntityNotFoundException {
        if (courseRepo.findByCode(courseCode) == null) {
            throw new EntityNotFoundException("Course not found: " + courseCode);
        }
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
