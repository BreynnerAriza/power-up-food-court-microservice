<br />
<div align="center">
<h3 align="center">PRAGMA POWER-UP — Food Court Microservice</h3>
  <p align="center">
    Backend microservice responsible for restaurants, menus, dishes, and orders for the Food Court platform, built with Hexagonal Architecture.
  </p>
</div>

### Built With

* ![Java](https://img.shields.io/badge/Java_17-%23ED8B00.svg?style=for-the-badge&logo=java&logoColor=white)
* ![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.2.5-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
* ![Gradle](https://img.shields.io/badge/Gradle-02303A.svg?style=for-the-badge&logo=Gradle&logoColor=white)
* ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)

## Architecture

This service follows **Hexagonal Architecture (Ports & Adapters)** with mirror test packages under `src/test/java`:

```text
src/main/java/com/pragma/powerup
├── application      # DTOs, handlers, MapStruct mappers
├── domain           # Models, exceptions, API/SPI ports, use cases
└── infrastructure   # REST controllers, exception handler, JPA adapters/entities/repositories, config
```

## Getting Started

### Prerequisites

* JDK 17+ [https://jdk.java.net/17/](https://jdk.java.net/17/)
* PostgreSQL [https://www.postgresql.org/download/](https://www.postgresql.org/download/)

### Recommended Tools

* IntelliJ IDEA Community [https://www.jetbrains.com/idea/download/](https://www.jetbrains.com/idea/download/)
* Postman [https://www.postman.com/downloads/](https://www.postman.com/downloads/)

### Installation

1. Clone the repository and enter the project directory:
   ```powershell
   cd power-up-food-court-microservice
   ```
2. Create the PostgreSQL database (`db_food_court`).
3. Ensure the required tables exist (`spring.jpa.hibernate.ddl-auto` is set to `none`).
4. Create a local `.env` file in the project root from `.env.example` (never commit `.env`):
   ```powershell
   Copy-Item .env.example .env
   ```
   Then set your local database credentials:
   ```properties
   DB_URL=jdbc:postgresql://localhost:5432/db_food_court
   DB_USERNAME=your_db_username
   DB_PASSWORD=your_db_password
   ```
   Spring Boot loads `.env` automatically via `spring.config.import: optional:file:.env[.properties]`. In production or CI, provide `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as environment variables.

## Usage

1. Run `FoodCourtMicroserviceApplication` from your IDE or with Gradle:
   ```powershell
   .\gradlew.bat bootRun
   ```
2. Open Swagger UI at [http://localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html).

## Tests & Coverage

Tests use JUnit 5 and Mockito, with JaCoCo reporting and a minimum **80% line coverage** check wired to `check`.

* Run all tests and generate the JaCoCo report:
  ```powershell
  .\gradlew.bat test
  ```
* Run all tests and enforce the minimum coverage threshold:
  ```powershell
  .\gradlew.bat check
  ```
* Open the HTML coverage report at `build/reports/jacoco/test/html/index.html`.
