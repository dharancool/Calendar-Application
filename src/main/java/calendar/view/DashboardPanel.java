package calendar.view;

import calendar.controller.GuiController;
import calendar.model.DashboardAnalytics;
import calendar.model.Icalendar;
import calendar.model.Ievent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Panel for displaying calendar analytics dashboard in the GUI.
 * Shows metrics like total events, events by subject/weekday, average per day,
 * busiest/least busy days, and online event percentage.
 * Follows MVC by delegating business logic to the model.
 */
public class DashboardPanel extends JPanel {
  private final GuiController controller;
  private final JTextField startDateField;
  private final JTextField endDateField;
  private final JPanel metricsPanel;

  private static final Color BACKGROUND_COLOR = new Color(255, 255, 255);
  private static final Color BORDER_COLOR = new Color(200, 200, 200);
  private static final Color TEXT_PRIMARY = new Color(0, 0, 0);
  private static final Color TEXT_SECONDARY = new Color(100, 100, 100);
  private static final Color PRIMARY_COLOR = new Color(0, 0, 0);

  /**
   * Creates a new dashboard panel.
   *
   * @param controller the GUI controller
   */
  public DashboardPanel(GuiController controller) {
    this.controller = controller;
    setLayout(new BorderLayout(15, 15));
    setBackground(BACKGROUND_COLOR);
    setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    // Top panel with date range selection
    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
    topPanel.setBackground(BACKGROUND_COLOR);

    JLabel titleLabel = new JLabel("Calendar Analytics Dashboard");
    titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
    titleLabel.setForeground(TEXT_PRIMARY);
    topPanel.add(titleLabel);

    add(topPanel, BorderLayout.NORTH);

    // Center panel with date inputs and generate button
    JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    inputPanel.setBackground(BACKGROUND_COLOR);
    inputPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)));

    JLabel fromLabel = new JLabel("From:");
    fromLabel.setFont(new Font("Arial", Font.PLAIN, 12));
    fromLabel.setForeground(TEXT_PRIMARY);

    startDateField = new JTextField(LocalDate.now().minusMonths(1).toString(), 12);
    startDateField.setFont(new Font("Arial", Font.PLAIN, 12));

    JLabel toLabel = new JLabel("To:");
    toLabel.setFont(new Font("Arial", Font.PLAIN, 12));
    toLabel.setForeground(TEXT_PRIMARY);

    endDateField = new JTextField(LocalDate.now().toString(), 12);
    endDateField.setFont(new Font("Arial", Font.PLAIN, 12));

    JButton generateButton = createStyledButton("Generate Dashboard");
    generateButton.addActionListener(e -> generateDashboard());

    inputPanel.add(fromLabel);
    inputPanel.add(startDateField);
    inputPanel.add(toLabel);
    inputPanel.add(endDateField);
    inputPanel.add(generateButton);

    JPanel centerWrapper = new JPanel(new BorderLayout());
    centerWrapper.setBackground(BACKGROUND_COLOR);
    centerWrapper.add(inputPanel, BorderLayout.NORTH);

    // Metrics panel for displaying results
    metricsPanel = new JPanel();
    metricsPanel.setLayout(new BoxLayout(metricsPanel, BoxLayout.Y_AXIS));
    metricsPanel.setBackground(BACKGROUND_COLOR);

    JScrollPane scrollPane = new JScrollPane(metricsPanel);
    scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    scrollPane.setBackground(BACKGROUND_COLOR);
    centerWrapper.add(scrollPane, BorderLayout.CENTER);

    add(centerWrapper, BorderLayout.CENTER);

    // Show initial message
    showWelcomeMessage();
  }

  /**
   * Creates a styled button with consistent appearance.
   */
  private JButton createStyledButton(String text) {
    JButton button = new JButton(text);
    button.setBackground(Color.WHITE);
    button.setForeground(Color.BLACK);
    button.setFocusPainted(false);
    button.setBorderPainted(true);
    button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
    button.setFont(new Font("Arial", Font.BOLD, 12));
    button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    button.setPreferredSize(new Dimension(170, 35));
    button.setOpaque(true);
    return button;
  }

  /**
   * Shows welcome message before dashboard is generated.
   */
  private void showWelcomeMessage() {
    metricsPanel.removeAll();
    JLabel welcomeLabel = new JLabel("Select a date range and click Generate Dashboard");
    welcomeLabel.setFont(new Font("Arial", Font.ITALIC, 14));
    welcomeLabel.setForeground(TEXT_SECONDARY);
    welcomeLabel.setAlignmentX(LEFT_ALIGNMENT);
    metricsPanel.add(Box.createVerticalStrut(20));
    metricsPanel.add(welcomeLabel);
    metricsPanel.revalidate();
    metricsPanel.repaint();
  }

  /**
   * Generates and displays the dashboard analytics.
   */
  private void generateDashboard() {
    try {
      if (!controller.hasActiveCalendar()) {
        showError("Please select or create a calendar first.");
        return;
      }

      LocalDate startDate = LocalDate.parse(startDateField.getText().trim());
      LocalDate endDate = LocalDate.parse(endDateField.getText().trim());

      if (startDate.isAfter(endDate)) {
        showError("Start date must be before or equal to end date.");
        return;
      }

      Icalendar calendar = controller.getActiveCalendar();
      List<Ievent> allEvents = calendar.getAllEvents();
      DashboardAnalytics analytics = new DashboardAnalytics(allEvents, startDate, endDate);

      displayAnalytics(analytics, startDate, endDate);
    } catch (Exception e) {
      showError("Error generating dashboard: " + e.getMessage());
    }
  }

  /**
   * Displays the analytics metrics in the panel.
   */
  private void displayAnalytics(DashboardAnalytics analytics,
                                LocalDate startDate, LocalDate endDate) {
    metricsPanel.removeAll();
    metricsPanel.add(Box.createVerticalStrut(10));

    // Date range header
    addHeaderLabel("Analytics for " + startDate + " to " + endDate);
    metricsPanel.add(Box.createVerticalStrut(15));

    // Total events
    addMetricSection("Total Events", String.valueOf(analytics.getTotalEvents()));

    // Average events per day
    addMetricSection("Average Events per Day",
        String.format("%.2f", analytics.getAverageEventsPerDay()));

    // Busiest and least busy days
    Map<String, String> busiestDay = analytics.getBusiestDay();
    if (busiestDay != null) {
      addMetricSection("Busiest Day",
          busiestDay.get("date") + " (" + busiestDay.get("count") + " events)");
    } else {
      addMetricSection("Busiest Day", "N/A (no events)");
    }

    Map<String, String> leastBusyDay = analytics.getLeastBusyDay();
    if (leastBusyDay != null) {
      addMetricSection("Least Busy Day",
          leastBusyDay.get("date") + " (" + leastBusyDay.get("count") + " events)");
    } else {
      addMetricSection("Least Busy Day", "N/A (no events)");
    }

    // Online events percentage
    Map<String, Double> onlinePercentage = analytics.getOnlineEventPercentage();
    addMetricSection("Online Events",
        String.format("%.2f%%", onlinePercentage.get("online")));
    addMetricSection("Not Online Events",
        String.format("%.2f%%", onlinePercentage.get("notOnline")));

    // Events by subject
    addGroupedMetricSection("Events by Subject", analytics.getEventsBySubject());

    // Events by weekday
    addGroupedMetricSection("Events by Weekday", analytics.getEventsByWeekday());

    // Events by week
    addGroupedMetricSection("Events by Week", analytics.getEventsByWeek());

    // Events by month
    addGroupedMetricSection("Events by Month", analytics.getEventsByMonth());

    metricsPanel.revalidate();
    metricsPanel.repaint();
  }

  /**
   * Adds a header label to the metrics panel.
   */
  private void addHeaderLabel(String text) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("Arial", Font.BOLD, 16));
    label.setForeground(TEXT_PRIMARY);
    label.setAlignmentX(LEFT_ALIGNMENT);
    metricsPanel.add(label);
  }

  /**
   * Adds a single metric section with label and value.
   */
  private void addMetricSection(String label, String value) {
    JPanel sectionPanel = new JPanel(new GridLayout(1, 2, 10, 5));
    sectionPanel.setBackground(BACKGROUND_COLOR);
    sectionPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)));
    sectionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
    sectionPanel.setAlignmentX(LEFT_ALIGNMENT);

    JLabel labelComponent = new JLabel(label + ":");
    labelComponent.setFont(new Font("Arial", Font.BOLD, 12));
    labelComponent.setForeground(TEXT_PRIMARY);

    JLabel valueComponent = new JLabel(value);
    valueComponent.setFont(new Font("Arial", Font.PLAIN, 12));
    valueComponent.setForeground(TEXT_SECONDARY);
    valueComponent.setHorizontalAlignment(SwingConstants.RIGHT);

    sectionPanel.add(labelComponent);
    sectionPanel.add(valueComponent);

    metricsPanel.add(sectionPanel);
    metricsPanel.add(Box.createVerticalStrut(8));
  }

  /**
   * Adds a grouped metric section (e.g., events by subject).
   */
  private void addGroupedMetricSection(String title, Map<String, Integer> data) {
    JPanel sectionPanel = new JPanel();
    sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.Y_AXIS));
    sectionPanel.setBackground(BACKGROUND_COLOR);
    sectionPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)));
    sectionPanel.setAlignmentX(LEFT_ALIGNMENT);

    JLabel titleLabel = new JLabel(title + ":");
    titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
    titleLabel.setForeground(TEXT_PRIMARY);
    titleLabel.setAlignmentX(LEFT_ALIGNMENT);
    sectionPanel.add(titleLabel);
    sectionPanel.add(Box.createVerticalStrut(8));

    if (data.isEmpty()) {
      JLabel noDataLabel = new JLabel("  No data");
      noDataLabel.setFont(new Font("Arial", Font.ITALIC, 11));
      noDataLabel.setForeground(TEXT_SECONDARY);
      noDataLabel.setAlignmentX(LEFT_ALIGNMENT);
      sectionPanel.add(noDataLabel);
    } else {
      for (Map.Entry<String, Integer> entry : data.entrySet()) {
        JLabel itemLabel = new JLabel("  • " + entry.getKey() + ": " + entry.getValue());
        itemLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        itemLabel.setForeground(TEXT_SECONDARY);
        itemLabel.setAlignmentX(LEFT_ALIGNMENT);
        sectionPanel.add(itemLabel);
        sectionPanel.add(Box.createVerticalStrut(3));
      }
    }

    metricsPanel.add(sectionPanel);
    metricsPanel.add(Box.createVerticalStrut(8));
  }

  /**
   * Shows an error message in the metrics panel.
   */
  private void showError(String message) {
    metricsPanel.removeAll();
    JLabel errorLabel = new JLabel("Error: " + message);
    errorLabel.setFont(new Font("Arial", Font.BOLD, 12));
    errorLabel.setForeground(new Color(200, 0, 0));
    errorLabel.setAlignmentX(LEFT_ALIGNMENT);
    metricsPanel.add(Box.createVerticalStrut(20));
    metricsPanel.add(errorLabel);
    metricsPanel.revalidate();
    metricsPanel.repaint();
  }

  /**
   * Refreshes the dashboard with current data.
   */
  public void refresh() {
    if (!startDateField.getText().isEmpty() && !endDateField.getText().isEmpty()) {
      generateDashboard();
    }
  }
}
