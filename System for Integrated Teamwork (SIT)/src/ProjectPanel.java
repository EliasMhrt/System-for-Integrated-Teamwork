import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class ProjectPanel extends JPanel {

    private SystemManager manager;
    private SITController controller;
    private Student currentUser;
    private PortalSync portal;
    private Runnable onChanged;
    private JComboBox<String> projectCombo;
    private JButton visibilityButton;
    private JLabel headerLabel;
    private JLabel membershipLabel;
    private JProgressBar progressBar;
    private DefaultTableModel teamModel;
    private DefaultTableModel taskModel;
    private DefaultTableModel milestoneModel;
    private JTextArea logArea;
    private JTable teamTable;
    private JTable taskTable;

    public ProjectPanel(SystemManager manager, SITController controller,
                        Student currentUser, PortalSync portal, Runnable onChanged) {
        this.manager = manager;
        this.controller = controller;
        this.currentUser = currentUser;
        this.portal = portal;
        this.onChanged = onChanged;
        this.projectCombo = new JComboBox<String>();
        this.headerLabel = new JLabel(" ");
        this.membershipLabel = new JLabel(" ");
        this.progressBar = new JProgressBar(0, 100);
        this.teamTable = new JTable(this.teamModel = makeModel(
                new String[] {"ID", "Name", "Role", "Email"}));
        this.taskTable = new JTable(this.taskModel = makeModel(
                new String[] {"ID", "Title", "Deadline", "Status", "Assigned to"}));
        this.milestoneTableSetup();
        this.logArea = new JTextArea();
        this.logArea.setEditable(false);
        this.logArea.setLineWrap(true);

        boolean canManage = this.controller.canManage(this.currentUser);
        JPanel top = new JPanel(new BorderLayout(8, 6));
        JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selector.add(new JLabel("Project:"));
        selector.add(this.projectCombo);
        this.projectCombo.addActionListener(e -> this.refresh());
        top.add(selector, BorderLayout.NORTH);

        JPanel info = new JPanel(new GridLayout(2, 2, 8, 4));
        info.add(this.headerLabel);
        info.add(this.membershipLabel);
        info.add(new JLabel("Progress:"));
        info.add(this.progressBar);
        top.add(info, BorderLayout.SOUTH);

        JPanel teamButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        this.visibilityButton = new JButton();
        this.visibilityButton.addActionListener(e -> this.toggleVisibility());
        teamButtons.add(this.visibilityButton);
        JButton addMemberButton = new JButton("Add member");
        addMemberButton.setEnabled(canManage);
        addMemberButton.addActionListener(e -> this.addMember());
        JButton removeMemberButton = new JButton("Remove member");
        removeMemberButton.setEnabled(canManage);
        removeMemberButton.addActionListener(e -> this.removeMember());
        teamButtons.add(addMemberButton);
        teamButtons.add(removeMemberButton);

        JPanel taskButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addTaskButton = new JButton("Add task");
        addTaskButton.setEnabled(this.controller.canAssign(this.currentUser));
        addTaskButton.addActionListener(e -> this.editTask(null));
        JButton editTaskButton = new JButton("Edit task");
        editTaskButton.setEnabled(canManage);
        editTaskButton.addActionListener(e -> this.editTask(this.selectedTask()));
        JButton deleteTaskButton = new JButton("Delete task");
        deleteTaskButton.setEnabled(canManage);
        deleteTaskButton.addActionListener(e -> this.deleteTask());
        JButton statusButton = new JButton("Change status");
        statusButton.addActionListener(e -> this.changeStatus());
        taskButtons.add(addTaskButton);
        taskButtons.add(editTaskButton);
        taskButtons.add(deleteTaskButton);
        taskButtons.add(statusButton);

        JPanel milestoneButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addMilestoneButton = new JButton("Add check-in / milestone");
        addMilestoneButton.setEnabled(canManage);
        addMilestoneButton.addActionListener(e -> this.addMilestone());
        milestoneButtons.add(addMilestoneButton);

        JPanel logButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton postUpdateButton = new JButton("Post update");
        postUpdateButton.addActionListener(e -> this.postUpdate());
        logButtons.add(postUpdateButton);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Team", this.withButtons(this.teamTable, teamButtons));
        tabs.addTab("Tasks", this.withButtons(this.taskTable, taskButtons));
        tabs.addTab("Milestones", this.withButtons(
                new JScrollPane(new JTable(this.milestoneModel)), milestoneButtons));
        tabs.addTab("Project log", this.withButtons(new JScrollPane(this.logArea), logButtons));

        this.setLayout(new BorderLayout(8, 8));
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        this.add(top, BorderLayout.NORTH);
        this.add(tabs, BorderLayout.CENTER);
        this.refresh();
    }

    private DefaultTableModel makeModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void milestoneTableSetup() {
        this.milestoneModel = makeModel(new String[] {"Date", "Kind", "Title"});
    }

    private JPanel withButtons(java.awt.Component content, JPanel buttons) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(content, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    public void refresh() {
        ArrayList<Project> projects = this.manager.getProjectsVisibleTo(this.currentUser);
        int selectedIndex = this.projectCombo.getSelectedIndex();
        this.projectCombo.removeAllItems();
        int i = 0;
        while (i < projects.size()) {
            Project project = projects.get(i);
            this.projectCombo.addItem(project.getId() + " - " + project.getName());
            i = i + 1;
        }
        if (projects.size() == 0) {
            this.headerLabel.setText("No projects are visible to you.");
            this.membershipLabel.setText(" ");
            this.progressBar.setValue(0);
            this.visibilityButton.setText("Hide from non-team");
            this.visibilityButton.setEnabled(false);
            this.teamModel.setRowCount(0);
            this.taskModel.setRowCount(0);
            this.milestoneModel.setRowCount(0);
            this.logArea.setText("");
            return;
        }
        if (selectedIndex < 0 || selectedIndex >= projects.size()) {
            selectedIndex = 0;
        }
        this.projectCombo.setSelectedIndex(selectedIndex);
        Project project = projects.get(selectedIndex);
        this.visibilityButton.setText(project.isVisibleToNonMembers()
                ? "Hide from non-team" : "Show to non-team");
        this.visibilityButton.setEnabled(project.canChangeVisibility(this.currentUser));

        this.headerLabel.setText(project.getName() + " | Deadline: " + project.getDeadline()
                + " | " + project.getDescription());
        this.membershipLabel.setText(this.controller.canManage(this.currentUser)
                ? "You can manage this workspace."
                : "Role: " + this.currentUser.getRole());
        this.progressBar.setValue(project.getProgressPercent());
        this.progressBar.setString(project.getProgressPercent() + "%");
        this.progressBar.setStringPainted(true);

        this.teamModel.setRowCount(0);
        ArrayList<Student> team = project.getTeam();
        i = 0;
        while (i < team.size()) {
            Student member = team.get(i);
            this.teamModel.addRow(new String[] {member.getId(), member.getName(),
                    member.getRole(), member.getEmail()});
            i = i + 1;
        }

        this.taskModel.setRowCount(0);
        ArrayList<Task> tasks = project.getSortedTasksByDeadline();
        i = 0;
        while (i < tasks.size()) {
            Task task = tasks.get(i);
            String assignedName = "Nobody";
            Student assigned = this.manager.findStudentById(task.getAssignedStudentId());
            if (assigned != null) {
                assignedName = assigned.getName();
            }
            this.taskModel.addRow(new String[] {String.valueOf(task.getId()), task.getTitle(),
                    task.getDeadline(), task.getStatus(), assignedName});
            i = i + 1;
        }

        this.milestoneModel.setRowCount(0);
        ArrayList<Milestone> milestones = project.getSortedMilestones();
        i = 0;
        while (i < milestones.size()) {
            Milestone milestone = milestones.get(i);
            this.milestoneModel.addRow(new String[] {milestone.getDate(),
                    milestone.getKind(), milestone.getTitle()});
            i = i + 1;
        }

        StringBuilder logText = new StringBuilder();
        ArrayList<LogEntry> entries = project.getRecentLog(project.getLog().size());
        i = 0;
        while (i < entries.size()) {
            logText.append(entries.get(i).toString()).append("\n");
            i = i + 1;
        }
        this.logArea.setText(logText.toString());
    }

    private Project currentProject() {
        ArrayList<Project> projects = this.manager.getProjectsVisibleTo(this.currentUser);
        int index = this.projectCombo.getSelectedIndex();
        if (projects.size() == 0 || index < 0 || index >= projects.size()) {
            return null;
        }
        return projects.get(index);
    }

    private void toggleVisibility() {
        Project project = this.currentProject();
        if (project == null) {
            return;
        }
        boolean visible = project.isVisibleToNonMembers() == false;
        if (this.controller.setProjectVisibility(project.getId(), visible, this.currentUser)) {
            this.changed();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Only a Team Lead, Coordinator, or project creator can change visibility.",
                    "Project visibility", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Task selectedTask() {
        int row = this.taskTable.getSelectedRow();
        Project project = this.currentProject();
        if (project == null) {
            return null;
        }
        ArrayList<Task> tasks = project.getSortedTasksByDeadline();
        if (row < 0 || row >= tasks.size()) {
            JOptionPane.showMessageDialog(this, "Select a task in the table first.",
                    "Tasks", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return tasks.get(row);
    }

    private void changed() {
        if (this.onChanged != null) {
            this.onChanged.run();
        }
    }

    private void addMember() {
        Project project = this.currentProject();
        if (project == null) {
            return;
        }
        ArrayList<Student> candidates = new ArrayList<Student>();
        ArrayList<Student> all = this.manager.getStudents();
        int i = 0;
        while (i < all.size()) {
            if (project.isStudentOnTeam(all.get(i).getId()) == false) {
                candidates.add(all.get(i));
            }
            i = i + 1;
        }
        if (candidates.size() == 0) {
            JOptionPane.showMessageDialog(this, "All students are already on this team.",
                    "Add member", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] options = new String[candidates.size()];
        i = 0;
        while (i < candidates.size()) {
            options[i] = candidates.get(i).getId() + " - " + candidates.get(i).getName();
            i = i + 1;
        }
        String chosen = (String) JOptionPane.showInputDialog(this,
                "Choose a student to add:", "Add member",
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (chosen == null) {
            return;
        }
        String studentId = chosen.substring(0, chosen.indexOf(' '));
        boolean added = this.controller.addMember(project.getId(), studentId, this.currentUser);
        if (added) {
            this.changed();
        }
    }

    private void removeMember() {
        Project project = this.currentProject();
        if (project == null) {
            return;
        }
        int row = this.teamTable.getSelectedRow();
        ArrayList<Student> team = project.getTeam();
        if (row < 0 || row >= team.size()) {
            JOptionPane.showMessageDialog(this, "Select a team member first.",
                    "Remove member", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Student member = team.get(row);
        int answer = JOptionPane.showConfirmDialog(this,
                "Remove " + member.getName() + " from this project? Their tasks will be unassigned.",
                "Remove member", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            if (this.controller.removeStudentFromProject(
                    project.getId(), member.getId(), this.currentUser)) {
                this.changed();
            } else {
                JOptionPane.showMessageDialog(this, "Could not remove that member.",
                        "Remove member", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editTask(Task task) {
        Project project = this.currentProject();
        if (project == null) {
            return;
        }
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        TaskEditorDialog dialog = new TaskEditorDialog(frame, project, task);
        Task values = dialog.showDialog();
        if (values == null) {
            return;
        }
        boolean worked;
        if (task == null) {
            worked = this.controller.addTask(project.getId(), values.getTitle(),
                    values.getDescription(), values.getDeadline(),
                    values.getAssignedStudentId(), this.currentUser) != null;
        } else {
            worked = this.controller.updateTask(project.getId(), task.getId(),
                    values.getTitle(), values.getDescription(), values.getDeadline(),
                    values.getAssignedStudentId(), this.currentUser);
            if (worked) {
                Task stored = project.findTaskById(task.getId());
                if (stored != null) {
                    stored.setStatus(values.getStatus());
                    this.manager.saveToFile();
                }
            }
        }
        if (worked) {
            this.changed();
        } else {
            JOptionPane.showMessageDialog(this, "Could not save that task.",
                    "Tasks", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTask() {
        Project project = this.currentProject();
        Task task = this.selectedTask();
        if (project == null || task == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete task '" + task.getTitle() + "'?",
                "Delete task", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            if (this.controller.deleteTask(project.getId(), task.getId(), this.currentUser)) {
                this.changed();
            } else {
                JOptionPane.showMessageDialog(this, "Could not delete that task.",
                        "Delete task", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void changeStatus() {
        Project project = this.currentProject();
        Task task = this.selectedTask();
        if (project == null || task == null) {
            return;
        }
        String[] options = new String[] {
                Task.STATUS_TO_DO, Task.STATUS_DOING, Task.STATUS_DONE};
        String chosen = (String) JOptionPane.showInputDialog(this,
                "New status for '" + task.getTitle() + "':",
                "Change status", JOptionPane.QUESTION_MESSAGE, null, options, task.getStatus());
        if (chosen != null) {
            if (this.controller.setTaskStatus(project.getId(), task.getId(),
                    chosen, this.currentUser)) {
                this.changed();
            } else {
                JOptionPane.showMessageDialog(this, "You cannot change that task's status.",
                        "Change status", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void addMilestone() {
        Project project = this.currentProject();
        if (project == null) {
            return;
        }
        JTextField titleField = new JTextField(18);
        JTextField dateField = new JTextField(java.time.LocalDate.now().plusDays(7).toString(), 10);
        String[] kinds = new String[] {Milestone.KIND_CHECKIN, Milestone.KIND_MILESTONE};
        JComboBox<String> kindCombo = new JComboBox<String>(kinds);
        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Date (yyyy-mm-dd):"));
        form.add(dateField);
        form.add(new JLabel("Type:"));
        form.add(kindCombo);
        int answer = JOptionPane.showConfirmDialog(this, form,
                "Add check-in / milestone", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        String title = titleField.getText().trim();
        String date = dateField.getText().trim();
        String kind = (String) kindCombo.getSelectedItem();
        if (title.length() == 0 || SITController.isValidDate(date) == false) {
            JOptionPane.showMessageDialog(this, "Enter a title and a real yyyy-mm-dd date.",
                    "Add check-in / milestone", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (this.controller.addMilestone(project.getId(), title, date, kind, this.currentUser)) {
            this.changed();
        }
    }

    private void postUpdate() {
        Project project = this.currentProject();
        if (project == null) {
            return;
        }
        String message = JOptionPane.showInputDialog(this, "Your update:",
                "Post a project update", JOptionPane.QUESTION_MESSAGE);
        if (message != null) {
            if (this.controller.addLog(project.getId(), message, this.currentUser)) {
                this.changed();
            } else {
                JOptionPane.showMessageDialog(this, "You must be on the team to post an update.",
                        "Project log", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
