package io.github.cristianamad0.festivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.List;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de propiedades: cada regla se revisa con miles de fechas y años generados al azar,
 * con una semilla fija para que cualquier falla se pueda repetir.
 */
class PropiedadesTest {

  private static final long SEMILLA = 20261218L;
  private static final int CASOS = 5_000;

  private static int anio(SplittableRandom azar) {
    return azar.nextInt(ColombianHolidays.MIN_YEAR, 2201);
  }

  private static LocalDate fecha(SplittableRandom azar) {
    return LocalDate.of(anio(azar), 1, 1).plusDays(azar.nextInt(365));
  }

  @Test
  void lasTresFormasDePreguntarSiEsFestivoCoinciden() {
    SplittableRandom azar = new SplittableRandom(SEMILLA);
    for (int i = 0; i < CASOS * 4; i++) {
      LocalDate dia = fecha(azar);
      boolean festivo = ColombianHolidays.isHoliday(dia);
      assertEquals(festivo, ColombianHolidays.holidayOn(dia).isPresent(), () -> dia.toString());
      assertEquals(festivo, !ColombianHolidays.on(dia).isEmpty(), () -> dia.toString());
    }
  }

  @Test
  void cadaAnioTieneSusFestivosOrdenadosYDentroDelAnio() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 1);
    for (int i = 0; i < CASOS; i++) {
      int anio = anio(azar);
      List<Holiday> festivos = ColombianHolidays.of(anio);
      // 18 por la Ley Emiliani, y 19 desde que la Ley 2578 de 2026 sumó el 9 de julio.
      int esperados = anio >= ColombianHolidays.CHIQUINQUIRA_SINCE ? 19 : 18;
      assertEquals(esperados, festivos.size(), () -> "festivos de " + anio);
      for (int j = 0; j < festivos.size(); j++) {
        Holiday festivo = festivos.get(j);
        assertEquals(anio, festivo.date().getYear(), () -> festivo.toString());
        if (j > 0) {
          Holiday anterior = festivos.get(j - 1);
          assertTrue(!festivo.date().isBefore(anterior.date()), () -> "orden en " + anio);
        }
        if (festivo.isMoved()) {
          assertEquals(DayOfWeek.MONDAY, festivo.date().getDayOfWeek(), () -> festivo.toString());
        }
      }
    }
  }

  @Test
  void laPascuaCaeEnDomingoEntreEl22DeMarzoYEl25DeAbril() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 2);
    for (int i = 0; i < CASOS; i++) {
      int anio = azar.nextInt(1583, 10_000);
      LocalDate pascua = ColombianHolidays.easterSunday(anio);
      assertEquals(DayOfWeek.SUNDAY, pascua.getDayOfWeek(), () -> "Pascua " + anio);
      MonthDay dia = MonthDay.from(pascua);
      assertTrue(!dia.isBefore(MonthDay.of(3, 22)) && !dia.isAfter(MonthDay.of(4, 25)), () -> "Pascua " + pascua);
    }
  }

  @Test
  void sumarDiasHabilesCaeEnUnDiaHabilYSeCuentaIgual() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 3);
    for (int i = 0; i < CASOS; i++) {
      LocalDate desde = fecha(azar);
      int dias = azar.nextInt(1, 61);
      LocalDate hasta = ColombianHolidays.plusBusinessDays(desde, dias);
      assertTrue(ColombianHolidays.isBusinessDay(hasta), () -> desde + " + " + dias + " = " + hasta);
      assertEquals(
          dias,
          ColombianHolidays.businessDaysBetween(desde.plusDays(1), hasta.plusDays(1)),
          () -> desde + " + " + dias);
      if (ColombianHolidays.isBusinessDay(desde)) {
        assertEquals(desde, ColombianHolidays.plusBusinessDays(hasta, -dias), () -> desde + " ida y vuelta");
      }
    }
  }
}
