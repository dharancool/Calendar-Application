package calendar.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog for editing calendar properties.
 */
public class EditCalendarDialog extends JDialog {
  private JComboBox<String> propertyCombo;
  private JTextField valueField;
  private boolean confirmed = false;

  /**
   * Creates a new edit calendar dialog.
   *
   * @param parent the parent frame
   * @param currentName the current calendar name
   */
  public EditCalendarDialog(JFrame parent, String currentName) {
    super(parent, "Edit Calendar: " + currentName, true);
    setupDialog();
  }

  private void setupDialog() {
    setLayout(new BorderLayout(10, 10));
    setSize(400, 180);
    setLocationRelativeTo(getParent());

    // Form panel
    JPanel formPanel = new JPanel(new GridLayout(2, 2, 5, 5));

    formPanel.add(new JLabel("Property:"));
    String[] properties = {"name", "timezone"};
    propertyCombo = new JComboBox<>(properties);
    formPanel.add(propertyCombo);

    formPanel.add(new JLabel("New Value:"));
    valueField = new JTextField(20);
    formPanel.add(valueField);

    // Button panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton saveButton = new JButton("Save");
    saveButton.addActionListener(e -> {
      confirmed = true;
      dispose();
    });
    JButton cancelButton = new JButton("Cancel");
    cancelButton.addActionListener(e -> dispose());

    buttonPanel.add(saveButton);
    buttonPanel.add(cancelButton);

    add(formPanel, BorderLayout.CENTER);
    add(buttonPanel, BorderLayout.SOUTH);
  }

  public boolean isConfirmed() {
    return confirmed;
  }

  public String getProperty() {
    return (String) propertyCombo.getSelectedItem();
  }

  public String getValue() {
    return valueField.getText().trim();
  }
}
