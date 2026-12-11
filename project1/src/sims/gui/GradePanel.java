package sims.gui;

import sims.common.EntityNotFoundException;
import sims.model.Course;
import sims.model.Grade;
import sims.model.Student;
import sims.service.CourseService;
import sims.service.GradeService;
import sims.service.StudentService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class GradePanel extends JPanel {
    private GradeService gradeService;
    private StudentService studentService;
    private CourseService courseService;
    private final JComboBox<String> studentBox = new JComboBox<>();
    private final JComboBox<String> courseBox = new JComboBox<>();
    private final JTextField scoreField = new JTextField(6);
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Student ID", "Course Code", "Score"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public GradePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Student:"));
        form.add(studentBox);
        form.add(new JLabel("Course:"));
        form.add(courseBox);
        form.add(new JLabel("Score:"));
        form.add(scoreField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        addButton(buttons, "Record Grade", e -> doRecord());
        addButton(buttons, "Transcript", e -> doTranscript());
        addButton(buttons, "Course Average", e -> doAverage());
        addButton(buttons, "Refresh", e -> refresh());

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshComboBoxes();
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

    private GradeService getService() {
        if (gradeService == null) {
            gradeService = new GradeService();
        }
        return gradeService;
    }

    private void addButton(JPanel panel, String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        panel.add(button);
    }

    /* ========== MODIFICATION POINT (Huang Ziyi): no exception handling on submit ==========
       doRecord calls recordGrade without any try-catch around the service call.
       When GradeService throws (score out of range, student has not enrolled),
       the exception bubbles up through the EDT, gets printed to the console and
       the user sees nothing - no dialog, no feedback.
       Fix later: wrap the service call in try-catch and show the message with
       showError() like the other panels do. */

    private void doRecord() {
        int score;
        try {
            score = Integer.parseInt(scoreField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Score must be a number between 0 and 100",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String studentId = selectedStudentId();
        String courseCode = selectedCourseCode();
        if (studentId == null || courseCode == null) {
            JOptionPane.showMessageDialog(this, "No students or courses available",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            getService().recordGrade(studentId, courseCode, score);
        } catch (EntityNotFoundException ex) {
            throw new RuntimeException(ex);
        }
        doTranscript();
        scoreField.setText("");
    }

    private void doTranscript() {
        String studentId = selectedStudentId();
        if (studentId == null) {
            JOptionPane.showMessageDialog(this, "No students available",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<Grade> grades = getService().getTranscript(studentId);
            fillTable(grades);
        } catch (EntityNotFoundException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void doAverage() {
        String courseCode = selectedCourseCode();
        if (courseCode == null) {
            JOptionPane.showMessageDialog(this, "No courses available",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double average = getService().getCourseAverage(courseCode);
            String message = Double.isNaN(average)
                    ? "No grades recorded yet for course " + courseCode
                    : "Average score of " + courseCode + ": " + String.format("%.2f", average);
            JOptionPane.showMessageDialog(this, message, "Course Average", JOptionPane.INFORMATION_MESSAGE);
        } catch (EntityNotFoundException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void refresh() {
        refreshComboBoxes();
        tableModel.setRowCount(0);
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

    private void fillTable(List<Grade> grades) {
        tableModel.setRowCount(0);
        for (Grade grade : grades) {
            tableModel.addRow(new Object[]{grade.getStudentId(), grade.getCourseCode(), grade.getScore()});
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
