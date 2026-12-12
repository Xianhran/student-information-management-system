package sims.gui;

import sims.common.DuplicateEnrollmentException;
import sims.common.EntityNotFoundException;
import sims.model.Course;
import sims.model.Enrollment;
import sims.model.Student;
import sims.service.CourseService;
import sims.service.EnrollmentService;
import sims.service.StudentService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class EnrollmentPanel extends JPanel {
    private EnrollmentService enrollmentService;
    private StudentService studentService;
    private CourseService courseService;
    private final JComboBox<String> studentBox = new JComboBox<>();
    private final JComboBox<String> courseBox = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Student ID", "Course Code"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public EnrollmentPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Student:"));
        form.add(studentBox);
        form.add(new JLabel("Course:"));
        form.add(courseBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        addButton(buttons, "Enroll", e -> doEnroll());
        addButton(buttons, "Drop", e -> doDrop());
        addButton(buttons, "By Student", e -> showByStudent());
        addButton(buttons, "By Course", e -> showByCourse());

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshComboBoxes();
    }

    private EnrollmentService getEnrollmentService() {
        if (enrollmentService == null) {
            enrollmentService = new EnrollmentService();
        }
        return enrollmentService;
    }

    private StudentService getStudentService() {
        if (studentService == null) {
            studentService = new StudentService();
        }
        return studentService;
    }

    private CourseService getCourseService() {
        if (courseService == null) {
            courseService = new CourseService();
        }
        return courseService;
    }

    private void addButton(JPanel panel, String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        panel.add(button);
    }

    private void doEnroll() {
        String studentId = selectedStudentId();
        String courseCode = selectedCourseCode();
        if (studentId == null || courseCode == null) {
            JOptionPane.showMessageDialog(this, "No students or courses available",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            getEnrollmentService().enroll(studentId, courseCode);
            showByStudent();
        } catch (EntityNotFoundException | DuplicateEnrollmentException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void doDrop() {
        String studentId = selectedStudentId();
        String courseCode = selectedCourseCode();
        if (studentId == null || courseCode == null) {
            JOptionPane.showMessageDialog(this, "No students or courses available",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            getEnrollmentService().drop(studentId, courseCode);
            showByStudent();
        } catch (EntityNotFoundException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void showByStudent() {
        String studentId = selectedStudentId();
        if (studentId == null) {
            JOptionPane.showMessageDialog(this, "No students available",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            fillTable(getEnrollmentService().getEnrollmentsByStudent(studentId));
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void showByCourse() {
        String courseCode = selectedCourseCode();
        if (courseCode == null) {
            JOptionPane.showMessageDialog(this, "No courses available",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            fillTable(getEnrollmentService().getStudentsByCourse(courseCode));
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private String selectedStudentId() {
        String display = (String) studentBox.getSelectedItem();
        return display == null ? null : display.split(" - ")[0];
    }

    private String selectedCourseCode() {
        String display = (String) courseBox.getSelectedItem();
        return display == null ? null : display.split(" - ")[0];
    }

    private void refreshComboBoxes() {
        try {
            studentBox.removeAllItems();
            List<Student> students = getStudentService().getAllStudents();
            for (Student student : students) {
                studentBox.addItem(student.getId() + " - " + student.getName());
            }
            courseBox.removeAllItems();
            List<Course> courses = getCourseService().getAllCourses();
            for (Course course : courses) {
                courseBox.addItem(course.getCode() + " - " + course.getTitle());
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void fillTable(List<Enrollment> list) {
        tableModel.setRowCount(0);
        for (Enrollment enrollment : list) {
            tableModel.addRow(new Object[]{enrollment.getStudentId(), enrollment.getCourseCode()});
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
