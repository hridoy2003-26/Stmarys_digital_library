# St Mary's Digital Library System - CPS4005

Java Swing + SQLite project for managing books, members, and borrowing records.

## What is included
- Full CRUD for Books, Members, and Borrow Records
- SQLite database creation and sample data seeding
- Console-based menu interface
- Java Swing GUI with tabs, tables, forms, search, sorting, and filtering
- Input validation and meaningful error messages
- SwingWorker background loading to avoid GUI freezing
- Automatic overdue update feature

## Before running
You need:
1. JDK 22 or newer
2. VS Code or NetBeans
3. SQLite JDBC jar

Download the SQLite JDBC jar from Maven Repository or GitHub releases. Put the jar in this folder:

`lib/sqlite-jdbc.jar`

The file name can also be like `sqlite-jdbc-3.xx.x.x.jar`, because the classpath uses `lib/*`.

## Run in Windows PowerShell
Open the project folder, then run:

```powershell
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" Main
```

## Run console version
```powershell
java -cp "out;lib/*" Main --console
```

## Run in macOS/Linux terminal
```bash
javac -cp "lib/*" -d out src/*.java
java -cp "out:lib/*" Main
```

## Database
When the program starts, it creates `library.db` automatically in the project folder. It also inserts sample records when the books table is empty.

## Important submission note
Do not submit this project blindly. Read the code, run it, take screenshots, add your own small improvements, and write your own final explanation in the report.
