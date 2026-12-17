# festivos-colombia

[![CI](https://github.com/cristianamad0/festivos-colombia/actions/workflows/ci.yml/badge.svg)](https://github.com/cristianamad0/festivos-colombia/actions/workflows/ci.yml) [![Maven Central](https://img.shields.io/maven-central/v/io.github.cristianamad0/festivos-colombia)](https://central.sonatype.com/artifact/io.github.cristianamad0/festivos-colombia) [![Javadoc](https://www.javadoc.io/badge/io.github.cristianamad0/festivos-colombia.svg)](https://www.javadoc.io/doc/io.github.cristianamad0/festivos-colombia) [![OpenSSF Best Practices](https://www.bestpractices.dev/projects/18329/badge)](https://www.bestpractices.dev/projects/18329)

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
ColombianHolidays.isHoliday(LocalDate.of(2027, 7, 12));   // true (Chiquinquirá)

for (Holiday festivo : ColombianHolidays.of(2027)) {
  System.out.println(festivo.date() + " " + festivo.name()
      + (festivo.isMoved() ? " (trasladado del " + festivo.celebrationDate() + ")" : ""));
}

// Próximos festivos (cruza al año siguiente si hace falta)
ColombianHolidays.nextHoliday(LocalDate.of(2026, 12, 26));   // 2027-01-01 Año Nuevo
ColombianHolidays.upcoming(LocalDate.now(), 3);              // los 3 siguientes

// Días hábiles (lunes a viernes, sin festivos)
ColombianHolidays.plusBusinessDays(LocalDate.of(2027, 3, 19), 1);   // 2027-03-23 (el 22 es San José)
ColombianHolidays.businessDaysBetween(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 4, 1)); // 20

// Negocio que también trabaja los sábados
ColombianHolidays.isBusinessDay(fecha, EnumSet.of(DayOfWeek.SUNDAY));
```

## Festivos de 2027

19 festivos, 11 de ellos en lunes. Julio tiene dos puentes seguidos (5 y 12).

| Fecha | Día | Festivo |
| --- | --- | --- |
| 1 ene | viernes | Año Nuevo |
| 11 ene | lunes | Día de los Reyes Magos |
| 22 mar | lunes | Día de San José |
| 25 mar | jueves | Jueves Santo |
| 26 mar | viernes | Viernes Santo |
| 1 may | sábado | Día del Trabajo |
| 10 may | lunes | Ascensión del Señor |
| 31 may | lunes | Corpus Christi |
| 7 jun | lunes | Sagrado Corazón de Jesús |
| 5 jul | lunes | San Pedro y San Pablo |
| 12 jul | lunes | Nuestra Señora del Rosario de Chiquinquirá |
| 20 jul | martes | Día de la Independencia |
| 7 ago | sábado | Batalla de Boyacá |
| 16 ago | lunes | Asunción de la Virgen |
| 18 oct | lunes | Día de la Raza |
| 1 nov | lunes | Día de Todos los Santos |
| 15 nov | lunes | Independencia de Cartagena |
| 8 dic | miércoles | Día de la Inmaculada Concepción |
| 25 dic | sábado | Navidad |

Las pruebas comparan la librería con los calendarios publicados de 2025, 2026 y 2027.

## Detalles

- A veces dos festivos caen el mismo lunes (en 2025, San Pedro y el Sagrado Corazón el 30 de junio): `of(año)` los lista a los dos y `isHoliday` simplemente dice que el día es festivo.
- Los festivos fijos que caen en domingo siguen apareciendo (por ejemplo, el 20 de julio de 2025).
- Las leyes cambian. Si el Congreso crea o mueve un festivo, abre un issue.

## Seguridad

[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/cristianamad0/festivos-colombia/badge)](https://scorecard.dev/viewer/?uri=github.com/cristianamad0/festivos-colombia)

Cada semana y en cada cambio a `main`, [OpenSSF Scorecard](https://scorecard.dev) revisa las prácticas de seguridad del repositorio: permisos de los workflows, acciones fijadas, dependencias al día y política de seguridad, entre otras. El detalle queda en la pestaña *Security* de GitHub.

Además, [CodeQL](https://codeql.github.com) revisa el código y los workflows en cada pull request, las acciones están fijadas por SHA y [SECURITY.md](SECURITY.md) explica cómo reportar una vulnerabilidad.

## Contribuir

Mira [CONTRIBUTING.md](CONTRIBUTING.md). Ideas: nombres en inglés, festivos de otros países de la región, exportar a iCalendar.

## Licencia

[MIT](LICENSE)

---

## English

Public holidays of Colombia for Java 17+, with no dependencies: every holiday since 1984 under the Ley Emiliani (moved to Monday), including the new 9 July holiday created by Ley 2578 de 2026, plus business-day arithmetic.
