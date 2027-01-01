import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Frame;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class TaskEditorDialog extends JDialog {

    private Project project;
    private Task existing;
    private JTextField titleField;
    private JTextField descriptionField;
    private JTextField deadlineField;
    private JComboBox<String> statusCombo;
    private JComboBox<String> assignedCombo;
    private Task result;
    private boolean approved;

    public TaskEditorDialog(Frame parent, Project project, Task existing) {
        super(parent, existing == null ? "Add Task" : "Edit Task", true);
        this.project = project;
        this.existing = existing;
        this.approved = false;
        this.result = null;
        this.titleField = new JTextField(20);
        this.descriptionField = new JTextField(20);
        this.deadlineField = new JTextField(10);
        this.statusCombo = new JComboBox<String>(new String[] {
                Task.STATUS_TO_DO, Task.STATUS_DOING, Task.STATUS_DONE});
        ArrayList<String> assignees = new ArrayList<String>();
        assignees.add(Task.NO_STUDENT + " Nobody");
        int i = 0;
        while (i < project.getTeam().size()) {
            Student member = project.getTeam().get(i);
            assignees.add(member.getId() + " " + member.getName());
            i = i + 1;
        }
        this.assignedCombo = new JComboBox<String>(assignees.toArray(new String[0]));

        if (existing != null) {
            this.titleField.setText(existing.getTitle());
            this.descriptionField.setText(existing.getDescription());
            this.deadlineField.setText(existing.getDeadline());
            this.statusCombo.setSelectedItem(existing.getStatus());
            this.selectAssignee(existing.getAssignedStudentId());
        } else {
            this.deadlineField.setText(java.time.LocalDate.now().plusDays(7).toString());
        }

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Title:"));
        form.add(this.titleField);
        form.add(new JLabel("Description:"));
        form.add(this.descriptionField);
        form.add(new JLabel("Deadline (yyyy-mm-dd):"));
        form.add(this.deadlineField);
        form.add(new JLabel("Status:"));
        form.add(this.statusCombo);
        form.add(new JLabel("Assigned to:"));
        form.add(this.assignedCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = new JButton("Save");
        okButton.addActionListener(e -> this.confirm());
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> this.dispose());
        buttons.add(okButton);
        buttons.add(cancelButton);

        this.setLayout(new BorderLayout());
        this.add(form, BorderLayout.CENTER);
        this.add(buttons, BorderLayout.SOUTH);
        this.pack();
        this.setLocationRelativeTo(parent);
    }

    public Task showDialog() {
        this.setVisible(true);
        return this.result;
    }

    private void confirm() {
        String title = this.titleField.getText().trim();
        String description = this.descriptionField.getText().trim();
        String deadline = this.deadlineField.getText().trim();
        if (title.length() == 0) {
            JOptionPane.showMessageDialog(this, "Enter a task title.",
                    "Task", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (SITController.isValidDate(deadline) == false) {
            JOptionPane.showMessageDialog(this,
                    "Use a real calendar date in yyyy-mm-dd format (no February 31).",
                    "Task", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String chosen = (String) this.assignedCombo.getSelectedItem();
        String assignedId = chosen.substring(0, chosen.indexOf(' '));
        int id = this.existing == null ? -1 : this.existing.getId();
        Task task = new Task(id, title, description, deadline, assignedId);
        task.setStatus((String) this.statusCombo.getSelectedItem());
        this.result = task;
        this.approved = true;
        this.dispose();
    }

    private void selectAssignee(String studentId) {
        int i = 0;
        while (i < this.assignedCombo.getItemCount()) {
            String item = this.assignedCombo.getItemAt(i);
            if (item.startsWith(studentId + " ")) {
                this.assignedCombo.setSelectedIndex(i);
                return;
            }
            i = i + 1;
        }
    }

    public boolean isApproved() {
        return this.approved;
    }
}
