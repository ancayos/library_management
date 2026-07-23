# Library Management — Domain Core

Núcleo de dominio puro en Java para un **sistema de préstamos de biblioteca**: modela la
creación, renovación y devolución de préstamos de libros, aplicando reglas de negocio
(límite de préstamos activos, disponibilidad de ejemplares, renovaciones y multas por
atraso) sin depender de frameworks ni de una base de datos física.

> **Hito 1** — Este entregable corresponde exclusivamente al *Core de Entidades de Dominio
> Puro*, su *Suite Automatizada (JUnit 5 + Mockito)* y su *Cobertura de Código (JaCoCo)*.
> No incluye capa web, persistencia real ni frameworks: eso se aborda en hitos posteriores.

---

## 🏛 Arquitectura

Este proyecto implementa un **Core de Entidades Puro** siguiendo los principios de
**Clean Architecture / Puertos y Adaptadores (Hexagonal)**:

- El paquete `domain` contiene **únicamente Java puro**: entidades, políticas de negocio,
  excepciones y servicios de aplicación. Ninguna clase depende de Spring, JPA, JDBC,
  HTTP ni ningún otro framework.
- Las dependencias hacia el exterior (persistencia) se modelan como **interfaces (puertos)**:
  `BookRepository` y `LoanRepository`. Estas interfaces viven dentro del dominio, pero sus
  implementaciones concretas (adaptadores JPA, en memoria, etc.) se construirán en hitos
  posteriores.
- Toda dependencia externa se **inyecta por constructor** (ver `LoanService`), nunca
  mediante anotaciones de un framework (`@Autowired`, `@Service`, etc.).

```
com.library.loan.domain
├── model         → Entidades: Book, Member, Loan, LoanStatus
├── policy         → Regla de negocio pura: LoanPolicy (duración, renovaciones, multas)
├── exception      → Excepciones de negocio personalizadas
├── repository     → Puertos (interfaces) de persistencia: BookRepository, LoanRepository
└── service        → Servicio de dominio orquestador: LoanService
```

### Glosario técnico (Ubiquitous Language)

| Término (inglés, usado en el código) | Significado en el dominio |
|---|---|
| `Book`               | Libro del catálogo, con copias totales y disponibles |
| `Member`              | Socio de la biblioteca que puede solicitar préstamos |
| `Loan`                | Préstamo de un libro a un socio, con su ciclo de vida |
| `LoanStatus`          | Estado del préstamo: `ACTIVE`, `RETURNED` |
| `LoanPolicy`          | Política de negocio: duración, renovaciones máximas, multa diaria |
| `checkOutCopy()`      | Reserva una copia física del libro |
| `returnCopy()`        | Libera una copia física del libro |
| `renew()`             | Extiende la fecha de vencimiento de un préstamo |
| `returnBook()`        | Registra la devolución y calcula la multa si corresponde |
| `LoanService`         | Servicio de dominio que orquesta los casos de uso |
| `BookRepository` / `LoanRepository` | Puertos de persistencia (interfaces) |

### Excepciones de negocio

| Excepción | Se lanza cuando... |
|---|---|
| `BookNotAvailableException` | El libro no existe o no tiene copias disponibles |
| `InactiveMemberException` | Un socio inactivo intenta solicitar un préstamo |
| `LoanLimitExceededException` | El socio ya tiene el máximo de préstamos activos permitidos |
| `RenewalLimitExceededException` | El préstamo ya alcanzó el máximo de renovaciones |
| `OverdueLoanException` | Se intenta renovar un préstamo vencido |
| `LoanNotFoundException` | El identificador de préstamo no existe |

---

## 🧪 Suite de Pruebas

La suite está construida con **JUnit 5** y **Mockito Core**, siguiendo estrictamente el
patrón **AAA (Arrange, Act, Assert)** en cada test, con comentarios que delimitan cada fase.

- **Entidades puras (`Book`, `Member`, `Loan`) y `LoanPolicy`**: probadas de forma directa,
  sin dobles de prueba, ya que no tienen dependencias externas.
- **`LoanService`**: probado con **Mockito** (`@Mock`, `@ExtendWith(MockitoExtension.class)`),
  simulando `BookRepository` y `LoanRepository` para lograr **aislamiento total** del
  servicio respecto a la persistencia. La inyección de estas dependencias se realiza por
  constructor.
- Todas las reglas de negocio están cubiertas con `assertThrows` sobre las excepciones
  personalizadas correspondientes.

Ejemplo de estructura AAA usada en todos los tests:

```java
@Test
void renew_beyondRenewalLimit_throwsRenewalLimitExceededException() {
    // Arrange
    Loan loan = new Loan("L-001", book, member, loanDate, policy);
    loan.renew(loanDate.plusDays(1), policy);

    // Act / Assert
    assertThrows(RenewalLimitExceededException.class,
            () -> loan.renew(loanDate.plusDays(2), policy));
}
```

### Resumen de la suite

| Clase de test | Foco | Técnica |
|---|---|---|
| `BookTest` | Validaciones, check-out/return de copias | JUnit 5 puro |
| `MemberTest` | Validaciones, activar/desactivar socio | JUnit 5 puro |
| `LoanPolicyTest` | Vencimiento, renovación, cálculo de multa | JUnit 5 puro |
| `LoanTest` | Ciclo de vida completo del préstamo | JUnit 5 puro |
| `LoanServiceTest` | Orquestación de casos de uso | JUnit 5 + Mockito |

---

## 💯 Cobertura de Código (JaCoCo)

El `pom.xml` configura el plugin `jacoco-maven-plugin` con:

- Instrumentación automática (`prepare-agent`) al correr los tests.
- Generación de reporte HTML en la fase `test`.
- Un **gate de verificación (`check`)** en la fase `verify` que **falla el build** si la
  cobertura de `LINE` o `BRANCH` cae por debajo del **100%**, garantizando que no queden
  caminos condicionales sin proteger.

---

## ▶️ Comandos de Ejecución

Requisitos: **Java 17+** y **Maven 3.8+**.

```bash
# Clonar el repositorio
git clone <URL_DEL_REPOSITORIO>
cd library-loan-management

# Correr la suite de tests
mvn clean test

# Generar el reporte de cobertura y validar el 100%
mvn clean verify
```

Si el build de `mvn clean verify` termina en `BUILD SUCCESS`, la cobertura de 100% en
líneas y ramas quedó verificada automáticamente por el gate de JaCoCo.

### 📍 Ruta de Evidencia

Una vez ejecutado `mvn clean verify` (o `mvn jacoco:report`), abre el reporte HTML en:

```
target/site/jacoco/index.html
```

Allí se puede navegar paquete por paquete y confirmar que `com.library.loan.domain.*`
está marcado en verde al 100% tanto en cobertura de líneas como de ramas.

---

## 📂 Estructura completa del repositorio

```
library_management/
├── pom.xml
├── README.md
├── .gitignore
└── src
    ├── main/java/com/library/loan/domain
    │   ├── model/
    │   │   ├── Book.java
    │   │   ├── Member.java
    │   │   ├── Loan.java
    │   │   └── LoanStatus.java
    │   ├── policy/
    │   │   └── LoanPolicy.java
    │   ├── exception/
    │   │   ├── BookNotAvailableException.java
    │   │   ├── InactiveMemberException.java
    │   │   ├── LoanLimitExceededException.java
    │   │   ├── RenewalLimitExceededException.java
    │   │   ├── OverdueLoanException.java
    │   │   └── LoanNotFoundException.java
    │   ├── repository/
    │   │   ├── BookRepository.java
    │   │   └── LoanRepository.java
    │   └── service/
    │       └── LoanService.java
    └── test/java/com/library/loan/domain
        ├── model/
        │   ├── BookTest.java
        │   ├── MemberTest.java
        │   └── LoanTest.java
        ├── policy/
        │   └── LoanPolicyTest.java
        └── service/
            └── LoanServiceTest.java
```
