
package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import models.Assignment;
import models.AssignmentType;
import models.Course;
import models.Enrollment;
import models.FinalGradeScale;
import models.Grade;
import models.GradebookWeight;
import models.Student;
import utilities.Validator;

/**
 * Handles database queries.
 */
public class DatabaseManager {

    // ==========================================
    // ROW MAPPERS
    // ==========================================

    private static final RowMapper<GradebookWeight> GRADEBOOK_WEIGHT_MAPPER = rs -> {
        GradebookWeight weights = new GradebookWeight();

        AssignmentType type = AssignmentType.valueOf(rs.getString("assignment_type"));
        weights.setWeightType(type, rs.getDouble("weight"));

        return weights;
    };

    private static final RowMapper<Course> COURSE_MAPPER = rs -> { 
        int courseId = rs.getInt("course_id");
        GradebookWeight weights = getGradebookWeight(courseId);
        return new Course(
            rs.getInt("course_id"),
            rs.getString("name"),
            rs.getString("course_num"),
            rs.getString("start_date") != null
                ? LocalDate.parse(rs.getString("start_date")) : null,
            rs.getString("end_date") != null
                ? LocalDate.parse(rs.getString("end_date")) : null,
            rs.getString("notes"),
            weights
        );
    };

    private static final RowMapper<Student> STUDENT_MAPPER = rs -> new Student(
        rs.getInt("student_id"),
        rs.getString("first_name"),
        rs.getString("last_name"),
        rs.getString("u_number"),
        rs.getString("email")
    );

    private static final RowMapper<Assignment> ASSIGNMENT_MAPPER = rs -> {
        Course course = COURSE_MAPPER.mapRow(rs);

        return new Assignment(
            rs.getInt("assignment_id"),
            rs.getString("assignment_name"),
            course,
            rs.getDouble("max_points"),
            AssignmentType.valueOf(rs.getString("type"))
        );
    };

    private static final RowMapper<Grade> GRADE_MAPPER = rs -> {
        Student student = STUDENT_MAPPER.mapRow(rs);
        Assignment assignment = ASSIGNMENT_MAPPER.mapRow(rs);

        return new Grade(
            rs.getInt("grade_id"),
            student,
            assignment,
            rs.getDouble("earned_points")
        );
    };

    private static final RowMapper<Enrollment> ENROLLMENT_MAPPER = rs -> {
        Course course = COURSE_MAPPER.mapRow(rs);
        Student student = STUDENT_MAPPER.mapRow(rs);
        return new Enrollment(
            rs.getInt("enrollment_id"),
            course,
            student,
            rs.getString("notes")
        );
    };

    // One grade scale row: letter -> minimum percentage
    private static final RowMapper<Map.Entry<String, Double>> THRESHOLD_MAPPER = rs ->
        new AbstractMap.SimpleEntry<String, Double>(
            rs.getString("letter"),
            rs.getDouble("min_percent")
        );


    // ==========================================
    // COURSE METHODS
    // ==========================================
    /**
     * Saves a new course and return course_id.
     * @param course            The course to be saved.
     * @return                  course_id
     */
    public static int saveCourse(Course course) {

        if (!Validator.isValidCourse(course)) {
            System.out.println("Invalid course information.");
            return -1;
        }

        String sql =
            "INSERT INTO Courses " +
            "(name, course_num, start_date, end_date, notes) " +
            "VALUES (?, ?, ?, ?, ?)";

        int course_id = executeInsert(
            sql,
            course.getName(),
            course.getCourseNum(),
            course.getStartDate().toString(),
            course.getEndDate().toString(),
            course.getNotes()
        );

        course.setCourseId(course_id);
        int weightsSaved = saveGradebookWeights(course);
        if (weightsSaved == -1) {
            System.out.println("Failed to save course weights");
            return -1;
        }
        return course_id;
    }

    /**
     * Saves all assignment weights associated with a course.
     * @param course            The course whose weights will be saved.
     * @return                  Number of weights successfully inserted, or -1 if an insert fails.
     */
    public static int saveGradebookWeights(Course course) {

        String insertSql =
            "INSERT INTO GradebookWeights " +
            "(course_id, assignment_type, weight) " +
            "VALUES (?, ?, ?) " +
            "ON CONFLICT(course_id, assignment_type) DO UPDATE SET " +
            "weight = excluded.weight";

        String selectSql =
            "SELECT weight_id FROM GradebookWeights " +
            "WHERE course_id = ? AND assignment_type = ?";

        Map<AssignmentType, Double> weights = course.getGradebookWeight().getWeights();

        int count = 0;
        for (Map.Entry<AssignmentType, Double> entry : weights.entrySet()) {

            int id = executeUpsertAndGetId(
                insertSql,
                new Object[] {
                    course.getCourseId(),
                    entry.getKey().name(),
                    entry.getValue()
                },
                selectSql,
                new Object[] {
                    course.getCourseId(),
                    entry.getKey().name()
                }
            );

            if (id == -1) return -1;
            count++;
        }

        return count;
    }

    public static GradebookWeight getGradebookWeight(int courseId) {
        String sql =
            "SELECT assignment_type, weight " +
            "FROM GradebookWeights " +
            "WHERE course_id = ?";
        
        GradebookWeight weights = new GradebookWeight();

        List<GradebookWeight> results = executeQuery(
            sql,
            GRADEBOOK_WEIGHT_MAPPER,
            courseId
        );

        for (GradebookWeight result: results) {
            weights.setAllWeightType(result);
        }
        return weights;
    }


    /**
     * Update a course.
     * @param course        The course to be updated.
     * @return              The # of params being updated.
     */
    public static int updateCourse(Course course) {

        if (!Validator.isValidCourse(course) || course.getCourseId() <= 0) {
            System.out.println("Invalid course information.");
            return -1;
        }

        String sql =
            "UPDATE Courses SET " +
            "name = ?, " +
            "course_num = ?, " +
            "start_date = ?, " +
            "end_date = ?, " +
            "notes = ? " +
            "WHERE course_id = ?";

        return executeUpdate(
            sql,
            course.getName(),
            course.getCourseNum(),
            course.getStartDate().toString(),
            course.getEndDate().toString(),
            course.getNotes(),
            course.getCourseId()
        );
    }

    public static List<Course> getCurrentCourses() {
        String sql =
            "SELECT * FROM Courses " +
            "WHERE start_date <= ? AND end_date >= ? " +
            "ORDER BY start_date DESC";

        String today = LocalDate.now().toString();

        return executeQuery(
            sql,
            COURSE_MAPPER,
            today,
            today
        );
    }

    public static List<Course> getPastCourses() {
        String sql =
            "SELECT * FROM Courses " +
            "WHERE end_date < ? " +
            "ORDER BY start_date DESC";

        return executeQuery(
            sql,
            COURSE_MAPPER,
            LocalDate.now().toString()
        );
    }

    public static Course getCourse(Course course) {
        if (course == null || course.getCourseId() <= 0) {
            return null;
        }

        String sql =
            "SELECT * FROM Courses WHERE course_id = ?";

        List<Course> results = executeQuery(
            sql,
            COURSE_MAPPER,
            course.getCourseId()
        );

        return firstOrNull(results);
    }

    // TODO: Need to figure out how to delete all corresponding data (enrollments, assignments).
    // public static int deleteCourse(Course course) {

    //     if (course == null || course.getCourseId() <= 0) {
    //         System.out.println("Invalid course ID.");
    //         return -1;
    //     }

    //     String sql =
    //         "DELETE FROM Courses WHERE course_id = ?";

    //     return executeUpdate(sql, course.getCourseId());
    // }


    // ==========================================
    // STUDENT METHODS
    // ==========================================

    /**
     * Insert or update a student in db.
     * @param student       The student to be inserted.
     * @return              The student_id
     */
    public static int saveStudent(Student student) {

        if (!Validator.isValidStudent(student)) {
            System.out.println("Invalid student information.");
            return -1;
        }

        String insertSql =
            "INSERT INTO Students " +
            "(u_number, first_name, last_name, email) " +
            "VALUES (?, ?, ?, ?) " +
            "ON CONFLICT(u_number) DO UPDATE SET " +
            "first_name = excluded.first_name, " +
            "last_name = excluded.last_name, " +
            "email = excluded.email";

        String selectSql =
            "SELECT student_id FROM Students WHERE u_number = ?";

        int id = executeUpsertAndGetId(
            insertSql,
            new Object[] {
                student.getuNumber(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail()
            },
            selectSql,
            new Object[] {
                student.getuNumber()
            }
        );

        
        student.setStudentId(id);
        return id;
    }


    /**
     * Get students object list in course.
     * @param course            The course object. 
     * @return                  List of student objects.
     */
    public static List<Student> getAllStudents(Course course) {

        if (course == null || course.getCourseId() <= 0) {
            return new ArrayList<>();
        }

        String sql =
            "SELECT Students.* " +
            "FROM Students " +
            "JOIN Enrollments " +
            "ON Students.student_id = Enrollments.student_id " +
            "WHERE Enrollments.course_id = ?";


        return executeQuery(
            sql,
            STUDENT_MAPPER,
            course.getCourseId()
        );
    }

    /**
     * Get students with their notes for course.
     * @param course            The course object.
     * @return                  List of student with notes field in course.
     */
    public static List<Enrollment> getAllEnrollments(Course course) {

        if (course == null || course.getCourseId() <= 0) {
            return new ArrayList<>();
        }

        String sql =
            "SELECT Students.*, " +
            "Enrollments.enrollment_id, " +
            "Enrollments.notes AS notes, " +
            "Courses.* " +
            "FROM Students " +
            "JOIN Enrollments " +
            "ON Students.student_id = Enrollments.student_id " +
            "JOIN Courses " +
            "ON Enrollments.course_id = Courses.course_id " +
            "WHERE Enrollments.course_id = ?";


        return executeQuery(
            sql,
            ENROLLMENT_MAPPER,
            course.getCourseId()
        );
    }

    public static Student getStudentInCourse(Student student, Course course) {

        if (student == null || course == null || student.getStudentId() <= 0 || course.getCourseId() <= 0) {
            return null;
        }

        String sql =
            "SELECT Students.* " +
            "FROM Students " +
            "JOIN Enrollments " +
            "ON Students.student_id = Enrollments.student_id " +
            "WHERE Students.student_id = ? " +
            "AND Enrollments.course_id = ?";

        List<Student> results = executeQuery(
            sql,
            STUDENT_MAPPER,
            student.getStudentId(),
            course.getCourseId()
        );

        return firstOrNull(results);
    }


    // ==========================================
    // ASSIGNMENT METHODS
    // ==========================================

    /**
     * Inserts or updates an assignment.
     * @param assignment        The assignment object.
     * @return                  assignment_id
     */
    public static int saveAssignment(Assignment assignment) {

        if (!Validator.isValidAssignment(assignment)) {
            System.out.println("Invalid assignment information.");
            return -1;
        }

        String insertSql =
            "INSERT INTO Assignments " +
            "(assignment_name, course_id, max_points, type) " +
            "VALUES (?, ?, ?, ?) " +
            "ON CONFLICT(course_id, assignment_name) DO UPDATE SET " +
            "max_points = excluded.max_points, " +
            "type = excluded.type";

        String selectSql =
            "SELECT assignment_id FROM Assignments " +
            "WHERE course_id = ? AND assignment_name = ?";

        int id = executeUpsertAndGetId(
            insertSql,
            new Object[] {
                assignment.getAssignmentName(),
                assignment.getCourse().getCourseId(),
                assignment.getMaxPoints(),
                assignment.getAssignmentType().name()
            },
            selectSql,
            new Object[] {
                assignment.getCourse().getCourseId(),
                assignment.getAssignmentName()
            }
        );

        assignment.setAssignmentId(id);
        return id;
    }

    public static List<Assignment> getAllAssignments(Course course) {

        if (course == null || course.getCourseId() <= 0) {
            return new ArrayList<>();
        }

        String sql =
            "SELECT Assignments.*, " +
            "Courses.course_id, Courses.name, Courses.course_num, " +
            "Courses.start_date, Courses.end_date, Courses.notes " +
            "FROM Assignments " +
            "JOIN Courses " +
            "ON Assignments.course_id = Courses.course_id " +
            "WHERE Assignments.course_id = ?";

        return executeQuery(
            sql,
            ASSIGNMENT_MAPPER,
            course.getCourseId()
        );
    }

    public static Assignment getAssignment(Assignment assignment) {

        if (assignment == null ||
            assignment.getAssignmentId() <= 0) {

            return null;
        }

        String sql =
            "SELECT Assignments.*, " +
            "Courses.course_id, Courses.name, Courses.course_num, " +
            "Courses.start_date, Courses.end_date, Courses.notes " +
            "FROM Assignments " +
            "JOIN Courses " +
            "ON Assignments.course_id = Courses.course_id " +
            "WHERE Assignments.assignment_id = ?";

        List<Assignment> results = executeQuery(
            sql,
            ASSIGNMENT_MAPPER,
            assignment.getAssignmentId()
        );

        return firstOrNull(results);
    }


    // ==========================================
    // ENROLLMENT METHODS
    // ==========================================

    /**
     * Enrolls a student in a course, or update notes if enrollment exists.
     * @param enrollment            The enrollment object
     * @return                      enrollment_id
     */
    public static int saveEnrollment(Enrollment enrollment) {

        if (!Validator.isValidEnrollment(enrollment)) {
            System.out.println("Invalid enrollment information.");
            return -1;
        }

        String insertSql =
            "INSERT INTO Enrollments " +
            "(course_id, student_id, notes) " +
            "VALUES (?, ?, ?) " +
            "ON CONFLICT(course_id, student_id) DO UPDATE SET " +
            "notes = excluded.notes";

        String selectSql =
            "SELECT enrollment_id FROM Enrollments " +
            "WHERE course_id = ? AND student_id = ?";

        int id = executeUpsertAndGetId(
            insertSql,
            new Object[] {
                enrollment.getCourse().getCourseId(),
                enrollment.getStudent().getStudentId(),
                enrollment.getNotes()
            },
            selectSql,
            new Object[] {
                enrollment.getCourse().getCourseId(),
                enrollment.getStudent().getStudentId()
            }
        );

        if (id > 0) {
            enrollment.setEnrollmentId(id);
        }

        return id;
    }


    // ==========================================
    // GRADE METHODS
    // ==========================================

    /**
     * Save or update a student grade for an assignment.
     * @param grade         The grade object
     * @return              grade_id
     */
    public static int saveGrade(Grade grade) {

        if (!Validator.isValidGrade(grade)) {
            System.out.println("Invalid grade information.");
            return -1;
        }

        String insertSql =
            "INSERT INTO Grades " +
            "(student_id, assignment_id, earned_points) " +
            "VALUES (?, ?, ?) " +
            "ON CONFLICT(student_id, assignment_id) DO UPDATE SET " +
            "earned_points = excluded.earned_points";

        String selectSql =
            "SELECT grade_id FROM Grades " +
            "WHERE student_id = ? AND assignment_id = ?";

        int id = executeUpsertAndGetId(
            insertSql,
            new Object[] {
                grade.getStudent().getStudentId(),
                grade.getAssignment().getAssignmentId(),
                grade.getEarnedPoints()
            },
            selectSql,
            new Object[] {
                grade.getStudent().getStudentId(),
                grade.getAssignment().getAssignmentId()
            }
        );

        if (id > 0) {
            grade.setGradeId(id);
        }

        return id;
    }

    public static List<Grade> getGradesForStudentInCourse(
            Student student, Course course) {

        if (student == null || course == null ||
            student.getStudentId() <= 0 ||
            course.getCourseId() <= 0) {

            return new ArrayList<>();
        }

        String sql =
            "SELECT Grades.grade_id, Grades.student_id, " +
            "Grades.assignment_id, Grades.earned_points, " +
            "Students.first_name, Students.last_name, " +
            "Students.u_number, Students.email, " +
            "Assignments.assignment_name, Assignments.course_id, " +
            "Assignments.max_points, Assignments.type, " +
            "Courses.course_id, Courses.name, Courses.course_num, " +
            "Courses.start_date, Courses.end_date, Courses.notes " +
            "FROM Grades " +
            "JOIN Students " +
            "ON Grades.student_id = Students.student_id " +
            "JOIN Assignments " +
            "ON Grades.assignment_id = Assignments.assignment_id " +
            "JOIN Courses " +
            "ON Assignments.course_id = Courses.course_id " +
            "JOIN Enrollments " +
            "ON Enrollments.student_id = Grades.student_id " +
            "AND Enrollments.course_id = Assignments.course_id " +
            "WHERE Grades.student_id = ? " +
            "AND Assignments.course_id = ?";

        return executeQuery(
            sql,
            GRADE_MAPPER,
            student.getStudentId(),
            course.getCourseId()
        );
    }


    // ==========================================
    // GRADE SCALE METHODS
    // ==========================================

    /**
     * Inserts or updates a course's letter grade scale.
     * All letters are saved in one transaction, so a failed save
     * leaves the old scale unchanged.
     * @param course        The course the scale belongs to.
     * @param scale         The grade scale to be saved.
     * @return              Number of letters saved. Else, -1.
     */
    public static int saveGradeScale(Course course, FinalGradeScale scale) {

        if (course == null || course.getCourseId() <= 0 || scale == null) {
            System.out.println("Invalid grade scale information.");
            return -1;
        }

        String sql =
            "INSERT INTO GradeThresholds " +
            "(course_id, letter, min_percent) " +
            "VALUES (?, ?, ?) " +
            "ON CONFLICT(course_id, letter) DO UPDATE SET " +
            "min_percent = excluded.min_percent";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            for (Map.Entry<String, Double> entry : scale.getThresholds().entrySet()) {
                bindParameters(ps, course.getCourseId(), entry.getKey(), entry.getValue());
                ps.executeUpdate();
            }

            conn.commit();
            return scale.getThresholds().size();

        } catch (SQLException e) {
            System.out.println("Error saving grade scale: " + e.getMessage());
        }

        return -1;
    }

    /**
     * Gets a course's letter grade scale.
     * @param course        The course to look up.
     * @return              The saved scale. Else, the standard scale.
     */
    public static FinalGradeScale getGradeScale(Course course) {

        if (course == null || course.getCourseId() <= 0) {
            return new FinalGradeScale();
        }

        String sql =
            "SELECT letter, min_percent FROM GradeThresholds " +
            "WHERE course_id = ?";

        Map<String, Double> saved = new HashMap<>();
        for (Map.Entry<String, Double> row : executeQuery(sql, THRESHOLD_MAPPER, course.getCourseId())) {
            saved.put(row.getKey(), row.getValue());
        }

        if (saved.isEmpty()) {
            return new FinalGradeScale();
        }
        return new FinalGradeScale(saved);
    }


    // ==========================================
    // DB HELPER METHODS
    // ==========================================

    /**
     * Binds values to the parameters in a PreparedStatement.
     */
    private static void bindParameters(PreparedStatement ps, Object... params)
        throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }


    /**
     * Insert a new record and return PK. Used in INSERT statements without UPDATE (ON CONFLICT).
     * @param sql           The sql statement
     * @param params        The parameters of object
     * @return              Primary key of object inserted
     */
    private static int executeInsert(String sql, Object... params) {

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindParameters(ps, params);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                return -1;
            }

            try (PreparedStatement idStatement =
                     conn.prepareStatement(
                         "SELECT last_insert_rowid()");
                 ResultSet rs = idStatement.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error inserting record: " + e.getMessage());
        }

        return -1;
    }


    /**
     * Insert a new record and return PK. Used in INSERT statements with UPDATE (ON CONFLICT).
     * @param insertSql             The insert SQL statement
     * @param insertParams          The insert parameters to be added to db
     * @param selectIdSql           The select SQL statement of the object added
     * @param lookupParams          The parameters to look up the object that was added
     * @return                      PK of object updated/inserted
     */
    private static int executeUpsertAndGetId(
            String insertSql,
            Object[] insertParams,
            String selectIdSql,
            Object[] lookupParams) {

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Insert a new record or update an existing one.
            try (PreparedStatement ps =
                     conn.prepareStatement(insertSql)) {

                bindParameters(ps, insertParams);
                ps.executeUpdate();
            }

            // Retrieve the record ID.
            try (PreparedStatement ps =
                     conn.prepareStatement(selectIdSql)) {

                bindParameters(ps, lookupParams);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error saving record: " + e.getMessage());
        }

        return -1;
    }


    /**
     * For UPDATE statements.
     * @param sql           The SQL statement.
     * @param params        The parameters of the object.
     * @return              Number of rows affected.
     */
    private static int executeUpdate(
            String sql, Object... params) {

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindParameters(ps, params);

            return ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error executing update: " + e.getMessage());
        }

        return -1;
    }

    /**
     * SELECT queries and mapping db rows to Java objects.
     * @param <T>           The type of object being created.
     * @param sql           The SQL statement
     * @param mapper        RowMapper to convert db row into Java object
     * @param params        The params to fill the placeholders in SQL ?
     * @return              List of Java objects created from db rows
     */
    private static <T> List<T> executeQuery(
            String sql,
            RowMapper<T> mapper,
            Object... params) {

        List<T> results = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindParameters(ps, params);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    results.add(mapper.mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error executing query: " + e.getMessage());
            e.printStackTrace();
        }

        return results;
    }

    /**
     * Returns the first item in list or null if empty.
     * @param <T>           Any list of objects
     * @param results       The list of items
     * @return              First item in list. Else, null.
     */
    private static <T> T firstOrNull(List<T> results) {

        return results.isEmpty() ? null : results.get(0);
    }
}
