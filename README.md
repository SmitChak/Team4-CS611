## Team4-CS611: Grading Project
A Java-based grading application built with **Java Swing** and **SQLite**. The application allows a professor to manage students, assignments, and grades, with suppor for CSV inpport and export.

**Design:** [UML diagram](https://app.diagrams.net/#G15ATICvKFFo5dZmIzSZLSO5TXoMZh4DR4#%7B%22pageId%22%3A%228IsZvk6G2UmOTZ6YPi0y%22%7D) · [Figma mockups](https://www.figma.com/design/SEI5tilaBBVmcwvCpFJhJr/CS611-Grade-App-Design?node-id=0-1&t=PodoaUGtJRwdJP87-1)

## Table of Contents

1. [Project Structure](#project-structure)
2. [Requirements](#requirements)
3. [To Run](#to-run)
   - [Windows](#windows)
   - [macOS / Linux](#macos--linux)
4. [Database](#database)
5. [CSV Import and Export](#csv-import-and-export)

## [Project Structure](#project-structure)
```text
src/
  ├── gui/              # Frontend classes and Swing components
  ├── models/           # Data models
  │   ├── utilities/    # CSV handling, validation, and helper classes
  │   ├── db/           # Database connection, initialization, and management
  │   └── Main.java     # Application entry point
data/                   # SQLite database and test/import CSV files
doc/                    # Project documentation
lib/                    # External libraries
run.bat                 # Windows startup script
run.sh                  # macOS/Linux startup script
```

## [Requirements](#requirements)

- Java Development Kit (JDK) 8 or later
- SQLite JDBC driver (included in the `lib/` directory)

## [To Run](#to-run)

**[Windows](#windows)**
1. Open Command Prompt (`cmd`).
2. Navigate to the project directory.
3. Run: `run.bat`

**[macOS / Linux](#macos--linux)**
1. Open Terminal.
2. Navigate to the project directory.
3. If needed, make the script executable: `chmod +x run.sh`
4. Run: `./run.sh`

The startup script compiles the Java source files and launches the application.

## [Database](#database)

- The application uses SQLite for data persistence.
- The database file is stored at `data/grading.db`.
- If the database does not exist, the application initializes it automatically on startup.

## [CSV Import and Export](#csv-import-and-export)

The application supports importing and exporting grading data through CSV files. Sample CSV files can be placed in the `data/` directory for testing.
