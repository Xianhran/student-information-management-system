package sims.repository;

import sims.model.Enrollment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcEnrollmentRepository implements EnrollmentRepository {
    private final Connection connection;

    public JdbcEnrollmentRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Enrollment> findAll() {
        String sql = "SELECT STUDENT_ID, COURSE_CODE FROM ENROLLMENT ORDER BY STUDENT_ID, COURSE_CODE";
        List<Enrollment> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toEnrollment(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public List<Enrollment> findByStudentId(String studentId) {
        String sql = "SELECT STUDENT_ID, COURSE_CODE FROM ENROLLMENT WHERE STUDENT_ID = ? ORDER BY COURSE_CODE";
        List<Enrollment> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public List<Enrollment> findByCourseCode(String courseCode) {
        String sql = "SELECT STUDENT_ID, COURSE_CODE FROM ENROLLMENT WHERE COURSE_CODE = ? ORDER BY STUDENT_ID";
        List<Enrollment> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toEnrollment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public boolean exists(String studentId, String courseCode) {
        String sql = "SELECT 1 FROM ENROLLMENT WHERE STUDENT_ID = ? AND COURSE_CODE = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(Enrollment enrollment) {
        String sql = "INSERT INTO ENROLLMENT (STUDENT_ID, COURSE_CODE) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, enrollment.getStudentId());
            ps.setString(2, enrollment.getCourseCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(String studentId, String courseCode) {
        String sql = "DELETE FROM ENROLLMENT WHERE STUDENT_ID = ? AND COURSE_CODE = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseCode);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteByStudentId(String studentId) {
        String sql = "DELETE FROM ENROLLMENT WHERE STUDENT_ID = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteByCourseCode(String courseCode) {
        String sql = "DELETE FROM ENROLLMENT WHERE COURSE_CODE = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Enrollment toEnrollment(ResultSet rs) throws SQLException {
        return new Enrollment(rs.getString("STUDENT_ID"), rs.getString("COURSE_CODE"));
    }
}
