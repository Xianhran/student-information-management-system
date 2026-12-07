package sims.repository;

import sims.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    List<Student> findAll();

    Optional<Student> findById(String id);

    void save(Student student);

    void update(Student student);

    void delete(String id);
}
