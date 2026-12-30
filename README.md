# SmartBudget

A beginner-friendly personal budget and expense tracker built with **Spring Boot 3.5.9**, **Thymeleaf**, **Spring Data JPA**, **MySQL/MariaDB**, **Bootstrap 5**, and **Chart.js**.

## Features

- **Dashboard**: Real-time KPIs (Total Income, Total Expenses, Available Balance, Monthly Budget), 6-month Income vs Expenses bar chart, Expense Category doughnut chart, and Recent Transactions table.
- **Income Management**: Add, edit, delete, filter by month, and view income history.
- **Expense Management**: Add, edit, delete, categorize (10 categories), filter by category/month, and view expense history.
- **Budget Management**: Set overall monthly budgets and category-specific budgets with live progress bars, remaining amounts, and over-budget alerts.
- **Reports**: Yearly financial summary, month-over-month comparison, 12-month bar chart, category-based expense analysis (with budget comparison), and printable view.

## Tech Stack

- **Java** 17
- **Spring Boot** 3.5.9 (Web, Thymeleaf, Data JPA, Validation, DevTools, Test)
- **Database** MySQL / MariaDB (managed via phpMyAdmin / XAMPP)
- **Frontend** HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons, Chart.js 4
- **Build Tool** Apache Maven 3.10.3

## Project Structure

```text
smartbudget/
├── pom.xml
├── application-local.properties.example
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/smartbudget/
    │   │   ├── SmartbudgetApplication.java
    │   │   ├── controller/     # Spring MVC controllers
    │   │   ├── dto/            # View models for dashboard, budgets & reports
    │   │   ├── exception/      # Global error handler & custom exception
    │   │   ├── model/          # JPA entities (Income, Expense, Budget) & ExpenseCategory
    │   │   ├── repository/     # Spring Data JPA repositories
    │   │   └── service/        # Business logic & BigDecimal calculations
    │   └── resources/
    │       ├── application.properties
    │       ├── static/css/style.css
    │       ├── static/js/charts.js
    │       └── templates/      # Thymeleaf HTML views
    └── test/
        └── java/com/smartbudget/
```

## Database Setup (phpMyAdmin / XAMPP)

1. Start **MySQL** in the XAMPP Control Panel.
2. Open **phpMyAdmin** at `http://localhost/phpmyadmin`.
3. Create a database named `smartbudget_db` with collation `utf8mb4_general_ci` (if it does not already exist).
4. Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically creates the `incomes`, `expenses`, and `budgets` tables when the application starts.

## Credentials Configuration (No Secrets in Git)

Do **not** put real database passwords inside `application.properties`. Choose either option below:

### Option A: Local Properties File (Recommended for XAMPP)

Copy the template in the project root (`D:\Projects\SmartBudget\smartbudget\`):

```powershell
Copy-Item application-local.properties.example application-local.properties
```

Edit `application-local.properties` and enter your phpMyAdmin/MySQL credentials:

```properties
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

*(If your local XAMPP user has no password, leave `spring.datasource.password=` empty.)*

`application-local.properties` is excluded from Git by `.gitignore` and stored outside `src/main/resources/` so it is never bundled into a packaged JAR.

### Option B: Environment Variables

Set environment variables before running the app (optional `DB_HOST`, `DB_PORT`, `DB_NAME`, or `DB_URL` overrides are also supported):

```powershell
$env:DB_USERNAME="your_username"
$env:DB_PASSWORD="your_password"
```

## Running the Application

From the Maven project root (`D:\Projects\SmartBudget\smartbudget\`):

```powershell
mvn spring-boot:run
```

Then open your browser at:

```text
http://localhost:8080
```

## Running Tests

- **Run unit & web MVC tests (no live database required):**
  ```powershell
  mvn test "-Dtest=SmartBudgetServiceTests,SmartBudgetControllerTests"
  ```
- **Run full test suite including live MySQL context check (requires credentials configured):**
  ```powershell
  mvn clean test
  ```

## Security & Git Hygiene

- `.env`, `.env.*`, `application-local.properties`, `*.local.properties`, and `*.secret.properties` are ignored via `.gitignore`.
- Before pushing to GitHub, run `git status` and confirm no local credential files are staged.
