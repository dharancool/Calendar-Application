package calendar.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/**
 * Dialog for creating a recurring event.
 */
public class CreateRecurringEventDialog extends JDialog {
  private JTextField subjectField;
  private JTextField dateField;
  private JTextField startTimeField;
  private JTextField endTimeField;
  private JTextField locationField;
  private JTextField descriptionField;
  private JCheckBox monCheck;
  private JCheckBox tueCheck;
  private JCheckBox wedCheck;
  private JCheckBox thuCheck;
  private JCheckBox friCheck;
  private JCheckBox satCheck;
  private JCheckBox sunCheck;
  private JRadioButton repeatCountRadio;
  private JRadioButton repeatUntilRadio;
  private JTextField repeatCountField;
  private JTextField repeatUntilField;
  private boolean confirmed = false;

  /**
   * Creates a new create recurring event dialog.
   *
   * @param parent the parent frame
   * @param defaultDate the default date to use
   */
  public CreateRecurringEventDialog(JFrame parent, LocalDate defaultDate) {
    super(parent, "Create Recurring Event", true);
    setupDialog(defaultDate);
  }

  private void setupDialog(LocalDate defaultDate) {
    setLayout(new BorderLayout(10, 10));
    setSize(500, 500);
    setLocationRelativeTo(getParent());


    JPanel formPanel = new JPanel(new GridLayout(10, 2, 5, 5));

    formPanel.add(new JLabel("Subject:"));
    subjectField = new JTextField(20);
    formPanel.add(subjectField);

    formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
    dateField = new JTextField(defaultDate.toString());
    formPanel.add(dateField);

    formPanel.add(new JLabel("Start Time (HH:MM):"));
    startTimeField = new JTextField("09:00");
    formPanel.add(startTimeField);

    formPanel.add(new JLabel("End Time (HH:MM):"));
    endTimeField = new JTextField("10:00");
    formPanel.add(endTimeField);

    formPanel.add(new JLabel("Location:"));
    locationField = new JTextField(20);
    formPanel.add(locationField);

    formPanel.add(new JLabel("Description:"));
    descriptionField = new JTextField(20);
    formPanel.add(descriptionField);


    formPanel.add(new JLabel("Repeat on:"));

    sunCheck = new JCheckBox("Sun");
    monCheck = new JCheckBox("Mon");
    tueCheck = new JCheckBox("Tue");
    wedCheck = new JCheckBox("Wed");
    thuCheck = new JCheckBox("Thu");
    friCheck = new JCheckBox("Fri");
    satCheck = new JCheckBox("Sat");
    JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    daysPanel.add(sunCheck);
    daysPanel.add(monCheck);
    daysPanel.add(tueCheck);
    daysPanel.add(wedCheck);
    daysPanel.add(thuCheck);
    daysPanel.add(friCheck);
    daysPanel.add(satCheck);
    formPanel.add(daysPanel);


    repeatCountRadio = new JRadioButton("Repeat");
    formPanel.add(repeatCountRadio);
    JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    repeatCountField = new JTextField("5", 5);
    countPanel.add(repeatCountField);
    countPanel.add(new JLabel("times"));
    formPanel.add(countPanel);


    repeatUntilRadio = new JRadioButton("Until");
    formPanel.add(repeatUntilRadio);
    repeatUntilField = new JTextField(defaultDate.plusMonths(1).toString(), 10);
    formPanel.add(repeatUntilField);


    ButtonGroup group = new ButtonGroup();
    group.add(repeatCountRadio);
    group.add(repeatUntilRadio);
    repeatCountRadio.setSelected(true);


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

  /**
   * Method to get events data.
   *
   * @return returns event data.
   */
  public Map<String, String> getEventData() {
    Map<String, String> data = new HashMap<>();
    data.put("subject", subjectField.getText().trim());
    data.put("date", dateField.getText().trim());
    data.put("startTime", startTimeField.getText().trim());
    data.put("endTime", endTimeField.getText().trim());
    data.put("location", locationField.getText().trim());
    data.put("description", descriptionField.getText().trim());


    StringBuilder days = new StringBuilder();
    if (sunCheck.isSelected()) {
      days.append("U");
    }
    if (monCheck.isSelected()) {
      days.append("M");
    }
    if (tueCheck.isSelected()) {
      days.append("T");
    }
    if (wedCheck.isSelected()) {
      days.append("W");
    }
    if (thuCheck.isSelected()) {
      days.append("R");
    }
    if (friCheck.isSelected()) {
      days.append("F");
    }
    if (satCheck.isSelected()) {
      days.append("S");
    }
    data.put("repeatDays", days.toString());

    if (repeatCountRadio.isSelected()) {
      data.put("repeatType", "count");
      data.put("repeatValue", repeatCountField.getText().trim());
    } else {
      data.put("repeatType", "until");
      data.put("repeatValue", repeatUntilField.getText().trim());
    }

    return data;
  }
}
