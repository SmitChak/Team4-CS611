# Grading System Design

This document describes the design of the Grading System following the team's UML class diagram. It explains what each class is for, how the classes relate to each other, and how the professor moves between screens. You can find these features in [DesignRequirements.md](DesignRequirements.md).


## Table of Contents
* [UML Class Diagram](#uml-class-diagram)
* [Overview](#overview)
* [Design Choices](#design-choices)
    * [Design Patterns](#design-patterns)
* [Classes](#classes)
* [Relationships](#relationships)
* [Screen Flow](#screen-flow)

## [UML Class Diagram](#uml-class-diagram)
![UML](grade_assistant_uml.png)
The editable diagram is in [draw.io](https://app.diagrams.net/#G1Gl83-yql2oVCYAx85JZGUKeS29x9qxwQ#%7B%22pageId%22%3A%22integrated-uml%22%7D).

## [Overview](#overview)

The Grading System is a desktop application for a single professor. Its classes fall into three groups:

- **Screens** (`LoginFrame`, `DashboardFrame`, `CreateCourseFrame`, `CourseFrame`, `AssignmentFrame`) refer to the windows the professor works in. `Main` starts the application by creating the login screen.
- **Model classes** (`Instructor`, `Course`, `Student`, `Assignment`, `AssignmentType`, `Grade`, `FinalGradeScale`) represent the information the system handles and the grade calculations.
- **Data classes** (`FileLoader`, `DatabaseConnection`, `DatabaseInitializer`, `DatabaseManager`): reading CSV files and storing data in a SQLite database, so the professor's data is still there the next time the application opens.

`Course` is at the center of the design. Each course holds its students, assignments, grades, and letter-grade scale. The course screens display and edit a course, and the data classes load and save its contents.


## [Design Choices](#design-choices)
### Encapsulation
- Encapsulation is used by protecting different class fields, and allowing access of object fields through getters and setters.
- For example, `Student` has a `firstName`, `lastName`, `UNumber`, and `email`. Other classes can only access student through methods instead of directly accessing these fields
- This protects the internal state of the objects and allows validation to be performed before a field is updated.

### Abstraction
- Abstraction is achieved through by hiding implementation details and exposing functionality that other applications need. This separation is done throughout our `gui` interface, data objects and database.
- For example, the `DatabaseManager` class provides methods like `saveEnrollment()` and `getAllStudents()`. The GUI and application can then use these methods without needing to understand SQL statements or database connection.
- Similarly, the `FileLoader` class handles CSV import and export. Other classes can request information for import/export without having to manage the underlying file reading functionality. This reduces complexity and keeps the application functionalities separate.

### Inheritance
- Inheritance is used in the GUI portion of the application.
- For example, classes such as `DashboardFrame`, `CreateCourseFrame`, and `AssignmentFrame` can inherit common functionality from BaseFrame.
- This avoids redundancy in common window setup code and configurations for shared visual elements.

### Polymorphism
- Polymorphism allows different objects to be treated the same through a common interface while providing their own implementations.
- For example, `RowMapper` interface allows different model types to define how database query results are converted into Java objects (in `DatabaseManager`). A `Student` and `Assignment` object can use the interface, even though each creates a different object.
- This allows for reusability for database query instead of manually creating a separate query for each model.

## Separation of Responsibilities
- `gui/` classes: Displays the frontend code, like screens, collect user input and respond to user input.
- `model/` classes: Represent application data object and contain object behavior and functionalities.
- `db/` classes: Manage database connections, initialization, queries and translation into Java objects.
- `utilities` classes: Handles helper functions, like importing/exporting csv data, and calculating grades.

This allows classes to be separated by their roles and functionalities. For example, the `Course` object stores information related to the course. The `DatabaseManager` is responsible for storing and handling course information. The GUI does not need to understand SQL commands or database connection logic. This will allow the application to be more easier to maintain and grow.

### [Design Patterns](#design-patterns)
#### Data Access Object (DAO)-Style Pattern
- The `DatabaseManager` uses an approach to centralize database operations. It provides methods to insert, delete, update and retrieving data. Other classes interact with these methods instead of executing SQL statements.
- This separates the database access from the rest of the application.

#### Data Mapper Wrapper
- The `RowMapper` interface converts database query results into Java objects to be used in the gui.
- For example, a `COURSE_MAPPER` will read the ResultSet and create a `Course` object. The `STUDENT_MAPPER` will do the same, but create a `Student` object. This separates the responsibility of converting database records into objects from the SQL queries itself.

### Model-View-Controller Design
- It separates the responsibilities of the user interface, application data and application operations.
- `Model`: Classes such as `Student`, `Course`, etc. that represents Java objects for the application.
- `View`: Swing classes such as `LoginFrame`, `AssignmentFrame`, etc. that display information and provides ability for user interaction and input.
- `Controller`: Utilities classes and `DatabaseManager` validates data and sends queries in between the view and model.


## [Classes](#classes)

### Screens

#### Main

The entry point of the application. It creates the `LoginFrame`, the first screen the professor sees.

#### LoginFrame

The sign-in screen. Only the professor can sign in.

- `instructor`: the instructor whose credentials are checked.
- `authenticate()`: checks the email and password the professor entered against the `Instructor`. If they match, the `DashboardFrame` opens.

#### DashboardFrame

The home screen after signing in, where the professor chooses what to do next.

- `instructor`: the signed-in professor.
- `displayCourses()`: lists the professor's current and past courses.
- `createCourse()`: opens the `CreateCourseFrame`.
- `openCourse()`: opens the `CourseFrame` for the selected course.
- `logout()`: signs the professor out and returns to the login screen.

#### CreateCourseFrame

The form for adding a new course.

- `getCourseDetails()`: collects the course information the professor enters, such as the course name, course number, and start and end dates.

The screen uses `FileLoader` to import the course's students and grades from a CSV file, then creates the new `Course`. Afterwards, the professor returns to the `DashboardFrame`, where the new course appears in the list.

#### CourseFrame

The main screen for working with one course.

- `course`: the course being viewed.
- `displayCourseDetails()`: shows the course's information.
- `manageStudents()`: lets the professor view students, remove them, and write notes about them. New students are added by importing a CSV file.
- `manageAssignments()`: opens the `AssignmentFrame`.
- `manageGrades()`: shows students' grades, calculates final grades, and lets the professor adjust a student's final grade.
- `backToDashboard()`: returns to the `DashboardFrame`.

#### AssignmentFrame

Where the professor manages a course's assignments and letter-grade scale.

- `course`: the course whose assignments are shown.
- `fileLoader`: used to save changes.
- `displayAssignment()`: shows the course's assignments.
- `editAssignment()`: changes an assignment's details, such as its type and weight.
- `deleteAssignment()`: removes an assignment.
- `editGradeScale()`: changes the letter-grade cutoffs in the course's `FinalGradeScale`.

When the professor is done, they return to the `CourseFrame`.

### Model Classes

#### Instructor

The professor who uses the system. It stores the login credentials, `email` and `password`, that `LoginFrame` checks.

#### Course

One course taught in one semester.

- `name`, `courseNum`: the course's name and number.
- `startDate`, `endDate`: when the course runs, which places it in a current or past semester.
- `notes`: the professor's notes about the course.
- `getStudents()`, `getAssignments()`, `getGrades()`: return the course's students, assignments, and grades.
- `calculateFinalGrades()`: computes each student's final grade from their assignment grades and the assignment weights.
- `getLetterGrade()`: converts a final grade into a letter using the course's `FinalGradeScale`.

#### Student

A student object.

- `firstName`, `lastName`, `email`: the student's name and email address.
- `UIN`: the student's university ID number.


#### Enrollment

It correlates a student to a course.

- `Student`: The student in a course.
- `Course`: The course itself.
- `notes`: notes the professor writes about the student.

#### Assignment

A graded piece of work in a course.

- `name`: the assignment's name.
- `assignmentType`: its category, from `AssignmentType`.
- `maxPoints`: the number of points possible.
- `weight`: how much the assignment counts toward the final grade.

#### AssignmentType

An enumeration of assignment categories. The current categories are Independent_Assignments, Midterm, Final, from the design requirements.

#### Grade

One student's score on one assignment.

- `student`, `assignment`: whose score it is, and for which assignment.
- `pointsEarned`: the points the student received.
- `calculatePercentage()`: returns the points earned as a percentage of the assignment's `maxPoints`.

#### FinalGradeScale

The letter-grade scale for a course.

- `thresholds`: maps each letter grade to the minimum percentage needed to earn it.
- `setThreshold()`: changes the cutoff for one letter.
- `getLetterGrade()`: returns the letter for a final percentage.

The default is the standard scale:

| Letter | Percentage |
|---|---|
| A | 93 and above |
| A- | 90–92 |
| B+ | 87–89 |
| B | 83–86 |
| B- | 80–82 |
| C+ | 77–79 |
| C | 73–76 |
| C- | 70–72 |
| D+ | 67–69 |
| D | 63–66 |
| D- | 60–62 |
| F | below 60 |

Percentages are rounded to the nearest whole number before the lookup, so 89.5 earns an A-. A percentage exactly on a cutoff earns that letter, and totals above 100 (from bonus points) earn the top letter. When the professor changes a cutoff, it must stay between 0 and 100 and in order with the letters above and below it. F always starts at 0, so every grade receives a letter. The scale is saved in the database, so the professor's changes are kept between sessions.

### Data Classes

#### FileLoader

Reads CSV files of student and grade data.

- `parseCsv()`: reads each row of a CSV file. A row holds a student's name, ID, and email, an assignment name, and the score as points earned out of points possible. Each row becomes `Student`, `Assignment`, and `Grade` objects, which are passed to `DatabaseManager` to be stored.
- `exportFinalGrades()`: exports student roster in course with their final grade average and letter grade.

#### DatabaseConnection

Connects the application to its SQLite database.

- `URL`: the location of the database file.
- `getConnection()`: opens a connection to the database.

#### DatabaseInitializer

- `initialize()`: creates the database tables when the application starts.

#### DatabaseManager

Saves the application's data to the database.

- `saveStudent()`, `saveAssignment()`, `saveGrade()`: store a student, an assignment, or a grade.
- `executeUpdate()`: the shared helper that runs each database update.
- `saveGradeScale()`, `getGradeScale()`: save a course's letter-grade scale and load it back. If no scale has been saved for the course yet, `getGradeScale()` returns the standard scale.

<!-- TODO(Ian): these two methods aren't on the team diagram yet. Add them to the DatabaseManager box in draw.io and re-export the PNG. -->

## [Relationships](#relationships)

- **A course contains its contents.** A `Course` holds many `Assignment`s, many `Grade`s, and exactly one `FinalGradeScale`. These belong to the course.
- **Students and courses are many-to-many.** A course has many students, and a student can take more than one course.
- **A grade links a student to an assignment.** Each `Grade` refers to one `Student` and one `Assignment`.
- **Each assignment has a type** from `AssignmentType`.
- **Screens hold what they work on.** `LoginFrame` and `DashboardFrame` hold the `Instructor`. `CourseFrame` and `AssignmentFrame` hold the `Course`.
- **Screens use the data classes.** `CreateCourseFrame` creates a `Course` and imports its data with `FileLoader`. `AssignmentFrame` saves its changes through `FileLoader`.
- **Data flows into the database.** `FileLoader` passes what it reads to `DatabaseManager`. `DatabaseConnection` provides the connections used by `DatabaseInitializer`, which sets up the tables, and `DatabaseManager`, which writes to them.

## From Scores to Letter Grades

1. Each `Grade` converts the points earned into a percentage of the assignment's maximum points (`calculatePercentage()`).
2. `Course.calculateFinalGrades()` combines each student's assignment percentages, using each assignment's `weight`, into a final percentage.
3. If the professor adjusts a student's final grade, the adjusted percentage is used from here on.
4. `Course.getLetterGrade()` passes the final percentage to the course's `FinalGradeScale`, which returns the letter grade.

## [Screen Flow](#screen-flow)

```mermaid
flowchart LR
    Main([Main]) -->|"creates"| Login[LoginFrame]
    Login -->|"opens after login"| Dash[DashboardFrame]
    Dash -->|"opens"| Create[CreateCourseFrame]
    Dash -->|"opens selected course"| CourseF[CourseFrame]
    CourseF -->|"opens"| Assign[AssignmentFrame]
    Create -.->|"after creating"| Dash
    CourseF -.->|"backToDashboard()"| Dash
    Assign -.->|"back"| CourseF
    Dash -.->|"logout()"| Login
```

1. **Start.** `Main` creates the `LoginFrame`.
2. **Sign in.** The professor enters their email and password. If `authenticate()` accepts them, the `DashboardFrame` opens. Otherwise, the professor stays on the login screen.
3. **Dashboard.** The professor sees their courses and can:
   - create a course, which opens the `CreateCourseFrame`;
   - open a course, which opens the `CourseFrame`;
   - log out, which returns to the `LoginFrame`.
4. **Create a course.** The professor enters the course details and imports a CSV file of students and grades, and the new course is created. The professor then returns to the dashboard, where the new course appears.
5. **Course screen.** Shows the course's details, students, assignments, and grades. From here the professor can manage students and grades, open the `AssignmentFrame`, or go back to the dashboard.
6. **Assignments.** The professor views, edits, and deletes assignments, and edits the grade scale. Changes are saved through `FileLoader`. When finished, the professor returns to the course screen.
