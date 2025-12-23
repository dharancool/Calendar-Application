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
import javax.swing.JTabbedPane;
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
  private DashboardPanel dashboardPanel; // Added dashboard panel


  private static final Color PRIMARY_COLOR = new Color(0, 0, 0);
  private static final Color SECONDARY_COLOR = new Color(80, 80, 80);
  private static final Color BACKGROUND_COLOR = new Color(255, 255, 255);
  private static final Color SELECTED_COLOR = new Color(200, 220, 255);
  private static final Color TODAY_COLOR = new Color(255, 255, 200);
  private static final Color HOVER_COLOR = new Color(240, 240, 240);
  private static final Color BORDER_COLOR = new Color(200, 200, 200);
  private static final Color TEXT_PRIMARY = new Color(0, 0, 0);
  private static final Color TEXT_SECONDARY = new Color(100, 100, 100);

  /**
   * Creates a new calendar GUI view.
   *
   * @param controller the controller that handles user actions
   */
  public CalendarGuiView(GuiController controller) {
    this.controller = controller;
    this.currentMonth = YearMonth.now();
    this.selectedDate = LocalDate.now();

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
    setMinimumSize(new Dimension(1100, 750));
    setLocationRelativeTo(null);
    getContentPane().setBackground(BACKGROUND_COLOR);
  }

  /**
   * Creates the menu bar with calendar and event operations.
   */
  private void createMenuBar() {
    JMenuBar menuBar = new JMenuBar();
    menuBar.setBackground(Color.WHITE);
    menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

    // Calendar Menu
    JMenu calendarMenu = new JMenu("Calendar");
    calendarMenu.setForeground(TEXT_PRIMARY);

    JMenuItem createCalendarItem = new JMenuItem("Create New Calendar");
    createCalendarItem.addActionListener(e -> showCreateCalendarDialog());

    JMenuItem switchCalendarItem = new JMenuItem("Switch Calendar");
    switchCalendarItem.addActionListener(e -> showSwitchCalendarDialog());

    JMenuItem editCalendarItem = new JMenuItem("Edit Calendar");
    editCalendarItem.addActionListener(e -> showEditCalendarDialog());

    JMenuItem exportItem = new JMenuItem("Export Calendar");
    exportItem.addActionListener(e -> showExportDialog());

    calendarMenu.add(createCalendarItem);
    calendarMenu.add(switchCalendarItem);
    calendarMenu.add(editCalendarItem);
    calendarMenu.addSeparator();
    calendarMenu.add(exportItem);

    // Event Menu
    JMenu eventMenu = new JMenu("Event");
    eventMenu.setForeground(TEXT_PRIMARY);

    JMenuItem createEventItem = new JMenuItem("Create Event");
    createEventItem.addActionListener(e -> showCreateEventDialog());

    JMenuItem createRecurringItem = new JMenuItem("Create Recurring Event");
    createRecurringItem.addActionListener(e -> showCreateRecurringEventDialog());

    eventMenu.add(createEventItem);
    eventMenu.add(createRecurringItem);

    menuBar.add(calendarMenu);
    menuBar.add(eventMenu);
    setJMenuBar(menuBar);
  }

  /**
   * Creates the main layout with month view and event list.
   */
  private void createMainLayout() {
    JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    mainPanel.setBackground(BACKGROUND_COLOR);

    // Top Panel with active calendar info
    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    topPanel.setBackground(BACKGROUND_COLOR);
    activeCalendarLabel = new JLabel("Active Calendar: None");
    activeCalendarLabel.setFont(new Font("Arial", Font.BOLD, 14));
    activeCalendarLabel.setForeground(TEXT_PRIMARY);
    topPanel.add(activeCalendarLabel);

    mainPanel.add(topPanel, BorderLayout.NORTH);

    JTabbedPane tabbedPane = new JTabbedPane();
    tabbedPane.setFont(new Font("Arial", Font.PLAIN, 12));

    // Calendar Tab
    JPanel calendarTab = createCalendarTab();
    tabbedPane.addTab("Calendar", calendarTab);

    // Dashboard Tab
    dashboardPanel = new DashboardPanel(controller);
    tabbedPane.addTab("Dashboard", dashboardPanel);

    mainPanel.add(tabbedPane, BorderLayout.CENTER);

    add(mainPanel);
  }

  /**
   * Creates the calendar tab with month view and event list.
   */
  private JPanel createCalendarTab() {
    JPanel calendarTab = new JPanel(new BorderLayout(15, 15));
    calendarTab.setBackground(BACKGROUND_COLOR);

    // Center Panel with calendar
    JPanel centerPanel = new JPanel(new BorderLayout());
    centerPanel.setBackground(Color.WHITE);
    centerPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)
    ));

    // Navigation Panel
    JPanel navigationPanel = createNavigationPanel();
    centerPanel.add(navigationPanel, BorderLayout.NORTH);

    // Month View Panel
    monthViewPanel = new JPanel(new GridLayout(7, 7, 2, 2));
    monthViewPanel.setBackground(Color.WHITE);
    monthViewPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    centerPanel.add(monthViewPanel, BorderLayout.CENTER);

    // Right Panel with events
    JPanel rightPanel = new JPanel(new BorderLayout());
    rightPanel.setPreferredSize(new Dimension(320, 0));
    rightPanel.setBackground(Color.WHITE);
    rightPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)
    ));

    // Events title
    JLabel eventsTitle = new JLabel("Events on Selected Day");
    eventsTitle.setFont(new Font("Arial", Font.BOLD, 14));
    eventsTitle.setForeground(TEXT_PRIMARY);
    eventsTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
    rightPanel.add(eventsTitle, BorderLayout.NORTH);

    // Events list
    eventListPanel = new JPanel();
    eventListPanel.setLayout(new BoxLayout(eventListPanel, BoxLayout.Y_AXIS));
    eventListPanel.setBackground(Color.WHITE);
    JScrollPane eventScrollPane = new JScrollPane(eventListPanel);
    eventScrollPane.setBorder(null);
    eventScrollPane.setBackground(Color.WHITE);
    rightPanel.add(eventScrollPane, BorderLayout.CENTER);

    // Event buttons
    JPanel eventButtonPanel = new JPanel(new FlowLayout());
    eventButtonPanel.setBackground(Color.WHITE);

    JButton addEventButton = createStyledButton("Add Event", PRIMARY_COLOR);
    addEventButton.addActionListener(e -> showCreateEventDialog());

    JButton editEventButton = createStyledButton("Edit Events", SECONDARY_COLOR);
    editEventButton.addActionListener(e -> showEditEventsDialog());

    eventButtonPanel.add(addEventButton);
    eventButtonPanel.add(editEventButton);
    rightPanel.add(eventButtonPanel, BorderLayout.SOUTH);

    calendarTab.add(centerPanel, BorderLayout.CENTER);
    calendarTab.add(rightPanel, BorderLayout.EAST);

    return calendarTab;
  }

  /**
   * Creates a styled button with the given text and color.
   */
  private JButton createStyledButton(String text, Color bgColor) {
    JButton button = new JButton(text);
    button.setBackground(Color.WHITE);
    button.setForeground(Color.BLACK);
    button.setFocusPainted(false);
    button.setBorderPainted(true);
    button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
    button.setFont(new Font("Arial", Font.BOLD, 12));
    button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    button.setPreferredSize(new Dimension(110, 35));
    button.setOpaque(true);

    button.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent e) {
        button.setBackground(new Color(230, 230, 230));
      }

      @Override
      public void mouseExited(MouseEvent e) {
        button.setBackground(Color.WHITE);
      }
    });

    return button;
  }

  /**
   * Creates the navigation panel for month traversal.
   */
  private JPanel createNavigationPanel() {
    JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
    navPanel.setBackground(Color.WHITE);

    JButton prevButton = createStyledButton("◄ Previous", PRIMARY_COLOR);
    prevButton.addActionListener(e -> {
      currentMonth = currentMonth.minusMonths(1);
      updateMonthView();
    });

    monthYearLabel = new JLabel();
    monthYearLabel.setFont(new Font("Arial", Font.BOLD, 20));
    monthYearLabel.setForeground(TEXT_PRIMARY);
    monthYearLabel.setHorizontalAlignment(SwingConstants.CENTER);

    JButton nextButton = createStyledButton("Next ►", PRIMARY_COLOR);
    nextButton.addActionListener(e -> {
      currentMonth = currentMonth.plusMonths(1);
      updateMonthView();
    });

    JButton todayButton = createStyledButton("Today", SECONDARY_COLOR);
    todayButton.addActionListener(e -> {
      currentMonth = YearMonth.now();
      selectedDate = LocalDate.now();
      updateMonthView();
      updateEventList();
    });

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

    String monthName = currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    monthYearLabel.setText(monthName + " " + currentMonth.getYear());

    String[] dayHeaders = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    for (String day : dayHeaders) {
      JLabel label = new JLabel(day, SwingConstants.CENTER);
      label.setFont(new Font("Arial", Font.BOLD, 12));
      label.setForeground(Color.BLACK);
      label.setBackground(new Color(240, 240, 240));
      label.setOpaque(true);
      label.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
      monthViewPanel.add(label);
    }

    LocalDate firstOfMonth = currentMonth.atDay(1);
    int daysInMonth = currentMonth.lengthOfMonth();
    int dayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;

    for (int i = 0; i < dayOfWeek; i++) {
      JPanel emptyPanel = new JPanel();
      emptyPanel.setBackground(Color.WHITE);
      monthViewPanel.add(emptyPanel);
    }

    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = currentMonth.atDay(day);
      JPanel dayPanel = createDayPanel(date);
      monthViewPanel.add(dayPanel);
    }

    int totalCells = dayOfWeek + daysInMonth;
    int remainingCells = 42 - totalCells;
    for (int i = 0; i < remainingCells; i++) {
      JPanel emptyPanel = new JPanel();
      emptyPanel.setBackground(Color.WHITE);
      monthViewPanel.add(emptyPanel);
    }

    monthViewPanel.revalidate();
    monthViewPanel.repaint();
  }

  /**
   * Creates a panel for a single day in the month view.
   */
  private JPanel createDayPanel(LocalDate date) {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    panel.setPreferredSize(new Dimension(0, 80));

    if (date.equals(selectedDate)) {
      panel.setBackground(SELECTED_COLOR);
      panel.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2));
    } else if (date.equals(LocalDate.now())) {
      panel.setBackground(TODAY_COLOR);
    } else {
      panel.setBackground(Color.WHITE);
    }

    JLabel dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()));
    dayLabel.setHorizontalAlignment(SwingConstants.CENTER);
    dayLabel.setFont(new Font("Arial", Font.PLAIN, 14));
    dayLabel.setForeground(TEXT_PRIMARY);
    dayLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
    panel.add(dayLabel, BorderLayout.NORTH);

    int eventCount = controller.getEventCountForDate(date);
    if (eventCount > 0) {
      JLabel eventLabel = new JLabel(eventCount + " event" + (eventCount > 1 ? "s" : ""));
      eventLabel.setHorizontalAlignment(SwingConstants.CENTER);
      eventLabel.setFont(new Font("Arial", Font.PLAIN, 10));
      eventLabel.setForeground(PRIMARY_COLOR);
      panel.add(eventLabel, BorderLayout.CENTER);

      JPanel dotPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 2));
      dotPanel.setOpaque(false);
      for (int i = 0; i < Math.min(eventCount, 3); i++) {
        JLabel dot = new JLabel("•");
        dot.setForeground(PRIMARY_COLOR);
        dotPanel.add(dot);
      }
      panel.add(dotPanel, BorderLayout.SOUTH);
    }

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
          panel.setBackground(HOVER_COLOR);
        }
      }

      @Override
      public void mouseExited(MouseEvent e) {
        if (!date.equals(selectedDate)) {
          if (date.equals(LocalDate.now())) {
            panel.setBackground(TODAY_COLOR);
          } else {
            panel.setBackground(Color.WHITE);
          }
        }
      }
    });

    panel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    return panel;
  }

  /**
   * Updates the event list for the selected date.
   */
  public void updateEventList() {
    eventListPanel.removeAll();

    if (selectedDate == null) {
      JLabel noDateLabel = new JLabel("No date selected");
      noDateLabel.setForeground(TEXT_SECONDARY);
      eventListPanel.add(noDateLabel);
    } else {
      List<Ievent> events = controller.getEventsForDate(selectedDate);

      if (events.isEmpty()) {
        JLabel noEventsLabel = new JLabel("No events on this day");
        noEventsLabel.setForeground(TEXT_SECONDARY);
        eventListPanel.add(noEventsLabel);
      } else {
        for (Ievent event : events) {
          JPanel eventPanel = createEventPanel(event);
          eventListPanel.add(eventPanel);
          eventListPanel.add(Box.createRigidArea(new Dimension(0, 8)));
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
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(8, 8, 8, 8)));
    panel.setBackground(BACKGROUND_COLOR);
    panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

    JLabel subjectLabel = new JLabel(event.getSubject());
    subjectLabel.setFont(new Font("Arial", Font.BOLD, 12));
    subjectLabel.setForeground(TEXT_PRIMARY);
    subjectLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    String timeStr = event.getStartDateTime().toLocalTime().toString();
    if (event.getEndDateTime() != null) {
      timeStr += " - " + event.getEndDateTime().toLocalTime().toString();
    }
    JLabel timeLabel = new JLabel("Time: " + timeStr);
    timeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    timeLabel.setForeground(TEXT_SECONDARY);
    timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    panel.add(subjectLabel);
    panel.add(Box.createRigidArea(new Dimension(0, 4)));
    panel.add(timeLabel);

    if (event.getLocation() != null && !event.getLocation().isEmpty()) {
      JLabel locationLabel = new JLabel("Location: " + event.getLocation());
      locationLabel.setFont(new Font("Arial", Font.PLAIN, 11));
      locationLabel.setForeground(TEXT_SECONDARY);
      locationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
      panel.add(Box.createRigidArea(new Dimension(0, 2)));
      panel.add(locationLabel);
    }

    if (event.getDescription() != null && !event.getDescription().isEmpty()) {
      JLabel descriptionLabel = new JLabel("Notes: " + event.getDescription());
      descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 11));
      descriptionLabel.setForeground(TEXT_SECONDARY);
      descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
      panel.add(Box.createRigidArea(new Dimension(0, 2)));
      panel.add(descriptionLabel);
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
    if (dashboardPanel != null) {
      dashboardPanel.refresh();
    }
  }

  private void showCreateCalendarDialog() {
    CreateCalendarDialog dialog = new CreateCalendarDialog(this);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      String name = dialog.getCalendarName();
      String timezone = dialog.getTimezone();
      controller.handleCreateCalendar(name, timezone);
    }
  }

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

  private void showEditEventsDialog() {
    if (!controller.hasActiveCalendar()) {
      showError("Please select or create a calendar first.");
      return;
    }

    List<Ievent> events = controller.getEventsForDate(selectedDate);
    if (events.isEmpty()) {
      showError("No events on selected date to edit.");
      return;
    }

    EditEventDialog dialog = new EditEventDialog(this, events, selectedDate);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      controller.handleEditEvent(dialog.getEditData());
    }
  }

  private void showExportDialog() {
    if (!controller.hasActiveCalendar()) {
      showError("Please select or create a calendar first.");
      return;
    }

    String filename = JOptionPane.showInputDialog(this, "Enter filename:");
    if (filename == null || filename.trim().isEmpty()) {
      return;
    }

    String[] options = {"CSV", "iCal"};
    int choice = JOptionPane.showOptionDialog(
        this,
        "Select export format:",
        "Export Format",
        JOptionPane.DEFAULT_OPTION,
        JOptionPane.QUESTION_MESSAGE,
        null,
        options,
        options[0]);

    if (choice >= 0) {
      String format = options[choice].toLowerCase();
      controller.handleExport(filename, format);
    }
  }

  /**
   * Method to show message.
   *
   * @param message message as argument.
   */
  public void showMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Success",
        JOptionPane.INFORMATION_MESSAGE);
  }

  /**
   * Method to show error message.
   *
   * @param error error message as argument.
   */

  public void showError(String error) {
    JOptionPane.showMessageDialog(this, error, "Error",
        JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Method to display message.
   */
  public void display() {
    setVisible(true);
  }
}
