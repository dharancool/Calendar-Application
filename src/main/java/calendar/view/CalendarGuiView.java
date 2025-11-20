package calendar.view;

import calendar.controller.GuiController;
import calendar.model.Ievent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * GUI view for the calendar application using Java Swing.
 * Implements a month view with interactive day selection and event management.
 * Follows MVC architecture by delegating all business logic to the controller.
 */
public class CalendarGuiView extends JFrame {
  private final GuiController controller;
  private YearMonth currentMonth;
  private LocalDate selectedDate;
  private JPanel monthViewPanel;
  private JLabel monthYearLabel;
  private JLabel activeCalendarLabel;
  private JPanel eventListPanel;
  private String activeCalendarColor;

  /**
   * Creates a new calendar GUI view.
   *
   * @param controller the controller that handles user actions
   */
  public CalendarGuiView(GuiController controller) {
    this.controller = controller;
    this.currentMonth = YearMonth.now();
    this.selectedDate = LocalDate.now();
    this.activeCalendarColor = "#3B82F6"; // Default blue

    setupFrame();
    createMenuBar();
    createMainLayout();
    updateMonthView();
    updateEventList();
  }

  /**
   * Sets up the main frame properties.
   */
  private void setupFrame() {
    setTitle("Virtual Calendar Application");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setMinimumSize(new Dimension(1000, 700));
    setLocationRelativeTo(null);
  }

  /**
   * Creates the menu bar with calendar and event operations.
   */
  private void createMenuBar() {


    // Calendar menu

    JMenuItem createCalendarItem = new JMenuItem("Create New Calendar");
    createCalendarItem.addActionListener(e -> showCreateCalendarDialog());
    JMenuItem switchCalendarItem = new JMenuItem("Switch Calendar");
    switchCalendarItem.addActionListener(e -> showSwitchCalendarDialog());
    JMenuItem editCalendarItem = new JMenuItem("Edit Calendar");
    editCalendarItem.addActionListener(e -> showEditCalendarDialog());
    JMenuItem exportItem = new JMenuItem("Export Calendar");
    exportItem.addActionListener(e -> showExportDialog());
    JMenu calendarMenu = new JMenu("Calendar");
    calendarMenu.add(createCalendarItem);
    calendarMenu.add(switchCalendarItem);
    calendarMenu.add(editCalendarItem);
    calendarMenu.addSeparator();
    calendarMenu.add(exportItem);

    // Event menu
    JMenu eventMenu = new JMenu("Event");
    JMenuItem createEventItem = new JMenuItem("Create Event");
    createEventItem.addActionListener(e -> showCreateEventDialog());
    JMenuItem createRecurringItem = new JMenuItem("Create Recurring Event");
    createRecurringItem.addActionListener(e -> showCreateRecurringEventDialog());
    eventMenu.add(createEventItem);
    eventMenu.add(createRecurringItem);
    JMenuBar menuBar = new JMenuBar();

    menuBar.add(calendarMenu);
    menuBar.add(eventMenu);
    setJMenuBar(menuBar);
  }

  /**
   * Creates the main layout with month view and event list.
   */
  private void createMainLayout() {
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Top panel with active calendar indicator
    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    activeCalendarLabel = new JLabel("Active Calendar: None");
    activeCalendarLabel.setFont(new Font("Arial", Font.BOLD, 14));
    topPanel.add(activeCalendarLabel);

    // Navigation panel


    // Month view (calendar grid)
    monthViewPanel = new JPanel(new GridLayout(7, 7, 5, 5));
    monthViewPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Right panel for events
    JPanel rightPanel = new JPanel(new BorderLayout());
    rightPanel.setPreferredSize(new Dimension(300, 0));
    rightPanel.setBorder(BorderFactory.createTitledBorder("Events on Selected Day"));

    eventListPanel = new JPanel();
    eventListPanel.setLayout(new BoxLayout(eventListPanel, BoxLayout.Y_AXIS));
    JScrollPane eventScrollPane = new JScrollPane(eventListPanel);
    rightPanel.add(eventScrollPane, BorderLayout.CENTER);

    JPanel eventButtonPanel = new JPanel(new FlowLayout());
    JButton addEventButton = new JButton("Add Event");
    addEventButton.addActionListener(e -> showCreateEventDialog());
    JButton editEventButton = new JButton("Edit Events");
    editEventButton.addActionListener(e -> showEditEventsDialog());
    eventButtonPanel.add(addEventButton);
    eventButtonPanel.add(editEventButton);

    rightPanel.add(eventButtonPanel, BorderLayout.SOUTH);

    // CENTER container that holds navigation + month grid
    JPanel centerPanel = new JPanel(new BorderLayout());
    JPanel navigationPanel = createNavigationPanel();
    centerPanel.add(navigationPanel, BorderLayout.NORTH);
    centerPanel.add(monthViewPanel, BorderLayout.CENTER);

    // Assemble everything
    mainPanel.add(topPanel, BorderLayout.NORTH);
    mainPanel.add(centerPanel, BorderLayout.CENTER);
    mainPanel.add(rightPanel, BorderLayout.EAST);

    add(mainPanel);
  }


  /**
   * Creates the navigation panel for month traversal.
   */
  private JPanel createNavigationPanel() {


    JButton prevButton = new JButton("<< Previous");
    prevButton.addActionListener(e -> {
      currentMonth = currentMonth.minusMonths(1);
      updateMonthView();
    });

    monthYearLabel = new JLabel();
    monthYearLabel.setFont(new Font("Arial", Font.BOLD, 18));
    monthYearLabel.setHorizontalAlignment(SwingConstants.CENTER);

    JButton nextButton = new JButton("Next >>");
    nextButton.addActionListener(e -> {
      currentMonth = currentMonth.plusMonths(1);
      updateMonthView();
    });

    JButton todayButton = new JButton("Today");
    todayButton.addActionListener(e -> {
      currentMonth = YearMonth.now();
      selectedDate = LocalDate.now();
      updateMonthView();
      updateEventList();
    });
    JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

    navPanel.add(prevButton);
    navPanel.add(monthYearLabel);
    navPanel.add(nextButton);
    navPanel.add(todayButton);

    return navPanel;
  }

  /**
   * Updates the month view calendar grid.
   */
  public void updateMonthView() {
    monthViewPanel.removeAll();

    // Update month/year label
    String monthName = currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    monthYearLabel.setText(monthName + " " + currentMonth.getYear());

    // Add day headers
    String[] dayHeaders = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    for (String day : dayHeaders) {
      JLabel label = new JLabel(day, SwingConstants.CENTER);
      label.setFont(new Font("Arial", Font.BOLD, 12));
      label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
      monthViewPanel.add(label);
    }

    // Get first day of month and number of days
    LocalDate firstOfMonth = currentMonth.atDay(1);
    int daysInMonth = currentMonth.lengthOfMonth();
    int dayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7; // Convert to 0=Sunday

    // Add empty cells for days before month starts
    for (int i = 0; i < dayOfWeek; i++) {
      JPanel emptyPanel = new JPanel();
      emptyPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
      monthViewPanel.add(emptyPanel);
    }

    // Add day cells
    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = currentMonth.atDay(day);
      JPanel dayPanel = createDayPanel(date);
      monthViewPanel.add(dayPanel);
    }

    monthViewPanel.revalidate();
    monthViewPanel.repaint();
  }

  /**
   * Creates a panel for a single day in the month view.
   */
  private JPanel createDayPanel(LocalDate date) {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

    // Highlight selected date
    if (date.equals(selectedDate)) {
      panel.setBackground(new Color(220, 240, 255));
      panel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
    } else if (date.equals(LocalDate.now())) {
      panel.setBackground(new Color(255, 255, 220));
    } else {
      panel.setBackground(Color.WHITE);
    }

    // Day number label
    JLabel dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()));
    dayLabel.setHorizontalAlignment(SwingConstants.CENTER);
    dayLabel.setFont(new Font("Arial", Font.PLAIN, 14));
    panel.add(dayLabel, BorderLayout.NORTH);

    // Event indicator
    int eventCount = controller.getEventCountForDate(date);
    if (eventCount > 0) {
      JLabel eventLabel = new JLabel(eventCount + " event(s)", SwingConstants.CENTER);
      eventLabel.setFont(new Font("Arial", Font.PLAIN, 10));
      eventLabel.setForeground(Color.BLUE);
      panel.add(eventLabel, BorderLayout.CENTER);
    }

    // Make clickable
    panel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        selectedDate = date;
        updateMonthView();
        updateEventList();
      }

      @Override
      public void mouseEntered(MouseEvent e) {
        if (!date.equals(selectedDate)) {
          panel.setBackground(new Color(240, 240, 240));
        }
      }

      @Override
      public void mouseExited(MouseEvent e) {
        if (!date.equals(selectedDate)) {
          if (date.equals(LocalDate.now())) {
            panel.setBackground(new Color(255, 255, 220));
          } else {
            panel.setBackground(Color.WHITE);
          }
        }
      }
    });

    return panel;
  }

  /**
   * Updates the event list for the selected date.
   */
  public void updateEventList() {
    eventListPanel.removeAll();

    if (selectedDate == null) {
      eventListPanel.add(new JLabel("No date selected"));
    } else {
      List<Ievent> events = controller.getEventsForDate(selectedDate);

      if (events.isEmpty()) {
        eventListPanel.add(new JLabel("No events on this day"));
      } else {
        for (Ievent event : events) {
          JPanel eventPanel = createEventPanel(event);
          eventListPanel.add(eventPanel);
          eventListPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
      }
    }

    eventListPanel.revalidate();
    eventListPanel.repaint();
  }

  /**
   * Creates a panel displaying event information.
   */
  private JPanel createEventPanel(Ievent event) {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Color.GRAY),
        BorderFactory.createEmptyBorder(5, 5, 5, 5)));
    panel.setBackground(Color.WHITE);

    JLabel subjectLabel = new JLabel(event.getSubject());
    subjectLabel.setFont(new Font("Arial", Font.BOLD, 12));
    subjectLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    String timeStr = event.getStartDateTime().toLocalTime().toString();
    if (event.getEndDateTime() != null) {
      timeStr += " - " + event.getEndDateTime().toLocalTime().toString();
    }
    JLabel timeLabel = new JLabel(timeStr);
    timeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
    timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    panel.add(subjectLabel);
    panel.add(timeLabel);

    if (event.getLocation() != null && !event.getLocation().isEmpty()) {
      JLabel locationLabel = new JLabel("Location: " + event.getLocation());
      locationLabel.setFont(new Font("Arial", Font.PLAIN, 10));
      locationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
      panel.add(locationLabel);
    }

    return panel;
  }

  /**
   * Updates the active calendar display.
   */
  public void updateActiveCalendarDisplay(String calendarName, String timezone) {
    if (calendarName == null) {
      activeCalendarLabel.setText("Active Calendar: None (using default)");
    } else {
      activeCalendarLabel.setText("Active Calendar: " + calendarName + " (" + timezone + ")");
    }
    updateMonthView();
    updateEventList();
  }

  /**
   * Shows create calendar dialog.
   */
  private void showCreateCalendarDialog() {
    CreateCalendarDialog dialog = new CreateCalendarDialog(this);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      String name = dialog.getCalendarName();
      String timezone = dialog.getTimezone();
      controller.handleCreateCalendar(name, timezone);
    }
  }

  /**
   * Shows switch calendar dialog.
   */
  private void showSwitchCalendarDialog() {
    List<String> calendars = controller.getAvailableCalendars();
    if (calendars.isEmpty()) {
      showError("No calendars available. Create one first.");
      return;
    }

    String selected = (String) JOptionPane.showInputDialog(
        this,
        "Select a calendar:",
        "Switch Calendar",
        JOptionPane.QUESTION_MESSAGE,
        null,
        calendars.toArray(),
        calendars.get(0));

    if (selected != null) {
      controller.handleSwitchCalendar(selected);
    }
  }

  /**
   * Shows edit calendar dialog.
   */
  private void showEditCalendarDialog() {
    String activeCalendar = controller.getActiveCalendarName();
    if (activeCalendar == null) {
      showError("No active calendar selected.");
      return;
    }

    EditCalendarDialog dialog = new EditCalendarDialog(this, activeCalendar);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      String property = dialog.getProperty();
      String value = dialog.getValue();
      controller.handleEditCalendar(activeCalendar, property, value);
    }
  }

  /**
   * Shows create event dialog.
   */
  private void showCreateEventDialog() {
    if (!controller.hasActiveCalendar()) {
      showError("Please select or create a calendar first.");
      return;
    }

    CreateEventDialog dialog = new CreateEventDialog(this, selectedDate);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      controller.handleCreateEvent(dialog.getEventData());
    }
  }

  /**
   * Shows create recurring event dialog.
   */
  private void showCreateRecurringEventDialog() {
    if (!controller.hasActiveCalendar()) {
      showError("Please select or create a calendar first.");
      return;
    }

    CreateRecurringEventDialog dialog = new CreateRecurringEventDialog(this, selectedDate);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      controller.handleCreateRecurringEvent(dialog.getEventData());
    }
  }

  /**
   * Shows edit events dialog.
   */
  private void showEditEventsDialog() {
    if (!controller.hasActiveCalendar()) {
      showError("Please select or create a calendar first.");
      return;
    }

    List<Ievent> events = controller.getEventsForDate(selectedDate);
    if (events.isEmpty()) {
      showError("No events on selected date.");
      return;
    }

    EditEventDialog dialog = new EditEventDialog(this, events, selectedDate);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      controller.handleEditEvent(dialog.getEditData());
    }
  }

  /**
   * Shows export dialog.
   */
  private void showExportDialog() {
    if (!controller.hasActiveCalendar()) {
      showError("Please select or create a calendar first.");
      return;
    }

    String[] options = {"CSV Format", "iCal Format"};
    int choice = JOptionPane.showOptionDialog(
        this,
        "Select export format:",
        "Export Calendar",
        JOptionPane.DEFAULT_OPTION,
        JOptionPane.QUESTION_MESSAGE,
        null,
        options,
        options[0]);

    if (choice != -1) {
      String filename = JOptionPane.showInputDialog(this, "Enter filename:");
      if (filename != null && !filename.trim().isEmpty()) {
        String format = (choice == 0) ? "csv" : "ical";
        controller.handleExport(filename, format);
      }
    }
  }

  /**
   * Shows success message.
   */
  public void showMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Success",
        JOptionPane.INFORMATION_MESSAGE);
  }

  /**
   * Shows error message.
   */
  public void showError(String error) {
    JOptionPane.showMessageDialog(this, error, "Error",
        JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Displays the GUI.
   */
  public void display() {
    SwingUtilities.invokeLater(() -> {
      setVisible(true);
    });
  }
}
