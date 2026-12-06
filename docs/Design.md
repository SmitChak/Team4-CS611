# Grading System Design

The diagrams below are written in [Mermaid](https://mermaid.js.org/), so GitHub renders them directly. They can also be pasted into draw.io (**Arrange → Insert → Mermaid**).

## Class Diagrams

The design is split into three diagrams, one per layer, to keep each one readable.

How to read them:
- Each class's fields and methods appear in the diagram for its own layer. When a class from another layer is referenced, it appears as a name-only box.
- `<<planned>>` marks classes that are in the design but not implemented yet.
- Visibility: `-` private, `+` public, `~` package-private. A trailing `$` means static.
- Getters, setters, and Swing widget fields (buttons, text fields, panels) are left out.

### GUI Layer

Every screen extends `BaseFrame`, which builds the shared BU header and provides styled buttons, labels, and input fields. Navigation between screens is shown in [Screen Flow](#screen-flow).

```mermaid
classDiagram
    class JFrame {
        <<Swing>>
    }

    class BaseFrame {
        <<abstract>>
        -headerPanel: JPanel
        -contentPanel: JPanel
        -title: String
        -width: int
        -height: int
        ~BaseFrame(String title, int width, int height)
        -intializeFrame() void
        ~createHeader(String title, String subtitle) void
        ~createButton(String text) JButton
        ~createLabel(String text) JLabel
        ~createdTextField() JTextField
        ~creatPasswordField() JPasswordField
        ~showMessages(String message) JLabel
        ~setErrorMessage(String message) JLabel
        ~setOKMessage(String message) JLabel
    }

    class LoginFrame {
        ~instructor: Instructor
        ~initializeLoginForm() void
        ~initializeListeners() void
        ~handleLogin() void
        ~showDashboard() void
    }

    class DashboardFrame {
        <<planned>>
        -instructor: Instructor
        +displayCourses() void
        +createCourse() void
        +openCourse(Course course) void
        +logout() void
    }

    class CreateCourseFrame {
        <<planned>>
        +getCourseDetails() void
    }

    class CourseFrame {
        <<planned>>
        -course: Course
        +displayCourseDetails() void
        +manageStudents() void
        +manageAssignments() void
        +manageGrades() void
        +backToDashboard() void
    }

    class AssignmentFrame {
        <<planned>>
        -course: Course
        +displayAssignments() void
        +editAssignment() void
        +deleteAssignment() void
        +editGradeScale() void
    }

    class Instructor
    class Course
    class FileLoader
    class DatabaseManager

    JFrame <|-- BaseFrame
    BaseFrame <|-- LoginFrame
    BaseFrame <|-- DashboardFrame
    BaseFrame <|-- CreateCourseFrame
    BaseFrame <|-- CourseFrame
    BaseFrame <|-- AssignmentFrame

    LoginFrame --> Instructor : authenticates
    DashboardFrame --> Instructor : shows courses for
    CreateCourseFrame ..> Course : creates
    CreateCourseFrame ..> FileLoader : imports CSV
    CourseFrame --> Course : displays and manages
    AssignmentFrame --> Course : edits
    AssignmentFrame ..> DatabaseManager : saves changes
```

### Domain Model

A `Course` owns its assignments, grades, and letter-grade scale. Students can be enrolled in more than one course. Each `Grade` links one student to one assignment.

```mermaid
classDiagram
    class Instructor {
        -userName: String
        -password: String
        +authenticateUser(String userName, String pwd) boolean
    }

    class Course {
        <<planned>>
        -name: String
        -courseNumber: String
        -startDate: Date
        -endDate: Date
        -notes: String
        -categoryWeights: Map~AssignmentType, Double~
        -gradeScale: FinalGradeScale
        +getStudents() List~Student~
        +getAssignments() List~Assignment~
        +getGrades() List~Grade~
        +calculateFinalGrades() void
        +getLetterGrade(Student student) String
    }

    class Student {
        -firstName: String
        -lastName: String
        -uNumber: String
        -email: String
        -note: String
    }

    class Assignment {
        -name: String
        -maxPoints: double
        -type: AssignmentType
    }

    class AssignmentType {
        <<enumeration>>
        INDEPENDENT_ASSIGNMENTS
        MIDTERM
        FINAL
        UNASSIGNED
    }

    class Grade {
        -student: Student
        -assignment: Assignment
        -earnedPoints: double
        +getPercentage() double
    }

    class FinalGradeScale {
        <<planned>>
        -thresholds: Map~String, Double~
        +setThreshold(String letter, double minPercent) void
        +getLetterGrade(double percent) String
    }

    Instructor "1" --> "*" Course : teaches
    Course "*" -- "*" Student : enrolls
    Course "1" *-- "*" Assignment
    Course "1" *-- "*" Grade
    Course "1" *-- "1" FinalGradeScale
    Grade "*" --> "1" Student
    Grade "*" --> "1" Assignment
    Assignment --> AssignmentType
```

### Data and Startup

On startup, `Main` creates the database if needed and loads CSV data. `FileLoader` turns each CSV row into model objects and saves them through `DatabaseManager`. `saveGradeScale()` and `loadGradeScale()` are planned.

```mermaid
classDiagram
    class Main {
        +main(String[] args)$ void
    }

    class FileLoader {
        -students: Map~String, Student~$
        -assignments: Map~String, Assignment~$
        +readCSV(String file)$ void
    }

    class DatabaseConnection {
        -URL: String$
        +getConnection()$ Connection
    }

    class DatabaseInitializer {
        +initialize()$ void
    }

    class DatabaseManager {
        +saveStudent(Student student)$ boolean
        +saveAssignment(Assignment assignment)$ boolean
        +saveGrade(Grade grade)$ boolean
        +saveGradeScale(FinalGradeScale scale)$ boolean
        +loadGradeScale()$ FinalGradeScale
        -executeUpdate(String sql, Object... params)$ boolean
    }

    class LoginFrame
    class Student
    class Assignment
    class Grade

    Main ..> LoginFrame : will open
    Main ..> DatabaseInitializer : initializes DB
    Main ..> FileLoader : loads CSV
    FileLoader ..> Student : creates
    FileLoader ..> Assignment : creates
    FileLoader ..> Grade : creates
    FileLoader ..> DatabaseManager : saves via
    DatabaseInitializer ..> DatabaseConnection : uses
    DatabaseManager ..> DatabaseConnection : uses
```

## Screen Flow

Only `LoginFrame` exists so far. Screens with dashed borders are planned.

```mermaid
flowchart LR
    Main([Main]) -.->|"opens (not wired up yet)"| Login[LoginFrame]
    Login -->|"invalid login: show error"| Login
    Login -->|"valid login"| Dash[DashboardFrame]
    Dash -->|"new course"| Create[CreateCourseFrame]
    Create -->|"course created"| Dash
    Dash -->|"open course"| CourseF[CourseFrame]
    CourseF -->|"assignments and grade scale"| Assign[AssignmentFrame]
    Assign -->|"back"| CourseF
    CourseF -->|"back to dashboard"| Dash
    Dash -->|"log out"| Login

    classDef planned stroke-dasharray: 5 5
    class Dash,Create,CourseF,Assign planned
```
