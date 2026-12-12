package sims.gui;

import sims.common.DuplicateEntryException;
import sims.common.EntityNotFoundException;
import sims.model.Course;
import sims.service.CourseService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class CoursePanel extends JPanel {
    private CourseService courseService;
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Code", "Title"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public CoursePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        addButton(buttons, "Add Course", e -> doAdd());
        addButton(buttons, "Update Course", e -> doUpdate());
        addButton(buttons, "Delete Course", e -> doDelete());
        addButton(buttons, "Refresh", e -> refresh());

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    private CourseService getService() {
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

    private void doAdd() {
        JTextField codeField = new JTextField();
        JTextField titleField = new JTextField();
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Course Code:"));
        form.add(codeField);
        form.add(new JLabel("Title:"));
        form.add(titleField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Course",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            getService().addCourse(codeField.getText().trim(), titleField.getText().trim());
            refresh();
        } catch (DuplicateEntryException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void doUpdate() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a course in the table first",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String code = String.valueOf(tableModel.getValueAt(viewRow, 0));
        JTextField codeField = new JTextField(code);
        codeField.setEditable(false);
        JTextField titleField = new JTextField(String.valueOf(tableModel.getValueAt(viewRow, 1)));
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Course Code:"));
        form.add(codeField);
        form.add(new JLabel("Title:"));
        form.add(titleField);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Course",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            getService().updateCourse(code, titleField.getText().trim());
            refresh();
        } catch (EntityNotFoundException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void doDelete() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a course in the table first",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String code = String.valueOf(tableModel.getValueAt(viewRow, 0));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete course " + code
                        + "? Enrollments and grades of this course will also be deleted.",
                "Confirm Delete", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            getService().deleteCourse(code);
            refresh();
        } catch (EntityNotFoundException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void refresh() {
        try {
            List<Course> courses = getService().getAllCourses();
            tableModel.setRowCount(0);
            for (Course course : courses) {
                tableModel.addRow(new Object[]{course.getCode(), course.getTitle()});
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
