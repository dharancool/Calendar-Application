package calendar.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog for creating a new event.
 */
public class CreateEventDialog extends JDialog {
  private JTextField subjectField;
  private JTextField dateField;
  private JTextField startTimeField;
  private JTextField endTimeField;
  private JTextField locationField;
  private JTextField descriptionField;
  private JCheckBox allDayCheckBox;
  private boolean confirmed = false;

  /**
   * Creates a new create event dialog.
   *
   * @param parent the parent frame
   * @param defaultDate the default date to use
   */
  public CreateEventDialog(JFrame parent, LocalDate defaultDate) {
    super(parent, "Create Event", true);
    setupDialog(defaultDate);
  }

  private void setupDialog(LocalDate defaultDate) {
    setLayout(new BorderLayout(10, 10));
    setSize(450, 350);
    setLocationRelativeTo(getParent());

    // Form panel
    JPanel formPanel = new JPanel(new GridLayout(7, 2, 5, 5));

    formPanel.add(new JLabel("Subject:"));
    subjectField = new JTextField(20);
    formPanel.add(subjectField);

    formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
    dateField = new JTextField(defaultDate.toString());
    formPanel.add(dateField);

    formPanel.add(new JLabel("Start Time (HH:MM):"));
    startTimeField = new JTextField("09:00");
    formPanel.add(startTimeField);

    formPanel.add(new JLabel("End Time (HH:MM):"));
    endTimeField = new JTextField("10:00");
    formPanel.add(endTimeField);

    formPanel.add(new JLabel("All Day Event:"));
    allDayCheckBox = new JCheckBox();
    allDayCheckBox.addActionListener(e -> {
      boolean allDay = allDayCheckBox.isSelected();
      startTimeField.setEnabled(!allDay);
      endTimeField.setEnabled(!allDay);
      if (allDay) {
        startTimeField.setText("08:00");
        endTimeField.setText("17:00");
      }
    });
    formPanel.add(allDayCheckBox);

    formPanel.add(new JLabel("Location:"));
    locationField = new JTextField(20);
    formPanel.add(locationField);

    formPanel.add(new JLabel("Description:"));
    descriptionField = new JTextField(20);
    formPanel.add(descriptionField);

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


  /**
   * Method to getEventsData.
   *
   * @return returns event Data.
   */


  public Map<String, String> getEventData() {
    Map<String, String> data = new HashMap<>();
    data.put("subject", subjectField.getText().trim());
    data.put("date", dateField.getText().trim());
    data.put("startTime", startTimeField.getText().trim());
    data.put("endTime", endTimeField.getText().trim());
    data.put("location", locationField.getText().trim());
    data.put("description", descriptionField.getText().trim());
    data.put("allDay", String.valueOf(allDayCheckBox.isSelected()));
    return data;
  }
}
