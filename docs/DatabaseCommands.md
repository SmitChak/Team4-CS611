# Lookup Commands for Database Useage 
## Dashboard
- Get current courses: `DatabaseManager.getCurrentCourses()`
    - Returns: `List<Course>`
- Get past courses: `DatabaseManager.getPastCourses()`
    - Returns: `List<Course>`
- Update a course: `DatabaseManager.updateCourse(Course course)`
    - Return `-1` if SQL operation failed - invalid course update.
    - Else, returns `>=0`.
    - Note: Need an update course button(?)
- Add a course: `DatabaseManager.saveCourse(Course course)`
    - Return `-1` if invalid course updates.
    - Else, returns `>=0`.
- No functionality to delete right now.

## Assignments
- Insert or update assignment: `DatabaseManager.saveAssignment(Assignment assignment)`
    - Note: Prof can only update the assignment_type (enum).
    - All other params must be updated thru spreadsheet.
    - Return `-1` if invalid updates.
    - Else, returns `>=0`.
- Get all assignments for a course: `DatabaseManager.getAllAssignments(Course course)`
    - Return: `List<Assignment>`
- Get an assignment:`DatabaseManager.getAssignment(Assignment assignment)`
    - Returns: `Assignment`
- Delete:
    - Note: Don't have functionality to do so, but we can add if we want.
    - We can set instructions for prof to set assignment_type to `UNASSIGNED` if she doesn't want it to be counted towards the total.
- To set a different weight for assignment type: `Assignment.setAssignmentType(AssignmentType type)`
    - `void`: No response.

## Students
- Insert/update student: Can only be done from spreadsheet. Prof cannot modify in app.
- Get all students in a course: `DatabaseManager.getAllEnrollments(Course course)`
    - Returns: `List<Enrollment>`
    - To use,
    ```
    for (Enrollment enrollment: Enrollments) {
        Student student = enrollment.getStudent()             # This will return Student object.
        String notes = enrollment.getNotes()
    }
    ```
- Get a student in a course: `DatabaseManager.getStudentInCourse(Student student, Course course)`
    - Returns: `Student`
    - Note: I'm not sure if this is necessary. Might not need(???)
- Update student notes: `DatabaseManager.saveEnrollment(Enrollment enrollment)`
    - Return `-1` if fail.

## Grades
- Update grade: `DatabaseManager.saveGrade(Grade grade)`
    - Returns: `-1` if fail.
- Get grades for a student in course: `DatabaseManager.getGradesForStudentInCourse(Student student, Course course)`
    - Returns: `List<Grade>`
- Calculates student final grade: `GradeCalculator.getAverage(Course course, Student student)`
    - Returns: `Double`
- Calculates course average: `GradeCalculator.getClassAverage(Course course`
    - Returns: `Double`
- Return the grade average: Grade.getPercentage()
    - Returns: `Double`