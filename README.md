# Turbine

Life Turbo - Spring Boot Multi-Module Project

## Project Structure

This is a multi-module Spring Boot project with the following modules:

```
turbine-parent
├── turbine-common      # Common utilities, models, and shared components
├── turbine-repository  # Data access layer (JPA repositories, entities)
├── turbine-service     # Business logic layer
└── turbine-start       # Application entry point (Web layer)
```

### Module Descriptions

- **turbine-common**: Contains common utilities, DTOs, constants, and shared components used across all modules
- **turbine-repository**: Data access layer with JPA entities, repositories, and database configurations
- **turbine-service**: Business logic layer that orchestrates between repository and web layers
- **turbine-start**: Main application module with Spring Boot application class, REST controllers, and configuration

## Technology Stack

- Java 17
- Spring Boot 3.2.2
- Spring Data JPA
- H2 Database (development)
- MySQL (production-ready configuration included)
- Lombok
- Maven

## Quick Start

### Build the project

```bash
mvn clean install
```

### Run the application

```bash
cd turbine-start
mvn spring-boot:run
```

Or run the main class directly:
```bash
mvn exec:java -pl turbine-start
```

### Access the application

- Application URL: http://localhost:8080/api
- Health Check: http://localhost:8080/api/health
- Actuator: http://localhost:8080/api/actuator/health
- H2 Console: http://localhost:8080/api/h2-console

## Development

### Adding new dependencies

Add dependencies to the parent `pom.xml` under `<dependencyManagement>` section, then include them in the specific module's `pom.xml`.

### Module dependencies

- turbine-start depends on: turbine-common, turbine-service
- turbine-service depends on: turbine-common, turbine-repository
- turbine-repository depends on: turbine-common
- turbine-common has no internal dependencies

## Configuration

Configuration files are located in `turbine-start/src/main/resources/application.yml`

## License

[Your License Here]
