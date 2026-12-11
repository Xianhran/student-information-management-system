package sims.gui;

import sims.common.DuplicateEntryException;
import sims.common.EntityNotFoundException;
import sims.model.Student;
import sims.service.StudentService;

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

public class StudentPanel extends JPanel {
    private StudentService studentService;
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"ID", "Name"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public StudentPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        addButton(buttons, "Add Student", e -> doAdd());
        addButton(buttons, "Update Student", e -> doUpdate());
        addButton(buttons, "Delete Student", e -> doDelete());
        addButton(buttons, "Refresh", e -> refresh());

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    private StudentService getService() {
        if (studentService == null) {
            studentService = new StudentService();
        }
        return studentService;
    }

    private void addButton(JPanel panel, String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        panel.add(button);
    }

    private void doAdd() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Student ID:"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            getService().addStudent(idField.getText().trim(), nameField.getText().trim());
            refresh();
        } catch (DuplicateEntryException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void doUpdate() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student in the table first",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = String.valueOf(tableModel.getValueAt(viewRow, 0));
        JTextField idField = new JTextField(id);
        idField.setEditable(false);
        JTextField nameField = new JTextField(String.valueOf(tableModel.getValueAt(viewRow, 1)));
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Student ID:"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            getService().updateStudent(id, nameField.getText().trim());
            refresh();
        } catch (EntityNotFoundException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void doDelete() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student in the table first",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = String.valueOf(tableModel.getValueAt(viewRow, 0));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete student " + id
                        + "? Enrollments and grades of this student will also be deleted.",
                "Confirm Delete", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            getService().deleteStudent(id);
            refresh();
        } catch (EntityNotFoundException | RuntimeException ex) {
            showError(ex);
        }
    }

    private void refresh() {
        try {
            List<Student> students = getService().getAllStudents();
            tableModel.setRowCount(0);
            for (Student student : students) {
                tableModel.addRow(new Object[]{student.getId(), student.getName()});
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
