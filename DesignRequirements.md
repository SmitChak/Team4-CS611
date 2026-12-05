## Design Requirements
The goal of this assignment is creating a grading system that allows an instructor to manage multiple classes, import student and grade data, create weighted assignments, calculate final grades and export end of semester results.

### Project Overview
The Grading System will allow a professor to manage student information and grades across multiple courses and semesters. The system will support CSV importing and exporting, customizable grading scales, weighted assignments, automatic grade calculations and student- [ ]specific adjustments.

Note: * are potential implementations.

### Artifacts
- [Figma](https://www.figma.com/design/SEI5tilaBBVmcwvCpFJhJr/CS611-Grade-App-Design?node-id=0-1)
- [UML](https://app.diagrams.net/#G15ATICvKFFo5dZmIzSZLSO5TXoMZh4DR4#%7B%22pageId%22%3A%228IsZvk6G2UmOTZ6YPi0y%22%7D)

### Functional Requirements
#### A. Login and Authentication
- [ ] The system requires professor to login with email and password.
- [ ] The system will authenticate the professor's login credentials before allowing access.
- [ ] The system will require the professor to login again after being logged out.
- [ ] The system will automatically log out the professor after a period of inactivity (eg. 1 hour).*
- [ ] No student or anyone else but Professor can login.

#### B. Course and Semester Management
- [ ] The system will allow the professor to create and manage multiple coureses.
- [ ] The system will allow the professor to organize courses by current and past semesters.
- [ ] The system will support multiple courses per semester (approximately 2 to 3 classes).
- [ ] The system will allow the professor to view current and previous courses information.
- [ ] The system will allow the professor to modify course information (eg. course name, course number, semester(start/end date)).
- [ ] The system will allow professor to remove students or write notes for students from a course. Any updates to adding students should be done with csv input.

#### C. Student Management
- [ ] The system will allow the professor to import student information through a CSV file.
- [ ] The system will allow professor to add/remove students to a course through the csv input.
- [ ] Each student record will contain name, U Number, and email.
- [ ] The system will allow the professor to add individual notes to student records.
- [ ] The system will display student information, assignment grades and notes within the selected course.
- [ ] The system will display the student final grade and letter grade once professor selects the Calculate button.
- [ ] The system will allow the professor to manually change a student final grade.

#### D. Assignment Management
- [ ] The system will pull in all current graded assignments from the CSV file loaded.
- [ ] The system will allow the professor to assign an assignment type to all assignments.
- [ ] The system will allow the professor to assign weights to each assignment type.
- [ ] The system will categorize assignments by Homework, Midterm, Final, Project, Misc.
- [ ] The system will allow the professor to upload a compliation of assignments throughout the semester.
- [ ] The system will cap a student's recorded grade for an assignment at the maximum possible points. Any bonus points exceeding the assignment's maximum points will be ignored in the regular grade calculation.
- [ ] The system will normalize assignment grades to a scale between 0 and 1 by dividing the student's earned points by the assignment's maximum possible points.
- [ ] The system will use normalized assignment grades to calculate weighted averages for each assignment category.
- [ ] The system will account for multiple part assignments as one. Example, midterm has two parts, both parts should count towards midterm.

#### E. Grade Weight Management
- [ ] The system will allow the professor to assign a weight to each assignment category.
- [ ] All assignment categories must sum up to 100%.
- [ ] The system will require the professor to configure grading weights before calculating final grades.
- [ ] The system will allow the professor to modify category weights during the semester.
- [ ] The system will recalculate student grades when assignment grades or category weights change.
- [ ] The system will allow the professor to reuse grading weights from a previous course.

#### F. Grade Calculation and Customization
- [ ] The system will automatically calculate each student's numerical grade based on assignment scores and category weights.
- [ ] The system will convert numerical grades into letter grades using a customizable grading scale.
- [ ] The system will allow the professor to customize letter- [ ]grade thresholds.
- [ ] The system will allow the professor to adjust a student's final grade (not letter grade, this will be calculated by the app).
- [ ] The system will preserve manual grade adjustments when automatic grade calculations are performed again.

#### G. CSV Import & Export
- [ ] The system will allow the professor to import student information and assignment grades using CSV files.
- [ ] The system will validate imported CSV data before saving it.
- [ ] The system will identify invalid or missing data and notify the professor.
- [ ] The system will allow the professor to review imported information before confirming the import.
- [ ] The system will allow the professor to export all student grades for a course into a CSV file at the end of the semester.
- [ ] The exported CSV will include student identifying information, assignment grades, calculated numerical grades, and final letter grades.
- [ ] The system will store imported data so it can be accessed later without requiring the professor to reupload the original files.

#### H. Data Visualization and Grade Display
- [ ] The system will display student grades in an organized table.
- [ ] <b>[Need to add to Figma as a seperate tab.]</b> The system will provide visual summaries of class performance, such as class average, highest and lowest grades, grade distribution, assignment performance.
- [ ] The system shall update visualizations when grades are modified.
- [ ] The system shall allow the professor to view individual student performance and overall class performance.