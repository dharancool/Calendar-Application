package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.model.DashboardAnalytics;
import calendar.model.Event;
import calendar.model.Ievent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for DashboardAnalytics model class.
 * Validates calculation of all dashboard metrics.
 */
public class DashboardAnalyticsTest {
  private static final ZoneId TIMEZONE = ZoneId.of("America/New_York");
  private List<Ievent> events;
  private LocalDate startDate;
  private LocalDate endDate;

  /**
   * Setup before each test.
   */
  @Before
  public void setUp() {
    events = new ArrayList<>();
    startDate = LocalDate.of(2025, 1, 1);
    endDate = LocalDate.of(2025, 1, 31);
  }

  @Test
  public void testGetTotalEventsEmpty() {
    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    assertEquals(0, analytics.getTotalEvents());
  }

  @Test
  public void testGetTotalEventsMultiple() {
    addEvent("Meeting", LocalDate.of(2025, 1, 5), 10, 11);
    addEvent("Lunch", LocalDate.of(2025, 1, 5), 12, 13);
    addEvent("Workshop", LocalDate.of(2025, 1, 10), 14, 16);

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    assertEquals(3, analytics.getTotalEvents());
  }

  @Test
  public void testFilterEventsInRange() {
    addEvent("Before Range", LocalDate.of(2024, 12, 31), 10, 11);
    addEvent("In Range", LocalDate.of(2025, 1, 15), 10, 11);
    addEvent("After Range", LocalDate.of(2025, 2, 1), 10, 11);

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    assertEquals(1, analytics.getTotalEvents());
  }

  @Test
  public void testGetEventsBySubject() {
    addEvent("Meeting", LocalDate.of(2025, 1, 5), 10, 11);
    addEvent("Meeting", LocalDate.of(2025, 1, 6), 10, 11);
    addEvent("Lunch", LocalDate.of(2025, 1, 5), 12, 13);

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Integer> bySubject = analytics.getEventsBySubject();

    assertEquals(2, bySubject.get("Meeting").intValue());
    assertEquals(1, bySubject.get("Lunch").intValue());
  }

  @Test
  public void testGetEventsByWeekday() {
    addEvent("Event1", LocalDate.of(2025, 1, 1), 10, 11); // Wednesday
    addEvent("Event2", LocalDate.of(2025, 1, 2), 10, 11); // Thursday
    addEvent("Event3", LocalDate.of(2025, 1, 8), 10, 11); // Wednesday

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Integer> byWeekday = analytics.getEventsByWeekday();

    assertEquals(2, byWeekday.get("WEDNESDAY").intValue());
    assertEquals(1, byWeekday.get("THURSDAY").intValue());
  }

  @Test
  public void testGetEventsByWeek() {
    addEvent("Week1 Event1", LocalDate.of(2025, 1, 1), 10, 11);
    addEvent("Week1 Event2", LocalDate.of(2025, 1, 2), 10, 11);
    addEvent("Week2 Event", LocalDate.of(2025, 1, 8), 10, 11);

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Integer> byWeek = analytics.getEventsByWeek();

    assertTrue(byWeek.size() >= 1);
    int totalEvents = byWeek.values().stream().mapToInt(Integer::intValue).sum();
    assertEquals(3, totalEvents);
  }

  @Test
  public void testGetEventsByMonth() {
    addEvent("Jan Event", LocalDate.of(2025, 1, 15), 10, 11);
    addEvent("Jan Event 2", LocalDate.of(2025, 1, 20), 10, 11);

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Integer> byMonth = analytics.getEventsByMonth();

    assertEquals(1, byMonth.size());
    assertTrue(byMonth.containsKey("JANUARY 2025"));
    assertEquals(2, byMonth.get("JANUARY 2025").intValue());
  }

  @Test
  public void testGetAverageEventsPerDay() {
    addEvent("Event1", LocalDate.of(2025, 1, 1), 10, 11);
    addEvent("Event2", LocalDate.of(2025, 1, 1), 14, 15);
    addEvent("Event3", LocalDate.of(2025, 1, 2), 10, 11);

    // 3 events over 31 days
    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    double average = analytics.getAverageEventsPerDay();

    assertEquals(3.0 / 31.0, average, 0.001);
  }

  @Test
  public void testGetAverageEventsPerDayNoEvents() {
    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    assertEquals(0.0, analytics.getAverageEventsPerDay(), 0.001);
  }

  @Test
  public void testGetBusiestDay() {
    addEvent("Event1", LocalDate.of(2025, 1, 5), 10, 11);
    addEvent("Event2", LocalDate.of(2025, 1, 5), 14, 15);
    addEvent("Event3", LocalDate.of(2025, 1, 5), 16, 17);
    addEvent("Event4", LocalDate.of(2025, 1, 10), 10, 11);

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, String> busiestDay = analytics.getBusiestDay();

    assertNotNull(busiestDay);
    assertEquals("2025-01-05", busiestDay.get("date"));
    assertEquals("3", busiestDay.get("count"));
  }

  @Test
  public void testGetBusiestDayNoEvents() {
    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, String> busiestDay = analytics.getBusiestDay();

    assertNull(busiestDay);
  }

  @Test
  public void testGetLeastBusyDay() {
    addEvent("Event1", LocalDate.of(2025, 1, 5), 10, 11);
    addEvent("Event2", LocalDate.of(2025, 1, 5), 14, 15);
    addEvent("Event3", LocalDate.of(2025, 1, 10), 10, 11);

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, String> leastBusyDay = analytics.getLeastBusyDay();

    assertNotNull(leastBusyDay);
    assertEquals("2025-01-10", leastBusyDay.get("date"));
    assertEquals("1", leastBusyDay.get("count"));
  }

  @Test
  public void testGetLeastBusyDayNoEvents() {
    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, String> leastBusyDay = analytics.getLeastBusyDay();

    assertNull(leastBusyDay);
  }

  @Test
  public void testGetOnlineEventPercentage() {
    Event event1 = addEvent("Online Meeting", LocalDate.of(2025, 1, 5), 10, 11);
    event1.setLocation("online");
    Event event2 = addEvent("Office Meeting", LocalDate.of(2025, 1, 5), 14, 15);
    event2.setLocation("Office");
    Event event3 = addEvent("ONLINE Workshop", LocalDate.of(2025, 1, 6), 10, 11);
    event3.setLocation("ONLINE");
    Event event4 = addEvent("Home", LocalDate.of(2025, 1, 7), 10, 11);
    event4.setLocation("Home");

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Double> percentages = analytics.getOnlineEventPercentage();

    assertEquals(50.0, percentages.get("online"), 0.01);
    assertEquals(50.0, percentages.get("notOnline"), 0.01);
  }

  @Test
  public void testGetOnlineEventPercentageAllOnline() {
    Event event1 = addEvent("Meeting1", LocalDate.of(2025, 1, 5), 10, 11);
    event1.setLocation("online");
    Event event2 = addEvent("Meeting2", LocalDate.of(2025, 1, 6), 10, 11);
    event2.setLocation("Online");

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Double> percentages = analytics.getOnlineEventPercentage();

    assertEquals(100.0, percentages.get("online"), 0.01);
    assertEquals(0.0, percentages.get("notOnline"), 0.01);
  }

  @Test
  public void testGetOnlineEventPercentageNoOnline() {
    Event event1 = addEvent("Meeting1", LocalDate.of(2025, 1, 5), 10, 11);
    event1.setLocation("Office");
    Event event2 = addEvent("Meeting2", LocalDate.of(2025, 1, 6), 10, 11);
    event2.setLocation("Cafe");

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Double> percentages = analytics.getOnlineEventPercentage();

    assertEquals(0.0, percentages.get("online"), 0.01);
    assertEquals(100.0, percentages.get("notOnline"), 0.01);
  }

  @Test
  public void testGetOnlineEventPercentageNoEvents() {
    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Double> percentages = analytics.getOnlineEventPercentage();

    assertEquals(0.0, percentages.get("online"), 0.01);
    assertEquals(0.0, percentages.get("notOnline"), 0.01);
  }

  @Test
  public void testGetOnlineEventPercentageNullLocation() {
    addEvent("Meeting1", LocalDate.of(2025, 1, 5), 10, 11); // null location
    Event event2 = addEvent("Meeting2", LocalDate.of(2025, 1, 6), 10, 11);
    event2.setLocation("online");

    DashboardAnalytics analytics = new DashboardAnalytics(events, startDate, endDate);
    Map<String, Double> percentages = analytics.getOnlineEventPercentage();

    assertEquals(50.0, percentages.get("online"), 0.01);
    assertEquals(50.0, percentages.get("notOnline"), 0.01);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorWithNullStartDate() {
    new DashboardAnalytics(events, null, endDate);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorWithNullEndDate() {
    new DashboardAnalytics(events, startDate, null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorWithStartAfterEnd() {
    new DashboardAnalytics(events, endDate, startDate);
  }

  @Test
  public void testSingleDayRange() {
    LocalDate singleDay = LocalDate.of(2025, 1, 15);
    addEvent("Event", singleDay, 10, 11);

    DashboardAnalytics analytics = new DashboardAnalytics(events, singleDay, singleDay);

    assertEquals(1, analytics.getTotalEvents());
    assertEquals(1.0, analytics.getAverageEventsPerDay(), 0.001);
  }

  private Event addEvent(String subject, LocalDate date, int startHour, int endHour) {
    ZonedDateTime start = ZonedDateTime.of(date, java.time.LocalTime.of(startHour, 0), TIMEZONE);
    ZonedDateTime end = ZonedDateTime.of(date, java.time.LocalTime.of(endHour, 0), TIMEZONE);
    Event event = new Event(subject, start);
    event.setEndDateTime(end);
    events.add(event);
    return event;
  }
}
