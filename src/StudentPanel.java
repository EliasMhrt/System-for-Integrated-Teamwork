import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class StudentPanel extends JPanel {

    private SystemManager manager;
    private SITController controller;
    private Student currentUser;
    private Runnable onChanged;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField idField;
    private JTextField nameField;
    private JTextField numberField;
    private JTextField emailField;
    private JComboBox<String> roleCombo;
    private JSpinner daysSpinner;

    public StudentPanel(SystemManager manager, SITController controller,
                        Student currentUser, Runnable onChanged) {
        this.manager = manager;
        this.controller = controller;
        this.currentUser = currentUser;
        this.onChanged = onChanged;
        this.tableModel = new DefaultTableModel(
                new String[] {"ID", "Name", "Number", "Role", "Email", "Alerts", "Days"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.table = new JTable(this.tableModel);
        this.idField = new JTextField(10);
        this.nameField = new JTextField(14);
        this.numberField = new JTextField(10);
        this.emailField = new JTextField(16);
        this.roleCombo = new JComboBox<String>(new String[] {
                Student.ROLE_LEAD, Student.ROLE_COORDINATOR, Student.ROLE_MEMBER});
        this.daysSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 30, 1));

        boolean allowed = this.controller.canManage(this.currentUser);
        JPanel form = new JPanel(new GridLayout(3, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Add a student"));
        form.add(new JLabel("Student ID:"));
        form.add(this.idField);
        form.add(new JLabel("Name:"));
        form.add(this.nameField);
        form.add(new JLabel("Student number:"));
        form.add(this.numberField);
        form.add(new JLabel("Email:"));
        form.add(this.emailField);
        form.add(new JLabel("Role:"));
        form.add(this.roleCombo);

        JButton addButton = new JButton("Add student");
        addButton.setEnabled(allowed);
        addButton.addActionListener(e -> this.addStudent());
        form.add(new JLabel(""));
        form.add(addButton);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("Notify days:"));
        actions.add(this.daysSpinner);
        JButton saveDaysButton = new JButton("Save alert days for selected");
        saveDaysButton.setEnabled(allowed);
        saveDaysButton.addActionListener(e -> this.saveAlertDays());
        JButton toggleButton = new JButton("Toggle alerts for selected");
        toggleButton.setEnabled(allowed);
        toggleButton.addActionListener(e -> this.toggleAlerts());
        JButton deleteButton = new JButton("Delete selected student");
        deleteButton.setEnabled(allowed);
        deleteButton.addActionListener(e -> this.deleteStudent());
        actions.add(saveDaysButton);
        actions.add(toggleButton);
        actions.add(deleteButton);

        if (allowed == false) {
            actions.add(new JLabel("(Lead/Coordinator only)"));
        }

        this.setLayout(new BorderLayout(8, 8));
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        this.add(form, BorderLayout.NORTH);
        this.add(new JScrollPane(this.table), BorderLayout.CENTER);
        this.add(actions, BorderLayout.SOUTH);
        this.refresh();
    }

    public void refresh() {
        this.tableModel.setRowCount(0);
        ArrayList<Student> students = this.manager.getStudents();
        int i = 0;
        while (i < students.size()) {
            Student student = students.get(i);
            this.tableModel.addRow(new String[] {
                    student.getId(), student.getName(), student.getStudentNumber(),
                    student.getRole(), student.getEmail(),
                    student.getNotifyEnabled() ? "ON" : "OFF",
                    String.valueOf(student.getNotifyDays())});
            i = i + 1;
        }
    }

    private Student selected() {
        int row = this.table.getSelectedRow();
        if (row < 0 || row >= this.manager.getStudents().size()) {
            JOptionPane.showMessageDialog(this, "Select a student in the table first.",
                    "Students", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return this.manager.getStudents().get(row);
    }

    private void addStudent() {
        String id = this.idField.getText().trim();
        String name = this.nameField.getText().trim();
        String number = this.numberField.getText().trim();
        String email = this.emailField.getText().trim();
        String role = (String) this.roleCombo.getSelectedItem();
        if (id.length() == 0 || name.length() == 0 || number.length() == 0
                || email.length() == 0) {
            JOptionPane.showMessageDialog(this, "Fill in all fields.",
                    "Add student", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Student added = this.controller.addStudent(id, name, number, email,
                role, this.currentUser);
        if (added == null) {
            JOptionPane.showMessageDialog(this,
                    "That ID or student number is already in use.",
                    "Add student", JOptionPane.ERROR_MESSAGE);
            return;
        }
        this.idField.setText("");
        this.nameField.setText("");
        this.numberField.setText("");
        this.emailField.setText("");
        this.refresh();
        if (this.onChanged != null) {
            this.onChanged.run();
        }
    }

    private void saveAlertDays() {
        Student student = this.selected();
        if (student == null) {
            return;
        }
        student.setNotifyDays((Integer) this.daysSpinner.getValue());
        this.manager.saveToFile();
        this.refresh();
        if (this.onChanged != null) {
            this.onChanged.run();
        }
    }

    private void toggleAlerts() {
        Student student = this.selected();
        if (student == null) {
            return;
        }
        student.setNotifyEnabled(student.getNotifyEnabled() == false);
        this.manager.saveToFile();
        this.refresh();
        if (this.onChanged != null) {
            this.onChanged.run();
        }
    }

    private void deleteStudent() {
        Student student = this.selected();
        if (student == null) {
            return;
        }
        if (student.getId().equals(this.currentUser.getId())) {
            JOptionPane.showMessageDialog(this, "You cannot delete your own active account.",
                    "Delete student", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + student.getName() + " and remove them from all teams?",
                "Delete student", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        boolean deleted = this.controller.deleteStudent(student.getId(), this.currentUser);
        if (deleted == false) {
            JOptionPane.showMessageDialog(this,
                    "Cannot delete the last Team Lead.",
                    "Delete student", JOptionPane.WARNING_MESSAGE);
            return;
        }
        this.refresh();
        if (this.onChanged != null) {
            this.onChanged.run();
        }
    }
}
