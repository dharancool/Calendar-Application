package calendar.view;

import calendar.model.Ievent;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/**
 * Dialog for editing events.
 */
public class EditEventDialog extends JDialog {
  private JComboBox<String> eventCombo;
  private JComboBox<String> propertyCombo;
  private JTextField valueField;
  private JRadioButton singleRadio;
  private JRadioButton futureRadio;
  private JRadioButton seriesRadio;
  private List<Ievent> events;
  private boolean confirmed = false;

  /**
   * Creates a new edit event dialog.
   *
   * @param parent the parent frame
   * @param events the list of events to edit
   * @param date the selected date
   */
  public EditEventDialog(JFrame parent, List<Ievent> events, LocalDate date) {
    super(parent, "Edit Events", true);
    this.events = events;
    setupDialog();
  }

  private void setupDialog() {
    setLayout(new BorderLayout(10, 10));
    setSize(450, 300);
    setLocationRelativeTo(getParent());

    // Form panel
    JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));

    formPanel.add(new JLabel("Select Event:"));
    String[] eventNames = events.stream()
        .map(e -> e.getSubject() + " - " + e.getStartDateTime().toLocalTime())
        .toArray(String[]::new);
    eventCombo = new JComboBox<>(eventNames);
    formPanel.add(eventCombo);

    formPanel.add(new JLabel("Property:"));
    String[] properties = {"subject", "start", "end", "location", "description"};
    propertyCombo = new JComboBox<>(properties);
    formPanel.add(propertyCombo);

    formPanel.add(new JLabel("New Value:"));
    valueField = new JTextField(20);
    formPanel.add(valueField);

    formPanel.add(new JLabel("Edit Scope:"));

    singleRadio = new JRadioButton("Single Event");
    futureRadio = new JRadioButton("This & Future");
    seriesRadio = new JRadioButton("All in Series");
    ButtonGroup scopeGroup = new ButtonGroup();
    scopeGroup.add(singleRadio);
    scopeGroup.add(futureRadio);
    scopeGroup.add(seriesRadio);
    singleRadio.setSelected(true);
    JPanel scopePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    scopePanel.add(singleRadio);
    scopePanel.add(futureRadio);
    scopePanel.add(seriesRadio);
    formPanel.add(scopePanel);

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

  /**
   * Method to get the edit data.
   *
   * @return returns edit data.
   */

  public Map<String, Object> getEditData() {
    Map<String, Object> data = new HashMap<>();
    data.put("event", events.get(eventCombo.getSelectedIndex()));
    data.put("property", propertyCombo.getSelectedItem());
    data.put("value", valueField.getText().trim());

    String scope = "single";
    if (futureRadio.isSelected()) {
      scope = "future";
    } else if (seriesRadio.isSelected()) {
      scope = "series";
    }
    data.put("scope", scope);

    return data;
  }
}
