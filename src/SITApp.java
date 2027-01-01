import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class SITApp extends JFrame {

    private static final String DATA_FILE = "data.txt";
    private static final String PORTAL_FILE = "sit_portal.txt";

    private SystemManager manager;
    private PortalSync portal;
    private SITController controller;
    private Student currentUser;
    private CardLayout cardLayout;
    private JPanel cards;
    private JTabbedPane tabs;
    private JLabel userLabel;
    private LoginPanel loginPanel;
    private JTextArea dashboardArea;
    private StudentPanel studentPanel;
    private ProjectPanel projectPanel;
    private CalendarPanel calendarPanel;
    private NotificationsPanel notificationsPanel;
    private PortalSyncPanel portalSyncPanel;

    public SITApp() {
        this.manager = new SystemManager(DATA_FILE);
        boolean loaded = this.manager.loadFromFile();
        this.portal = new PortalSync(PORTAL_FILE, this.manager);
        boolean sampleCreated = this.portal.createSampleIfMissing();
        boolean portalSynced = this.portal.sync();
        this.controller = new SITController(this.manager);
        System.out.println(loaded ? "Saved data was loaded." : "Starting with an empty system.");
        if (sampleCreated) {
            System.out.println("A sample SIT portal file was created: " + PORTAL_FILE);
        }
        if (portalSynced) {
            System.out.println("Portal sync completed. Students imported: "
                    + this.portal.getStudentsAdded() + ".");
            if (this.portal.getStudentsAdded() > 0 && this.manager.saveToFile() == false) {
                System.out.println("Could not save imported student accounts.");
            }
        } else {
            System.out.println("Portal sync failed; no portal accounts were imported.");
        }

        this.setTitle("System for Integrated Teamwork (SIT)");
        this.setSize(1120, 740);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent event) {
                manager.saveToFile();
                dispose();
                System.exit(0);
            }
        });

        this.cardLayout = new CardLayout();
        this.cards = new JPanel(this.cardLayout);
        this.loginPanel = new LoginPanel(this.manager, this::onLogin);
        this.cards.add(this.loginPanel, "login");
        this.cards.add(this.buildMainPanel(), "main");
        this.setContentPane(this.cards);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SITApp().setVisible(true);
        });
    }

    private JPanel buildMainPanel() {
        JPanel main = new JPanel(new BorderLayout());
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        this.userLabel = new JLabel("Not signed in");
        JButton newProjectButton = new JButton("New project");
        newProjectButton.addActionListener(e -> this.newProjectFlow());
        JButton saveButton = new JButton("Save data");
        saveButton.addActionListener(e -> this.controller.save());
        JButton switchButton = new JButton("Switch user");
        switchButton.addActionListener(e -> this.showLogin());
        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> {
            this.controller.save();
            this.dispose();
            System.exit(0);
        });
        toolbar.add(this.userLabel);
        toolbar.add(newProjectButton);
        toolbar.add(saveButton);
        toolbar.add(switchButton);
        toolbar.add(exitButton);
        main.add(toolbar, BorderLayout.NORTH);

        this.tabs = new JTabbedPane();
        main.add(this.tabs, BorderLayout.CENTER);
        return main;
    }

    private void showLogin() {
        this.loginPanel.refresh();
        this.cardLayout.show(this.cards, "login");
    }

    private void onLogin(Student user) {
        this.currentUser = user;
        this.userLabel.setText("Signed in as " + user.getName() + " | Role: " + user.getRole());
        this.buildTabs();
        this.cardLayout.show(this.cards, "main");
        this.refreshAll();
    }

    private void buildTabs() {
        this.tabs.removeAll();
        this.dashboardArea = new JTextArea();
        this.dashboardArea.setEditable(false);
        this.dashboardArea.setLineWrap(true);
        JPanel dashboard = new JPanel(new BorderLayout(8, 8));
        dashboard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton refreshDashboard = new JButton("Refresh dashboard");
        refreshDashboard.addActionListener(e -> this.refreshDashboard());
        dashboard.add(refreshDashboard, BorderLayout.NORTH);
        dashboard.add(new JScrollPane(this.dashboardArea), BorderLayout.CENTER);

        Runnable onChange = this::refreshAll;
        this.studentPanel = new StudentPanel(this.manager, this.controller,
                this.currentUser, onChange);
        this.projectPanel = new ProjectPanel(this.manager, this.controller,
                this.currentUser, this.portal, onChange);
        this.calendarPanel = new CalendarPanel(this.manager, this.currentUser);
        this.notificationsPanel = new NotificationsPanel(this.manager,
                this.currentUser, onChange);
        this.portalSyncPanel = new PortalSyncPanel(this.portal,
                this.currentUser, onChange);

        this.tabs.addTab("My dashboard", dashboard);
        this.tabs.addTab("Projects & tasks", this.projectPanel);
        this.tabs.addTab("Students", this.studentPanel);
        this.tabs.addTab("Calendar", this.calendarPanel);
        this.tabs.addTab("Notifications", this.notificationsPanel);
        this.tabs.addTab("Portal sync", this.portalSyncPanel);
    }

    public void refreshAll() {
        if (this.currentUser == null) {
            return;
        }
        this.refreshDashboard();
        if (this.projectPanel != null) {
            this.projectPanel.refresh();
        }
        if (this.studentPanel != null) {
            this.studentPanel.refresh();
        }
        if (this.calendarPanel != null) {
            this.calendarPanel.refresh();
        }
        if (this.notificationsPanel != null) {
            this.notificationsPanel.refresh();
        }
        if (this.portalSyncPanel != null) {
            this.portalSyncPanel.refresh();
        }
    }

    private void refreshDashboard() {
        if (this.dashboardArea == null || this.currentUser == null) {
            return;
        }
        StringBuilder text = new StringBuilder();
        text.append("===== MY DASHBOARD: ").append(this.currentUser.getName()).append(" =====\n\n");
        ArrayList<Project> myProjects = this.manager.findProjectsForStudent(this.currentUser.getId());
        if (myProjects.size() == 0) {
            text.append("You are not on any project teams yet.\n");
        }
        int i = 0;
        while (i < myProjects.size()) {
            Project project = myProjects.get(i);
            text.append(project.toString()).append("\n");
            text.append("My tasks:\n");
            int myTaskCount = 0;
            int j = 0;
            while (j < project.getTasks().size()) {
                Task task = project.getTasks().get(j);
                if (task.getAssignedStudentId().equals(this.currentUser.getId())) {
                    text.append("  ").append(task.toString());
                    if (task.isOverdue()) {
                        text.append(" (OVERDUE)");
                    }
                    text.append("\n");
                    myTaskCount = myTaskCount + 1;
                }
                j = j + 1;
            }
            if (myTaskCount == 0) {
                text.append("  No tasks assigned to you.\n");
            }
            ArrayList<Milestone> milestones = project.getSortedMilestones();
            if (milestones.size() > 0) {
                text.append("Next check-in: ").append(milestones.get(0).toString()).append("\n");
            } else {
                text.append("Next check-in: none planned.\n");
            }
            text.append("Project log:\n");
            ArrayList<LogEntry> recent = project.getRecentLog(2);
            int k = 0;
            while (k < recent.size()) {
                text.append("  ").append(recent.get(k).toString()).append("\n");
                k = k + 1;
            }
            text.append("\n");
            i = i + 1;
        }
        this.dashboardArea.setText(text.toString());
    }

    private void newProjectFlow() {
        if (this.controller.canManage(this.currentUser) == false) {
            JOptionPane.showMessageDialog(this,
                    "Only a Team Lead or Coordinator can create a project.",
                    "New project", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField nameField = new JTextField(20);
        JTextField descriptionField = new JTextField(20);
        JTextField deadlineField = new JTextField(
                java.time.LocalDate.now().plusDays(30).toString(), 10);
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Project name:"));
        form.add(nameField);
        form.add(new JLabel("Description:"));
        form.add(descriptionField);
        form.add(new JLabel("Deadline (yyyy-mm-dd):"));
        form.add(deadlineField);
        int answer = JOptionPane.showConfirmDialog(this, form,
                "Create a project", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        String name = nameField.getText().trim();
        String deadline = deadlineField.getText().trim();
        if (name.length() == 0 || SITController.isValidDate(deadline) == false) {
            JOptionPane.showMessageDialog(this, "Enter a name and a real yyyy-mm-dd date.",
                    "New project", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Project created = this.controller.addProject(name,
                descriptionField.getText().trim(), deadline, this.currentUser);
        if (created == null) {
            JOptionPane.showMessageDialog(this, "Could not create that project.",
                    "New project", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int applied = this.portal.applyPendingMilestones();
        this.refreshAll();
        JOptionPane.showMessageDialog(this,
                "Project '" + created.getName() + "' created (ID " + created.getId()
                        + "). You were added to the team.\n"
                        + "Portal milestones applied afterwards: " + applied,
                "New project", JOptionPane.INFORMATION_MESSAGE);
    }
}
