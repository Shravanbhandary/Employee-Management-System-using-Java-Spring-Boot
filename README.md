# Employee Management System — Spring Boot Mini Project

A full-stack employee CRUD and reporting application built with Java 17, Spring Boot, Spring Data JPA, MySQL, Bootstrap 5, and Vanilla JavaScript.

## 1. Requirements
- JDK 17 or later
- Maven 3.6+
- MySQL 8+
- Internet connection on first run to download Maven dependencies and Bootstrap CDN assets

## 2. Database setup
1. Start MySQL.
2. Run `src/main/resources/schema.sql` in MySQL Workbench or the MySQL command line.
3. The default connection is `localhost:3306`, username `root`, password `root`.
4. If your MySQL credentials differ, edit `src/main/resources/application.properties` or set environment variables:
   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`

Example:
```sql
CREATE DATABASE employee_db;
```

The application uses `spring.jpa.hibernate.ddl-auto=update`; Hibernate will create/update the `employee` table. `schema.sql` is included to show the required schema explicitly.

## 3. Run the project
From this folder:
```bash
mvn clean spring-boot:run
```
Open: <http://localhost:8080/>

To build an executable JAR:
```bash
mvn clean package
java -jar target/employee-management-system-1.0.0.jar
```

## 4. Project architecture
```text
Browser (HTML + Bootstrap + Vanilla JS / fetch)
                    |
                    v
        EmployeeController (REST API)
                    |
                    v
          EmployeeService interface
                    |
                    v
        EmployeeServiceImpl (logic)
                    |
                    v
        EmployeeRepository (JpaRepository)
                    |
                    v
             MySQL employee table
```

## 5. API endpoints

Base URL: `/api/v1/employees`

| Operation | Method | URL | Success |
|---|---|---|---|
| Add employee | POST | `/api/v1/employees` | 201 Created |
| Display all | GET | `/api/v1/employees` | 200 OK |
| Get by ID | GET | `/api/v1/employees/{empNo}` | 200 OK |
| Update | PUT | `/api/v1/employees/{empNo}` | 200 OK |
| Delete | DELETE | `/api/v1/employees/{empNo}` | 204 No Content |
| Prefix report | GET | `/api/v1/employees/reports/prefix?letter=A` | 200 OK |
| Experience report | GET | `/api/v1/employees/reports/experience?years=3` | 200 OK |
| Salary report | GET | `/api/v1/employees/reports/salary?minSalary=25000` | 200 OK |

### Example JSON request
```json
{
  "empName": "Ananya Rao",
  "doj": "2021-06-15",
  "gender": "Female",
  "bsalary": 35000.00
}
```

### Validation and error handling
- Employee name and gender cannot be blank.
- Date of joining is required and cannot be in the future.
- Basic salary must be greater than zero.
- Invalid input returns HTTP 400 with a JSON error message.
- An unknown employee ID returns HTTP 404.

## 6. ID type consistency
The database primary key is MySQL `INT`, and the Java Entity, DTO, Repository, Service, and Controller consistently use `Integer`. This matches the supplied specification. The primary key is generated automatically with `IDENTITY`.

## 7. Screenshots for lab record
After running the project, capture:
1. Home page with employee list.
2. Add employee form and successful record.
3. Edit and delete operations.
4. Prefix, experience, and salary report results.
5. MySQL `SELECT * FROM employee;` output.

## 8. Git suggestions
```bash
git init
git add .
git commit -m "Create employee management Spring Boot REST API"
git commit -am "Add Bootstrap frontend and employee reports"
```
