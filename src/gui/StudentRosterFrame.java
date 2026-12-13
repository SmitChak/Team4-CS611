package gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import db.DatabaseManager;
import models.Course;
import models.Enrollment;
import models.Student;

public class StudentRosterFrame extends BaseFrame {

    private Course course;

    private List<Student> studentList;
    private List<Enrollment> studentEnrollmentsList;

    private Object[][] data;
    private String[] columns;

    StudentRosterFrame(Course course) {
        super("Grading Assistant", 1000, 600);
        createHeader("Student Roster", course.getName() + " - " + course.getCourseNum(), true);
        this.course = course;
        studentList = DatabaseManager.getAllStudents(course);
        initializeFrame();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        displayFrame();
    }

    void initializeFrame() {

        JPanel rosterPanel = new JPanel(new BorderLayout(0, 20));

        if (studentList.isEmpty()) {

            // JPanel studentInfoPanel = new JPanel();
            // studentInfoPanel.setLayout(new BoxLayout(studentInfoPanel, BoxLayout.Y_AXIS));

            // JLabel rosterHeader = createLabel("Enrolled Students");
            // JLabel rosterSubHeader = createLabel("Total Students: " + studentList.size(),
            //         new Font(Font.SANS_SERIF, Font.PLAIN, 16));

            // studentInfoPanel.add(rosterHeader);
            // studentInfoPanel.add(rosterSubHeader);

            // rosterPanel.add(studentInfoPanel, BorderLayout.NORTH);

            JLabel emptyLabel = createLabel(
                    "No students enrolled in this course.");

            emptyLabel.setHorizontalAlignment(JLabel.CENTER);

            rosterPanel.add(emptyLabel, BorderLayout.CENTER);

        } else {
            JPanel studentInfoPanel = new JPanel();
            studentInfoPanel.setLayout(new BoxLayout(studentInfoPanel, BoxLayout.Y_AXIS));

            JLabel rosterHeader = createLabel("Enrolled Students");
            JLabel rosterSubHeader = createLabel("Total Students: " + studentList.size(),
                    new Font(Font.SANS_SERIF, Font.PLAIN, 16));

            studentInfoPanel.add(rosterHeader);
            studentInfoPanel.add(rosterSubHeader);

            rosterPanel.add(studentInfoPanel, BorderLayout.NORTH);

            JTable studentTable = createTableView();

            studentTable.setRowHeight(40);

            // 1. Change the font of the table cells
            Font cellFont = new Font("SansSerif", Font.PLAIN, 14);
            studentTable.setFont(cellFont);

            // 2. Adjust row height so larger text doesn't get clipped
            studentTable.setRowHeight(24);

            // 3. Change the font of the table header
            Font headerFont = new Font("SansSerif", Font.BOLD, 15);
            studentTable.getTableHeader().setFont(headerFont);

            JScrollPane scrollPane = new JScrollPane(studentTable);

            rosterPanel.add(scrollPane, BorderLayout.CENTER);
        }
        add(rosterPanel);

    }

    JTable createTableView() {

        columns = new String[] { "U-Number", "First Name", "Last Name", "Email", "Notes" };
        data = new Object[studentList.size()][columns.length];
        studentEnrollmentsList = DatabaseManager.getAllEnrollments(course);

        for (int i = 0; i < studentList.size(); i++) {
            data[i][0] = studentList.get(i).getuNumber();
            data[i][1] = studentList.get(i).getFirstName();
            data[i][2] = studentList.get(i).getLastName();
            data[i][3] = studentList.get(i).getEmail();
            for (Enrollment enrollment : studentEnrollmentsList) {
                if (enrollment.getStudent().getuNumber().equals(studentList.get(i).getuNumber())) {
                    data[i][4] = enrollment.getNotes();
                }
            }

        }
        JTable studentTable = createJTable(data, columns, -1);
        return studentTable;
    }
}
