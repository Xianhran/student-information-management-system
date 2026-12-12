# Student Information Management System (SIMS) — Assignment 2

Java application with an embedded Apache Derby database (JDBC).
Same topic as Assignment 1; Project 2 replaces CSV persistence with Derby,
adds a Grade module, and introduces Swing GUI (in progress).

## Requirements
- JDK 11+
- Maven 3.6+

## Build, test, run
    mvn clean compile     # build
    mvn test              # run JUnit 4 tests (in-memory Derby, isolated)
    mvn exec:java         # or run sims.Main from the IDE (CUI menu)

No manual configuration: the database is created automatically at
project1/db/simsdb on first run; tables are created by sims.db.SchemaInitializer.

## Architecture
- model      Student, Course, Enrollment, Grade (plain data classes)
- db         DBManager (singleton, one shared Connection), SchemaInitializer
- repository DAO interfaces + JDBC implementations; all SQL lives here
  (CSV implementations kept as @Deprecated for comparison)
- service    business rules (validation, cascade delete, grade rules)
- ui         CUI menus (temporary; being replaced by Swing GUI in phase 2)

Design patterns: DAO (repository layer), Singleton (DBManager).

## Grade module (new in Assignment 2)
sims.service.GradeService:
- recordGrade(studentId, courseCode, score)   score must be 0-100; student must be enrolled
- getTranscript(studentId)                     all grades of one student
- getCourseAverage(courseCode)                 average; NaN if no grades yet

Deleting a student or course cascades to enrollments AND grades.

## Out of scope
Login/authentication, multi-user concurrency, networking.