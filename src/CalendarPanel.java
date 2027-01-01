import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class CalendarPanel extends JPanel {

    private SystemManager manager;
    private Student currentUser;
    private DefaultTableModel tableModel;
    private JTable table;
    private ArrayList<String[]> entries;

    public CalendarPanel(SystemManager manager, Student currentUser) {
        this.manager = manager;
        this.currentUser = currentUser;
        this.entries = new ArrayList<String[]>();
        this.tableModel = new DefaultTableModel(
                new String[] {"Date", "Type", "Description", "Status"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.table = new JTable(this.tableModel);

        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("Calendar of all deadlines (sorted by date)"), BorderLayout.WEST);
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> this.refresh());
        top.add(refreshButton, BorderLayout.EAST);

        this.setLayout(new BorderLayout(8, 8));
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        this.add(top, BorderLayout.NORTH);
        this.add(new JScrollPane(this.table), BorderLayout.CENTER);
        this.refresh();
    }

    public void refresh() {
        this.entries = new ArrayList<String[]>();
        ArrayList<Project> projects = this.manager.getProjectsVisibleTo(this.currentUser);
        int i = 0;
        while (i < projects.size()) {
            Project project = projects.get(i);
            this.entries.add(new String[] {project.getDeadline(), "Project deadline",
                    project.getName(), this.overdueText(project.getDeadline(), false)});

            int j = 0;
            while (j < project.getMilestones().size()) {
                Milestone milestone = project.getMilestones().get(j);
                this.entries.add(new String[] {milestone.getDate(), milestone.getKind(),
                        milestone.getTitle() + " (" + project.getName() + ")",
                        this.overdueText(milestone.getDate(), false)});
                j = j + 1;
            }

            int k = 0;
            while (k < project.getTasks().size()) {
                Task task = project.getTasks().get(k);
                this.entries.add(new String[] {task.getDeadline(), "Task",
                        task.getTitle() + " (" + project.getName() + ") - " + task.getStatus(),
                        this.overdueText(task.getDeadline(), task.isDone())});
                k = k + 1;
            }
            i = i + 1;
        }

        int a = 0;
        while (a < this.entries.size() - 1) {
            int smallest = a;
            int b = a + 1;
            while (b < this.entries.size()) {
                if (this.entries.get(b)[0].compareTo(this.entries.get(smallest)[0]) < 0) {
                    smallest = b;
                }
                b = b + 1;
            }
            String[] temporary = this.entries.get(a);
            this.entries.set(a, this.entries.get(smallest));
            this.entries.set(smallest, temporary);
            a = a + 1;
        }

        this.tableModel.setRowCount(0);
        this.table.setRowSelectionAllowed(false);
        int c = 0;
        while (c < this.entries.size()) {
            String[] row = this.entries.get(c);
            this.tableModel.addRow(row);
            if (row[3].equals("OVERDUE")) {
                this.table.setRowSelectionAllowed(true);
            }
            c = c + 1;
        }
        if (this.entries.size() == 0) {
            this.tableModel.addRow(new String[] {"-", "-", "There are no deadlines yet.", ""});
        }
    }

    private String overdueText(String date, boolean done) {
        String text = "";
        if (done == false && SITController.isValidDate(date)) {
            try {
                if (java.time.LocalDate.parse(date).isBefore(java.time.LocalDate.now())) {
                    text = "OVERDUE";
                }
            } catch (Exception error) {
                text = "";
            }
        }
        return text;
    }
}
