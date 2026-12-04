package io.github.cristianamad0.festivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class ColombianHolidaysTest {

  private static List<String> dates(int year) {
    return ColombianHolidays.of(year).stream()
        .map(h -> h.date().toString())
        .distinct()
        .collect(Collectors.toList());
  }

  /** Official 2026 calendar: 18 holidays plus 13 July (Ley 2578 de 2026) = 19. */
  @Test
  void calendar2026() {
    assertEquals(
        List.of(
            "2026-01-01", "2026-01-12", "2026-03-23", "2026-04-02", "2026-04-03", "2026-05-01",
            "2026-05-18", "2026-06-08", "2026-06-15", "2026-06-29", "2026-07-13", "2026-07-20",
            "2026-08-07", "2026-08-17", "2026-10-12", "2026-11-02", "2026-11-16", "2026-12-08",
            "2026-12-25"),
        dates(2026));
  }

  /** Published 2027 calendar: 19 holidays, with two Monday holidays in a row on 5 and 12 July. */
  @Test
  void calendar2027() {
    assertEquals(
        List.of(
            "2027-01-01", "2027-01-11", "2027-03-22", "2027-03-25", "2027-03-26", "2027-05-01",
            "2027-05-10", "2027-05-31", "2027-06-07", "2027-07-05", "2027-07-12", "2027-07-20",
            "2027-08-07", "2027-08-16", "2027-10-18", "2027-11-01", "2027-11-15", "2027-12-08",
            "2027-12-25"),
        dates(2027));
    assertEquals(19, ColombianHolidays.of(2027).size());
  }

  @Test
  void nextAndUpcomingHolidays() {
    Holiday next = ColombianHolidays.nextHoliday(LocalDate.of(2026, 12, 26)).orElseThrow();
    assertEquals(LocalDate.of(2027, 1, 1), next.date());
    assertEquals("Año Nuevo", next.name());
    // A holiday counts as "next" on its own day.
    assertEquals(
        LocalDate.of(2027, 1, 11),
        ColombianHolidays.nextHoliday(LocalDate.of(2027, 1, 11)).orElseThrow().date());
    assertEquals(
        List.of("2026-12-08", "2026-12-25", "2027-01-01", "2027-01-11"),
        ColombianHolidays.upcoming(LocalDate.of(2026, 12, 4), 4).stream()
            .map(h -> h.date().toString())
            .collect(Collectors.toList()));
    assertTrue(ColombianHolidays.upcoming(LocalDate.of(2027, 1, 1), 0).isEmpty());
    assertTrue(ColombianHolidays.nextHoliday(LocalDate.of(9999, 12, 26)).isEmpty());
  }

  /** In 2025, San Pedro and Sagrado Corazón share 30 June, and 20 July is a Sunday. */
  @Test
  void calendar2025() {
    assertEquals(
        List.of(
            "2025-01-01", "2025-01-06", "2025-03-24", "2025-04-17", "2025-04-18", "2025-05-01",
            "2025-06-02", "2025-06-23", "2025-06-30", "2025-07-20", "2025-08-07", "2025-08-18",
            "2025-10-13", "2025-11-03", "2025-11-17", "2025-12-08", "2025-12-25"),
        dates(2025));
    assertEquals(18, ColombianHolidays.of(2025).size());
    assertEquals(2, ColombianHolidays.on(LocalDate.of(2025, 6, 30)).size());
  }

  @Test
  void chiquinquiraStartsIn2026() {
    assertFalse(ColombianHolidays.isHoliday(LocalDate.of(2025, 7, 14)));
    Holiday holiday = ColombianHolidays.holidayOn(LocalDate.of(2026, 7, 13)).orElseThrow();
    assertEquals("Nuestra Señora del Rosario de Chiquinquirá", holiday.name());
    assertEquals(LocalDate.of(2026, 7, 9), holiday.celebrationDate());
    assertTrue(holiday.isMoved());
    assertEquals(Holiday.Rule.NEXT_MONDAY, holiday.rule());
  }

  @Test
  void easterSundays() {
    assertEquals(LocalDate.of(2000, 4, 23), ColombianHolidays.easterSunday(2000));
    assertEquals(LocalDate.of(2024, 3, 31), ColombianHolidays.easterSunday(2024));
    assertEquals(LocalDate.of(2025, 4, 20), ColombianHolidays.easterSunday(2025));
    assertEquals(LocalDate.of(2026, 4, 5), ColombianHolidays.easterSunday(2026));
    assertEquals(LocalDate.of(2038, 4, 25), ColombianHolidays.easterSunday(2038));
    assertEquals(LocalDate.of(2285, 3, 22), ColombianHolidays.easterSunday(2285));
  }

  @Test
  void movedHolidaysAlwaysFallOnMonday() {
    for (int year = ColombianHolidays.MIN_YEAR; year <= 2100; year++) {
      for (Holiday h : ColombianHolidays.of(year)) {
        if (h.rule() == Holiday.Rule.NEXT_MONDAY || h.rule() == Holiday.Rule.EASTER_NEXT_MONDAY) {
          assertEquals(DayOfWeek.MONDAY, h.date().getDayOfWeek());
          assertTrue(h.date().minusDays(6).compareTo(h.celebrationDate()) <= 0);
        }
      }
    }
  }

  @Test
  void rejectsUnsupportedYears() {
    assertThrows(IllegalArgumentException.class, () -> ColombianHolidays.of(1983));
    assertThrows(IllegalArgumentException.class, () -> ColombianHolidays.of(10000));
  }

  @Test
  void businessDays() {
    LocalDate friday = LocalDate.of(2026, 3, 20);
    // Saturday, Sunday and Monday 23 (San José) are skipped.
    assertEquals(LocalDate.of(2026, 3, 24), ColombianHolidays.nextBusinessDay(friday));
    assertEquals(LocalDate.of(2026, 3, 20), ColombianHolidays.plusBusinessDays(LocalDate.of(2026, 3, 24), -1));
    assertEquals(friday, ColombianHolidays.plusBusinessDays(friday, 0));
    // Holy week 2026: Thursday 2 and Friday 3 April are holidays.
    assertEquals(LocalDate.of(2026, 4, 6), ColombianHolidays.plusBusinessDays(LocalDate.of(2026, 3, 31), 2));
    assertFalse(ColombianHolidays.isBusinessDay(LocalDate.of(2026, 3, 21)));
    assertTrue(
        ColombianHolidays.isBusinessDay(LocalDate.of(2026, 3, 21), EnumSet.of(DayOfWeek.SUNDAY)));
  }

  @Test
  void businessDays2027() {
    // Friday 19 March 2027: the weekend and Monday 22 (San José) are skipped.
    assertEquals(
        LocalDate.of(2027, 3, 23), ColombianHolidays.plusBusinessDays(LocalDate.of(2027, 3, 19), 1));
    // March 2027 has 23 weekdays; 22, 25 and 26 are holidays.
    assertEquals(
        20,
        ColombianHolidays.businessDaysBetween(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 4, 1)));
  }

  @Test
  void countsBusinessDays() {
    // March 2026 has 22 weekdays; Monday 23 is a holiday.
    assertEquals(
        21,
        ColombianHolidays.businessDaysBetween(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 4, 1)));
    assertEquals(
        -21,
        ColombianHolidays.businessDaysBetween(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 3, 1)));
  }

  @Test
  void betweenSpansYears() {
    List<Holiday> holidays =
        ColombianHolidays.between(LocalDate.of(2025, 12, 1), LocalDate.of(2026, 1, 31));
    assertEquals(
        List.of("2025-12-08", "2025-12-25", "2026-01-01", "2026-01-12"),
        holidays.stream().map(h -> h.date().toString()).collect(Collectors.toList()));
  }
}
