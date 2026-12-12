package sims.repository;

import sims.model.Course;

import java.util.List;
import java.util.Optional;

public interface CourseRepository {
    List<Course> findAll();

    Optional<Course> findByCode(String code);

    void save(Course course);

    void update(Course course);

    void delete(String code);
}
