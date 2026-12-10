# Account Persistence & Database Architecture Report

## 1. Executive Summary
The Placement DSA platform has transitioned to an enterprise-grade, persistent database architecture. User accounts, verification tokens, student progress, coding activity, and platform credentials persist permanently across application and server restarts.

## 2. Database Configuration & Environment Variables
The application utilizes Spring Data JPA with MySQL 8 as the primary production database engine, supported by a resilient automated fallback mechanism.

### Configured Datasource (`application.properties`)
```properties
# MySQL 8+ Configuration with Environment Variables & Sensible Defaults
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/placement_dsa_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Schema Persistence Strategy
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.open-in-view=true
```

### Environment Variables
| Variable | Description | Default Fallback |
|---|---|---|
| `DB_URL` | JDBC URL for MySQL database | `jdbc:mysql://localhost:3306/placement_dsa_db?...` |
| `DB_USERNAME` | Database username | `root` |
| `DB_PASSWORD` | Database password | Empty string (`""`) |

## 3. Automated Zero-Downtime Fallback Architecture
To safeguard development workflows when MySQL service is temporarily unavailable or when running rapid CI/CD automated tests:
- `DataSourceConfig.java` implements an active connection probe.
- If MySQL is online at `localhost:3306`, it establishes the primary connection pool using HikariCP.
- If MySQL is unreachable, it logs a clear warning and seamlessly activates a local persistent file database (`./data/placement_dsa_db.mv.db`) in MySQL compatibility mode.
- Automated unit and integration tests utilize an ultra-fast in-memory database (`jdbc:h2:mem:testdb;MODE=MySQL`) via `src/test/resources/application.properties`.

## 4. User Entity Schema
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    college VARCHAR(255),
    degree VARCHAR(255),
    graduation_year INT,
    preferred_language VARCHAR(50) DEFAULT 'Java',
    streak INT DEFAULT 1,
    xp INT DEFAULT 100,
    enabled BOOLEAN NOT NULL DEFAULT FALSE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL
);
```

## 5. Security Verification
- Passwords are encrypted exclusively with `BCryptPasswordEncoder` (strength 10).
- Passwords are never stored or logged in plain text.
- Unique constraints on `email` and `username` prevent duplicate account creation at the database engine level.
