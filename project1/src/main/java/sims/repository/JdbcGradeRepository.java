package sims.repository;

import sims.model.Grade;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcGradeRepository implements GradeRepository {
    private final Connection connection;

    public JdbcGradeRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Grade grade) {
        String updateSql = "UPDATE GRADE SET SCORE = ? WHERE STUDENT_ID = ? AND COURSE_CODE = ?";
        String insertSql = "INSERT INTO GRADE (STUDENT_ID, COURSE_CODE, SCORE) VALUES (?, ?, ?)";
        try (PreparedStatement update = connection.prepareStatement(updateSql)) {
            update.setInt(1, grade.getScore());
            update.setString(2, grade.getStudentId());
            update.setString(3, grade.getCourseCode());
            if (update.executeUpdate() > 0) {
                return;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
            insert.setString(1, grade.getStudentId());
            insert.setString(2, grade.getCourseCode());
            insert.setInt(3, grade.getScore());
            insert.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Grade> find(String studentId, String courseCode) {
        String sql = "SELECT STUDENT_ID, COURSE_CODE, SCORE FROM GRADE WHERE STUDENT_ID = ? AND COURSE_CODE = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toGrade(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Grade> findByStudent(String studentId) {
        String sql = "SELECT STUDENT_ID, COURSE_CODE, SCORE FROM GRADE WHERE STUDENT_ID = ? ORDER BY COURSE_CODE";
        List<Grade> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toGrade(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public List<Grade> findByCourse(String courseCode) {
        String sql = "SELECT STUDENT_ID, COURSE_CODE, SCORE FROM GRADE WHERE COURSE_CODE = ? ORDER BY STUDENT_ID";
        List<Grade> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toGrade(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public void deleteByStudent(String studentId) {
        String sql = "DELETE FROM GRADE WHERE STUDENT_ID = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteByCourse(String courseCode) {
        String sql = "DELETE FROM GRADE WHERE COURSE_CODE = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Grade toGrade(ResultSet rs) throws SQLException {
        return new Grade(rs.getString("STUDENT_ID"), rs.getString("COURSE_CODE"), rs.getInt("SCORE"));
    }
}
