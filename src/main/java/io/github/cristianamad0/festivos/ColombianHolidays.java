package io.github.cristianamad0.festivos;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Public holidays of Colombia and business-day arithmetic.
 *
 * <p>The rules come from Ley 51 de 1983 ("Ley Emiliani"), which moves most religious and some civic
 * holidays to the next Monday, and from Ley 2578 de 2026, which adds 9 July (Nuestra Señora del
 * Rosario de Chiquinquirá) from 2026 onwards, also moved to Monday. Easter is calculated with the
 * Gregorian computus.
 *
 * <p>Two holidays can land on the same Monday (for example in 2025, San Pedro y San Pablo and the
 * Sagrado Corazón both fell on 30 June). {@link #of(int)} lists both; {@link #isHoliday} simply
 * says the day is a holiday.
 *
 * <p>Supported years: {@value #MIN_YEAR} to {@value #MAX_YEAR}. Laws can change: check new
 * versions of this library when Congress adds or moves a holiday.
 *
 * <pre>{@code
 * ColombianHolidays.isHoliday(LocalDate.of(2027, 7, 12));          // true (Chiquinquirá)
 * ColombianHolidays.plusBusinessDays(LocalDate.of(2027, 3, 19), 1); // 2027-03-23
 * }</pre>
 */
public final class ColombianHolidays {

  /** First supported year: the Ley Emiliani applies from 1984. */
  public static final int MIN_YEAR = 1984;

  /** Last supported year. */
  public static final int MAX_YEAR = 9999;

  /** First year of the Chiquinquirá holiday (Ley 2578 de 2026). */
  static final int CHIQUINQUIRA_SINCE = 2026;

  private static final Set<DayOfWeek> WEEKEND = EnumSet.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);

  private static final Map<Integer, List<Holiday>> CACHE = new ConcurrentHashMap<>();

  private ColombianHolidays() {}

  /**
   * Lists the holidays of a year, in date order.
   *
   * @param year the year
   * @return the holidays; two may share a date
   * @throws IllegalArgumentException if the year is not supported
   */
  public static List<Holiday> of(int year) {
    checkYear(year);
    return CACHE.computeIfAbsent(year, ColombianHolidays::calculate);
  }

  /**
   * Tells whether a date is a public holiday.
   *
   * @param date the date
   * @return true if it is a holiday
   */
  public static boolean isHoliday(LocalDate date) {
    return !on(date).isEmpty();
  }

  /**
   * Returns the holidays that fall on a date.
   *
   * @param date the date
   * @return the holidays of that day; usually zero or one, rarely two
   */
  public static List<Holiday> on(LocalDate date) {
    Objects.requireNonNull(date, "date");
    List<Holiday> result = new ArrayList<>();
    for (Holiday holiday : of(date.getYear())) {
      if (holiday.date().equals(date)) {
        result.add(holiday);
      }
    }
    return List.copyOf(result);
  }

  /**
   * Returns the first holiday on a date, if any.
   *
   * @param date the date
   * @return the holiday, or empty
   */
  public static Optional<Holiday> holidayOn(LocalDate date) {
    List<Holiday> holidays = on(date);
    return holidays.isEmpty() ? Optional.empty() : Optional.of(holidays.get(0));
  }

  /**
   * Returns the first holiday on or after a date, looking into the following years if needed.
   *
   * <pre>{@code
   * ColombianHolidays.nextHoliday(LocalDate.of(2026, 12, 26)); // 2027-01-01 Año Nuevo
   * }</pre>
   *
   * @param from the first date to consider
   * @return the holiday, or empty after {@value #MAX_YEAR}
   */
  public static Optional<Holiday> nextHoliday(LocalDate from) {
    List<Holiday> next = upcoming(from, 1);
    return next.isEmpty() ? Optional.empty() : Optional.of(next.get(0));
  }

  /**
   * Lists the next holidays on or after a date, looking into the following years if needed.
   *
   * @param from the first date to consider
   * @param count how many holidays to return, zero or more
   * @return up to {@code count} holidays in date order
   */
  public static List<Holiday> upcoming(LocalDate from, int count) {
    Objects.requireNonNull(from, "from");
    if (count < 0) {
      throw new IllegalArgumentException("count must not be negative: " + count);
    }
    checkYear(from.getYear());
    List<Holiday> result = new ArrayList<>();
    for (int year = from.getYear(); year <= MAX_YEAR && result.size() < count; year++) {
      for (Holiday holiday : of(year)) {
        if (!holiday.date().isBefore(from) && result.size() < count) {
          result.add(holiday);
        }
      }
    }
    return List.copyOf(result);
  }

  /**
   * Lists the holidays between two dates, both included.
   *
   * @param from first date
   * @param to last date
   * @return the holidays in date order
   */
  public static List<Holiday> between(LocalDate from, LocalDate to) {
    Objects.requireNonNull(from, "from");
    Objects.requireNonNull(to, "to");
    if (to.isBefore(from)) {
      throw new IllegalArgumentException("to is before from");
    }
    List<Holiday> result = new ArrayList<>();
    for (int year = from.getYear(); year <= to.getYear(); year++) {
      for (Holiday holiday : of(year)) {
        if (!holiday.date().isBefore(from) && !holiday.date().isAfter(to)) {
          result.add(holiday);
        }
      }
    }
    return List.copyOf(result);
  }

  /**
   * Tells whether a date is a business day: Monday to Friday and not a holiday.
   *
   * @param date the date
   * @return true if it is a business day
   */
  public static boolean isBusinessDay(LocalDate date) {
    return isBusinessDay(date, WEEKEND);
  }

  /**
   * Tells whether a date is a business day with your own non-working weekdays, for example only
   * Sunday for a business that works on Saturdays.
   *
   * @param date the date
   * @param nonWorkingDays weekdays that are never business days
   * @return true if the date is not one of those weekdays and not a holiday
   */
  public static boolean isBusinessDay(LocalDate date, Set<DayOfWeek> nonWorkingDays) {
    Objects.requireNonNull(date, "date");
    Objects.requireNonNull(nonWorkingDays, "nonWorkingDays");
    return !nonWorkingDays.contains(date.getDayOfWeek()) && !isHoliday(date);
  }

  /**
   * Returns the first business day after a date.
   *
   * @param date the starting date (not included)
   * @return the next business day
   */
  public static LocalDate nextBusinessDay(LocalDate date) {
    return plusBusinessDays(date, 1);
  }

  /**
   * Adds business days (Monday to Friday, not holidays) to a date.
   *
   * <p>The starting date is not counted. With a negative number, it goes back in time.
   *
   * @param date the starting date
   * @param days how many business days to add; zero returns {@code date}
   * @return the resulting date
   */
  public static LocalDate plusBusinessDays(LocalDate date, int days) {
    return plusBusinessDays(date, days, WEEKEND);
  }

  /**
   * Adds business days to a date with your own non-working weekdays.
   *
   * @param date the starting date
   * @param days how many business days to add; zero returns {@code date}
   * @param nonWorkingDays weekdays that are never business days; must leave at least one working
   *     weekday
   * @return the resulting date
   */
  public static LocalDate plusBusinessDays(
      LocalDate date, int days, Set<DayOfWeek> nonWorkingDays) {
    Objects.requireNonNull(date, "date");
    Objects.requireNonNull(nonWorkingDays, "nonWorkingDays");
    if (nonWorkingDays.size() >= 7) {
      throw new IllegalArgumentException("nonWorkingDays must leave at least one working weekday");
    }
    int step = days >= 0 ? 1 : -1;
    int remaining = Math.abs(days);
    LocalDate current = date;
    while (remaining > 0) {
      current = current.plusDays(step);
      if (isBusinessDay(current, nonWorkingDays)) {
        remaining--;
      }
    }
    return current;
  }

  /**
   * Counts the business days from one date (included) to another (excluded).
   *
   * @param startInclusive first date counted
   * @param endExclusive first date not counted
   * @return the number of business days; negative if {@code endExclusive} is before {@code
   *     startInclusive}
   */
  public static long businessDaysBetween(LocalDate startInclusive, LocalDate endExclusive) {
    Objects.requireNonNull(startInclusive, "startInclusive");
    Objects.requireNonNull(endExclusive, "endExclusive");
    if (endExclusive.isBefore(startInclusive)) {
      return -businessDaysBetween(endExclusive, startInclusive);
    }
    long count = 0;
    for (LocalDate d = startInclusive; d.isBefore(endExclusive); d = d.plusDays(1)) {
      if (isBusinessDay(d)) {
        count++;
      }
    }
    return count;
  }

  /**
   * Calculates Easter Sunday for a year of the Gregorian calendar.
   *
   * @param year the year, from 1583
   * @return the date of Easter Sunday
   */
  public static LocalDate easterSunday(int year) {
    if (year < 1583) {
      throw new IllegalArgumentException("The Gregorian computus starts in 1583: " + year);
    }
    // Anonymous Gregorian algorithm (Meeus/Jones/Butcher).
    int a = year % 19;
    int b = year / 100;
    int c = year % 100;
    int d = b / 4;
    int e = b % 4;
    int f = (b + 8) / 25;
    int g = (b - f + 1) / 3;
    int h = (19 * a + b - d - g + 15) % 30;
    int i = c / 4;
    int k = c % 4;
    int l = (32 + 2 * e + 2 * i - h - k) % 7;
    int m = (a + 11 * h + 22 * l) / 451;
    int month = (h + l - 7 * m + 114) / 31;
    int day = ((h + l - 7 * m + 114) % 31) + 1;
    return LocalDate.of(year, month, day);
  }

  private static List<Holiday> calculate(int year) {
    List<Holiday> list = new ArrayList<>();
    fixed(list, year, 1, 1, "Año Nuevo");
    nextMonday(list, year, 1, 6, "Día de los Reyes Magos");
    nextMonday(list, year, 3, 19, "Día de San José");

    LocalDate easter = easterSunday(year);
    easter(list, easter, -3, "Jueves Santo");
    easter(list, easter, -2, "Viernes Santo");
    easterNextMonday(list, easter, 39, "Ascensión del Señor");
    easterNextMonday(list, easter, 60, "Corpus Christi");
    easterNextMonday(list, easter, 68, "Sagrado Corazón de Jesús");

    fixed(list, year, 5, 1, "Día del Trabajo");
    nextMonday(list, year, 6, 29, "San Pedro y San Pablo");
    if (year >= CHIQUINQUIRA_SINCE) {
      nextMonday(list, year, 7, 9, "Nuestra Señora del Rosario de Chiquinquirá");
    }
    fixed(list, year, 7, 20, "Día de la Independencia");
    fixed(list, year, 8, 7, "Batalla de Boyacá");
    nextMonday(list, year, 8, 15, "Asunción de la Virgen");
    nextMonday(list, year, 10, 12, "Día de la Raza");
    nextMonday(list, year, 11, 1, "Día de Todos los Santos");
    nextMonday(list, year, 11, 11, "Independencia de Cartagena");
    fixed(list, year, 12, 8, "Día de la Inmaculada Concepción");
    fixed(list, year, 12, 25, "Navidad");

    list.sort(null);
    return List.copyOf(list);
  }

  private static void fixed(List<Holiday> list, int year, int month, int day, String name) {
    LocalDate date = LocalDate.of(year, month, day);
    list.add(new Holiday(date, name, date, Holiday.Rule.FIXED));
  }

  private static void nextMonday(List<Holiday> list, int year, int month, int day, String name) {
    LocalDate celebration = LocalDate.of(year, month, day);
    list.add(new Holiday(toMonday(celebration), name, celebration, Holiday.Rule.NEXT_MONDAY));
  }

  private static void easter(List<Holiday> list, LocalDate easter, int offset, String name) {
    LocalDate date = easter.plus(offset, ChronoUnit.DAYS);
    list.add(new Holiday(date, name, date, Holiday.Rule.EASTER));
  }

  private static void easterNextMonday(
      List<Holiday> list, LocalDate easter, int offset, String name) {
    LocalDate celebration = easter.plusDays(offset);
    list.add(
        new Holiday(toMonday(celebration), name, celebration, Holiday.Rule.EASTER_NEXT_MONDAY));
  }

  private static LocalDate toMonday(LocalDate date) {
    return date.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
  }

  private static void checkYear(int year) {
    if (year < MIN_YEAR || year > MAX_YEAR) {
      throw new IllegalArgumentException(
          "Year must be between " + MIN_YEAR + " and " + MAX_YEAR + ": " + year);
    }
  }
}
