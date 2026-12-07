package sims.service;

import sims.common.DuplicateEntryException;
import sims.common.EntityNotFoundException;
import sims.common.Validator;
import sims.db.DBManager;
import sims.model.Student;
import sims.repository.EnrollmentRepository;
import sims.repository.GradeRepository;
import sims.repository.JdbcEnrollmentRepository;
import sims.repository.JdbcGradeRepository;
import sims.repository.JdbcStudentRepository;
import sims.repository.StudentRepository;

import java.util.List;

public class StudentService {
    private final StudentRepository studentRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final GradeRepository gradeRepo;

    public StudentService() {
        this(new JdbcStudentRepository(DBManager.getInstance().getConnection()),
                new JdbcEnrollmentRepository(DBManager.getInstance().getConnection()),
                new JdbcGradeRepository(DBManager.getInstance().getConnection()));
    }

    public StudentService(StudentRepository studentRepo, EnrollmentRepository enrollmentRepo, GradeRepository gradeRepo) {
        this.studentRepo = studentRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.gradeRepo = gradeRepo;
    }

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
