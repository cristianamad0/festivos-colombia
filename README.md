# festivos-colombia

[![CI](https://github.com/cristianamad0/festivos-colombia/actions/workflows/ci.yml/badge.svg)](https://github.com/cristianamad0/festivos-colombia/actions/workflows/ci.yml)

Festivos de Colombia y cálculo de días hábiles para Java 17+, **sin dependencias**.

- Todos los festivos de cualquier año desde 1984, con su nombre y la fecha original de la celebración.
- Aplica la **Ley Emiliani** (Ley 51 de 1983): traslado al lunes.
- Incluye el festivo nuevo de la **Ley 2578 de 2026**: Nuestra Señora del Rosario de Chiquinquirá (9 de julio, trasladable al lunes), desde 2026.
- Días hábiles: saber si una fecha es hábil, sumar o restar días hábiles y contarlos entre dos fechas, con fines de semana configurables.

## Instalación

```xml
<dependency>
  <groupId>io.github.cristianamad0</groupId>
  <artifactId>festivos-colombia</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle: `implementation("io.github.cristianamad0:festivos-colombia:0.1.0")`

## Uso

```java
ColombianHolidays.isHoliday(LocalDate.of(2026, 7, 13));   // true

for (Holiday festivo : ColombianHolidays.of(2026)) {
  System.out.println(festivo.date() + " " + festivo.name()
      + (festivo.isMoved() ? " (trasladado del " + festivo.celebrationDate() + ")" : ""));
}

// Días hábiles (lunes a viernes, sin festivos)
ColombianHolidays.plusBusinessDays(LocalDate.of(2026, 3, 20), 1);     // 2026-03-24 (el 23 es San José)
ColombianHolidays.businessDaysBetween(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 4, 1)); // 21

// Negocio que también trabaja los sábados
ColombianHolidays.isBusinessDay(fecha, EnumSet.of(DayOfWeek.SUNDAY));
```

## Festivos de 2026

| Fecha | Festivo |
| --- | --- |
| 1 ene | Año Nuevo |
| 12 ene | Día de los Reyes Magos |
| 23 mar | Día de San José |
| 2 abr | Jueves Santo |
| 3 abr | Viernes Santo |
| 1 may | Día del Trabajo |
| 18 may | Ascensión del Señor |
| 8 jun | Corpus Christi |
| 15 jun | Sagrado Corazón de Jesús |
| 29 jun | San Pedro y San Pablo |
| 13 jul | Nuestra Señora del Rosario de Chiquinquirá |
| 20 jul | Día de la Independencia |
| 7 ago | Batalla de Boyacá |
| 17 ago | Asunción de la Virgen |
| 12 oct | Día de la Raza |
| 2 nov | Día de Todos los Santos |
| 16 nov | Independencia de Cartagena |
| 8 dic | Día de la Inmaculada Concepción |
| 25 dic | Navidad |

## Detalles

- A veces dos festivos caen el mismo lunes (en 2025, San Pedro y el Sagrado Corazón el 30 de junio): `of(año)` los lista a los dos y `isHoliday` simplemente dice que el día es festivo.
- Los festivos fijos que caen en domingo siguen apareciendo (por ejemplo, el 20 de julio de 2025).
- Las leyes cambian. Si el Congreso crea o mueve un festivo, abre un issue.

## Contribuir

Mira [CONTRIBUTING.md](CONTRIBUTING.md). Ideas: nombres en inglés, festivos de otros países de la región, exportar a iCalendar.

## Licencia

[MIT](LICENSE)

---

## English

Public holidays of Colombia for Java 17+, with no dependencies: every holiday since 1984 under the Ley Emiliani (moved to Monday), including the new 9 July holiday created by Ley 2578 de 2026, plus business-day arithmetic.
