import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

public class LoginPanel extends JPanel {

    private SystemManager manager;
    private Consumer<Student> onLogin;
    private JList<String> studentList;
    private DefaultListModel<String> listModel;
    private ArrayList<Student> students;

    public LoginPanel(SystemManager manager, Consumer<Student> onLogin) {
        this.manager = manager;
        this.onLogin = onLogin;
        this.students = new ArrayList<Student>();
        this.listModel = new DefaultListModel<String>();
        this.studentList = new JList<String>(this.listModel);

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("System for Integrated Teamwork (SIT)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        main.add(title, BorderLayout.NORTH);

        JLabel hint = new JLabel("Select your account to sign in:");
        main.add(hint, BorderLayout.WEST);

        this.listModel.addElement("No students registered.");
        main.add(new JScrollPane(this.studentList), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout());
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> this.login());
        JButton refreshButton = new JButton("Refresh list");
        refreshButton.addActionListener(e -> this.refresh());
        buttons.add(loginButton);
        buttons.add(refreshButton);
        main.add(buttons, BorderLayout.SOUTH);

        this.setLayout(new BorderLayout());
        this.add(main, BorderLayout.CENTER);
        this.refresh();
    }

    public void refresh() {
        this.students = this.manager.getStudents();
        this.listModel.clear();
        int i = 0;
        while (i < this.students.size()) {
            Student student = this.students.get(i);
            this.listModel.addElement(student.getName() + " (" + student.getId()
                    + ") | " + student.getRole());
            i = i + 1;
        }
        if (this.students.size() == 0) {
            this.listModel.addElement("No students registered.");
        }
    }

    private void login() {
        int index = this.studentList.getSelectedIndex();
        if (index < 0 || index >= this.students.size()) {
            JOptionPane.showMessageDialog(this, "Choose a student account first.",
                    "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Student chosen = this.students.get(index);
        ArrayList<String> alerts = new Notifications(this.manager).buildFor(chosen);
        String message = "Welcome, " + chosen.getName() + " (" + chosen.getRole() + ").\n\n"
                + "Notifications:\n";
        int i = 0;
        while (i < alerts.size()) {
            message = message + "- " + alerts.get(i) + "\n";
            i = i + 1;
        }
        JOptionPane.showMessageDialog(this, message, "Login", JOptionPane.INFORMATION_MESSAGE);
        if (this.onLogin != null) {
            this.onLogin.accept(chosen);
        }
    }
}
