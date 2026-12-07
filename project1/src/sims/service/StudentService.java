package sims.service;

import sims.common.DuplicateEntryException;
import sims.common.EntityNotFoundException;
import sims.common.Validator;
import sims.db.DBManager;
import sims.model.Student;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcGradeRepository;
import sims.repository.JdbcStudentRepository;

import java.util.List;

public class StudentService {
    private JdbcStudentRepository studentRepo = new JdbcStudentRepository(DBManager.getInstance().getConnection());
    private JdbcEnrollmentRepository enrollmentRepo = new JdbcEnrollmentRepository(DBManager.getInstance().getConnection());
    private JdbcGradeRepository gradeRepo = new JdbcGradeRepository(DBManager.getInstance().getConnection());

    public void addStudent(String id, String name) throws DuplicateEntryException {
        Validator.validateStudentId(id);
        if (studentRepo.findById(id).isPresent()) {
            throw new DuplicateEntryException("Student ID already exists: " + id);
        }
        studentRepo.save(new Student(id, name));
    }

    public void updateStudent(String id, String name) throws EntityNotFoundException {
        Validator.validateStudentId(id);
        studentRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Student ID not found: " + id));
        studentRepo.update(new Student(id, name));
    }

    public void deleteStudent(String id) throws EntityNotFoundException {
        studentRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Student ID not found: " + id));
        enrollmentRepo.deleteByStudentId(id);
        gradeRepo.deleteByStudent(id);
        studentRepo.delete(id);
    }

    public List<Student> getAllStudents() {
        return studentRepo.findAll();
    }

    public Student searchStudent(String id) {
        return studentRepo.findById(id).orElse(null);
    }
}
