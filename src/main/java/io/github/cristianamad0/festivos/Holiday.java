package io.github.cristianamad0.festivos;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A public holiday in Colombia.
 *
 * @param date the day off
 * @param name the name in Spanish, for example {@code "Día de San José"}
 * @param celebrationDate the date of the celebration; differs from {@code date} when the Ley
 *     Emiliani moves the holiday to a Monday
 * @param rule how the date is calculated
 */
public record Holiday(LocalDate date, String name, LocalDate celebrationDate, Rule rule)
    implements Comparable<Holiday> {

  /**
   * Creates a holiday.
   *
   * @param date the day off
   * @param name the name in Spanish
   * @param celebrationDate the date of the celebration
   * @param rule how the date is calculated
   */
  public Holiday {
    Objects.requireNonNull(date, "date");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(celebrationDate, "celebrationDate");
    Objects.requireNonNull(rule, "rule");
  }

  /**
   * Tells whether the day off was moved from the celebration date.
   *
   * @return true if {@code date} differs from {@code celebrationDate}
   */
  public boolean isMoved() {
    return !date.equals(celebrationDate);
  }

  /** Orders holidays by date, then by name. */
  @Override
  public int compareTo(Holiday other) {
    int byDate = date.compareTo(other.date);
    return byDate != 0 ? byDate : name.compareTo(other.name);
  }

  /** How the date of a holiday is calculated. */
  public enum Rule {

    /** Always on the same date, whatever the weekday (for example 1 January). */
    FIXED,

    /** Moved to the next Monday when it does not fall on a Monday (Ley 51 de 1983). */
    NEXT_MONDAY,

    /** A fixed number of days from Easter Sunday (Holy Thursday and Good Friday). */
    EASTER,

    /** A number of days from Easter Sunday, then moved to the next Monday. */
    EASTER_NEXT_MONDAY
  }
}
