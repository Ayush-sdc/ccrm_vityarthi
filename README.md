# Campus Course & Records Manager (CCRM)

This is a starter Java SE console application scaffold for the Campus Course & Records Manager assignment.
It includes domain classes, basic services, NIO.2 examples, a CLI stub, and sample CSV test-data.

## How to build
Requirements: JDK 17+, Maven.

Build:
```
mvn clean package
```

Run:
```
java -jar target/ccrm-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Enable assertions:
```
java -ea -jar target/ccrm-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Contents
- `src/main/java/edu/ccrm` - Java source
- `test-data` - sample `students.csv` and `courses.csv`
- `README.md`, `USAGE.md`

This scaffold includes many of the required features in the project spec. Implementations are minimal but runnable; extend them to meet your full assignment requirements.


## Implemented features
- Student CRUD (add/list/update/deactivate)
- Course CRUD (add/list/update/deactivate)
- Enroll/Unenroll, record grades, compute GPA, transcript printing
- Import students/courses from CSV and export/backup (NIO.2)
- CLI menus for all operations
