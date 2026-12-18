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

## Promesas y cómo se comprueban

Solo aparece aquí lo que una prueba o el build revisa. Las pruebas de propiedades generan miles de casos al azar con una semilla fija, así que si una falla, el mensaje trae el caso y se repite igual.

| Promesa | Cómo se comprueba |
| --- | --- |
| Cada año tiene 18 festivos (Ley Emiliani), y 19 desde 2026 (Ley 2578 de 2026) | `PropiedadesTest`, en 5.000 años al azar entre 1984 y 2200; los calendarios de 2025, 2026 y 2027 se comparan además fecha por fecha en las pruebas de ejemplo. |
| Los festivos salen ordenados, dentro de su año, y los trasladables caen en lunes | `PropiedadesTest`, en los mismos años. |
| La Pascua cae en domingo, entre el 22 de marzo y el 25 de abril | `PropiedadesTest`. |
| `isHoliday`, `holidayOn` y `on` responden lo mismo | `PropiedadesTest`, con fechas al azar. |
| Sumar N días hábiles cae en un día hábil, y contar entre las dos fechas da N | `PropiedadesTest`, con fechas y cantidades al azar, también hacia atrás. |
| Funciona en Java 17 y 21 | CI compila y corre todas las pruebas en ambas versiones en cada cambio. |
| La cobertura no baja | JaCoCo mide líneas y ramas cubiertas; el build falla si quedan por debajo del piso fijado en `pom.xml`. La cifra de cada ejecución aparece en el resumen del job de CI. |
| Los casos conocidos dan el resultado esperado | 12 pruebas de ejemplo con valores escritos a mano. |

No cubren: festivos que creen leyes futuras; para esos hay que actualizar la librería.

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

What is tested: property-based tests over thousands of random inputs (fixed seed, so any failure can be replayed), plus example tests; CI on Java 17 and 21; a JaCoCo line and branch coverage floor that fails the build if coverage drops. Details in the Spanish table above.
