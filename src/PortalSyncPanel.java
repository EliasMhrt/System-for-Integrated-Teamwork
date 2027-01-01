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

public class PortalSyncPanel extends JPanel {

    private PortalSync portal;
    private Student currentUser;
    private Runnable onChanged;
    private DefaultListModel<String> listModel;
    private JLabel summaryLabel;

    public PortalSyncPanel(PortalSync portal, Student currentUser, Runnable onChanged) {
        this.portal = portal;
        this.currentUser = currentUser;
        this.onChanged = onChanged;
        this.listModel = new DefaultListModel<String>();
        this.summaryLabel = new JLabel(" ");

        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("SIT portal sync (file-based import)"), BorderLayout.WEST);
        JButton syncButton = new JButton("Sync now");
        syncButton.addActionListener(e -> this.syncNow());
        top.add(syncButton, BorderLayout.EAST);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(this.summaryLabel);

        this.setLayout(new BorderLayout(8, 8));
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        this.add(top, BorderLayout.NORTH);
        this.add(new JScrollPane(new JList<String>(this.listModel)), BorderLayout.CENTER);
        this.add(bottom, BorderLayout.SOUTH);
        this.refresh();
    }

    public void refresh() {
        this.listModel.clear();
        ArrayList<String> pending = this.portal.getPendingMessages();
        int i = 0;
        while (i < pending.size()) {
            this.listModel.addElement(pending.get(i));
            i = i + 1;
        }
        if (pending.size() == 0) {
            this.listModel.addElement("No pending milestones waiting for a project.");
        }
        this.summaryLabel.setText("Pending milestones: " + this.portal.getPendingMilestoneCount()
                + " | Last sync: " + this.portal.getStudentsAdded() + " student(s), "
                + this.portal.getMilestonesAdded() + " milestone(s)");
    }

    private void syncNow() {
        if (this.currentUser.canManage() == false) {
            JOptionPane.showMessageDialog(this, "Only a Team Lead or Coordinator can sync.",
                    "Portal sync", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean worked = this.portal.sync();
        int applied = this.portal.applyPendingMilestones();
        this.refresh();
        if (this.onChanged != null) {
            this.onChanged.run();
        }
        if (worked) {
            JOptionPane.showMessageDialog(this,
                    "Students imported: " + this.portal.getStudentsAdded()
                            + "\nMilestones imported: " + this.portal.getMilestonesAdded()
                            + "\nPending milestones: " + this.portal.getPendingMilestoneCount()
                            + "\nApplied after project creation: " + applied,
                    "Portal sync", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Portal sync failed.",
                    "Portal sync", JOptionPane.ERROR_MESSAGE);
        }
    }
}
