import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public class NotificationsPanel extends JPanel {

    private SystemManager manager;
    private Student currentUser;
    private Runnable onChanged;
    private DefaultListModel<String> listModel;
    private JList<String> alertList;
    private JSpinner daysSpinner;
    private JLabel statusLabel;

    public NotificationsPanel(SystemManager manager, Student currentUser, Runnable onChanged) {
        this.manager = manager;
        this.currentUser = currentUser;
        this.onChanged = onChanged;
        this.listModel = new DefaultListModel<String>();
        this.alertList = new JList<String>(this.listModel);
        this.daysSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 30, 1));
        this.statusLabel = new JLabel(" ");

        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("Deadline alerts for " + currentUser.getName()), BorderLayout.WEST);
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> this.refresh());
        top.add(refreshButton, BorderLayout.EAST);

        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT));
        settings.add(new JLabel("Notify me"));
        settings.add(this.daysSpinner);
        settings.add(new JLabel("day(s) before a deadline"));
        JButton toggleButton = new JButton("Toggle notifications");
        toggleButton.addActionListener(e -> this.toggle());
        JButton saveSettingsButton = new JButton("Save settings");
        saveSettingsButton.addActionListener(e -> this.saveSettings());
        settings.add(toggleButton);
        settings.add(saveSettingsButton);
        settings.add(this.statusLabel);

        this.setLayout(new BorderLayout(8, 8));
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        this.add(top, BorderLayout.NORTH);
        this.add(new JScrollPane(this.alertList), BorderLayout.CENTER);
        this.add(settings, BorderLayout.SOUTH);
        this.refresh();
    }

    public void refresh() {
        this.listModel.clear();
        ArrayList<String> messages = new Notifications(this.manager).buildFor(this.currentUser);
        int i = 0;
        while (i < messages.size()) {
            this.listModel.addElement(messages.get(i));
            i = i + 1;
        }
        this.daysSpinner.setValue(this.currentUser.getNotifyDays());
        this.statusLabel.setText(this.currentUser.getNotifyEnabled()
                ? "Notifications: ON" : "Notifications: OFF");
    }

    private void toggle() {
        this.currentUser.setNotifyEnabled(this.currentUser.getNotifyEnabled() == false);
        this.manager.saveToFile();
        this.refresh();
        if (this.onChanged != null) {
            this.onChanged.run();
        }
    }

    private void saveSettings() {
        this.currentUser.setNotifyDays((Integer) this.daysSpinner.getValue());
        this.manager.saveToFile();
        this.statusLabel.setText("Settings saved.");
        if (this.onChanged != null) {
            this.onChanged.run();
        }
    }
}
