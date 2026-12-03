package sims.repository;

import sims.model.Grade;

import java.util.List;

public interface GradeRepository {
    void save(Grade grade);

    Grade find(String studentId, String courseCode);

    List<Grade> findByStudent(String studentId);

    List<Grade> findByCourse(String courseCode);

    void deleteByStudent(String studentId);

    void deleteByCourse(String courseCode);
}
