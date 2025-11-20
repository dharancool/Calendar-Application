package calendar.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.ZoneId;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog for creating a new calendar.
 */
public class CreateCalendarDialog extends JDialog {
  private JTextField nameField;
  private JComboBox<String> timezoneCombo;
  private boolean confirmed = false;

  /**
   * Creates a new create calendar dialog.
   *
   * @param parent the parent frame
   */
  public CreateCalendarDialog(JFrame parent) {
    super(parent, "Create New Calendar", true);
    setupDialog();
  }

  private void setupDialog() {
    setLayout(new BorderLayout(10, 10));
    setSize(400, 200);
    setLocationRelativeTo(getParent());

    // Form panel
    JPanel formPanel = new JPanel(new GridLayout(2, 2, 5, 5));

    formPanel.add(new JLabel("Calendar Name:"));
    nameField = new JTextField(20);
    formPanel.add(nameField);

    formPanel.add(new JLabel("Timezone:"));
    String[] commonTimezones = {
        "America/New_York",
        "America/Chicago",
        "America/Denver",
        "America/Los_Angeles",
        "America/Phoenix",
        "Europe/London",
        "Europe/Paris",
        "Asia/Tokyo",
        "Asia/Shanghai",
        "Australia/Sydney"
    };
    timezoneCombo = new JComboBox<>(commonTimezones);
    timezoneCombo.setEditable(true);
    formPanel.add(timezoneCombo);

    // Button panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton createButton = new JButton("Create");
    createButton.addActionListener(e -> {
      confirmed = true;
      dispose();
    });
    JButton cancelButton = new JButton("Cancel");
    cancelButton.addActionListener(e -> dispose());

    buttonPanel.add(createButton);
    buttonPanel.add(cancelButton);

    add(formPanel, BorderLayout.CENTER);
    add(buttonPanel, BorderLayout.SOUTH);
  }

  public boolean isConfirmed() {
    return confirmed;
  }

  public String getCalendarName() {
    return nameField.getText().trim();
  }

  public String getTimezone() {
    return (String) timezoneCombo.getSelectedItem();
  }
}
