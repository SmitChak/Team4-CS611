# Lookup Commands for Database Useage 
## Dashboard
- Get current courses: `DatabaseManager.getCurrentCourses()`
    - Returns: `List<Course>`
    - Includes courses that haven't started yet (anything that hasn't ended).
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
    - Matches on course + assignment name, so saving a name that already exists updates that assignment.
    - Return `-1` if invalid updates.
    - Else, returns `>=0`.
- Edit an assignment (name, max points, type): `DatabaseManager.updateAssignment(Assignment assignment)`
    - The assignment must already have an id.
    - Return `-1` if fail (e.g. the new name is already used in the course).
- Get all assignments for a course: `DatabaseManager.getAllAssignments(Course course)`
    - Return: `List<Assignment>`
- Get an assignment:`DatabaseManager.getAssignment(Assignment assignment)`
    - Returns: `Assignment`
- Delete an assignment and all of its grades: `DatabaseManager.deleteAssignment(Assignment assignment)`
    - Return `-1` if fail.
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
- Delete a student from a course: `DatabaseManager.deleteStudentFromCourse(Enrollment enrollment)`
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

## Grade Scale
- Get a course's grade scale: `DatabaseManager.getGradeScale(Course course)`
    - Returns: `FinalGradeScale`
    - Returns the standard scale (93+ A, 90-92 A-, ...) if none has been saved for the course yet.
    - Returns `null` if the course is invalid.
- Save a course's grade scale: `DatabaseManager.saveGradeScale(FinalGradeScale scale)`
    - Return `-1` if fail.
    - Else, returns `final_grade_scale_id`.
    - Saving again for the same course updates its scale.
- New scale for a course: `new FinalGradeScale(int courseId)`
    - Starts as the standard scale.
- Change a cutoff (then save): `scale.setThreshold(String letter, double minPercent)`
    - Returns `false` if the cutoff is outside 0-100 or out of order with the letters around it.
- Get a letter grade: `scale.getLetterGrade(double percent)`
    - Returns: `String`, e.g. `"A-"`
