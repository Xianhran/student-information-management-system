package sims.service;

import sims.common.DuplicateEntryException;
import sims.common.EntityNotFoundException;
import sims.common.Validator;
import sims.db.DBManager;
import sims.model.Course;
import sims.repository.JdbcCourseRepository;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcGradeRepository;

import java.util.List;

public class CourseService {
    private JdbcCourseRepository courseRepo = new JdbcCourseRepository(DBManager.getInstance().getConnection());
    private JdbcEnrollmentRepository enrollmentRepo = new JdbcEnrollmentRepository(DBManager.getInstance().getConnection());
    private JdbcGradeRepository gradeRepo = new JdbcGradeRepository(DBManager.getInstance().getConnection());

    public void addCourse(String code, String title) throws DuplicateEntryException {
        Validator.validateCourseCode(code);
        if (courseRepo.findByCode(code).isPresent()) {
            throw new DuplicateEntryException("Course code already exists: " + code);
        }
        courseRepo.save(new Course(code, title));
    }

    public void updateCourse(String code, String title) throws EntityNotFoundException {
        Validator.validateCourseCode(code);
        courseRepo.findByCode(code).orElseThrow(() -> new EntityNotFoundException("Course code not found: " + code));
        courseRepo.update(new Course(code, title));
    }

    public void deleteCourse(String code) throws EntityNotFoundException {
        courseRepo.findByCode(code).orElseThrow(() -> new EntityNotFoundException("Course code not found: " + code));
        enrollmentRepo.deleteByCourseCode(code);
        gradeRepo.deleteByCourse(code);
        courseRepo.delete(code);
    }

    public List<Course> getAllCourses() {
        return courseRepo.findAll();
    }
}
