package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import db.DatabaseManager;
import models.Course;
import models.Enrollment;
import models.Student;

public class StudentRosterFrame extends BaseFrame {

    private Course course;

    private JPanel footerActionPanel;
    private JPanel rosterPanel;

    private List<Student> studentList;
    private List<Enrollment> studentEnrollmentsList;

    // private Map<Student, Enrollment> studentEnrollmentMapper;

    private Student studentObj;
    private Enrollment enrollmentObj;
    private DashboardFrame dashboardFrame;

    private JButton deleteStudentButton;

    private Object[][] data;
    private String[] columns;

    StudentRosterFrame(Course course, DashboardFrame dashboardFrame) {
        super("Grading Assistant", 1000, 600);
        createHeader("Student Roster", course.getName() + " - " + course.getCourseNum(), true);
        this.course = course;
        studentList = DatabaseManager.getAllStudents(course);
        studentEnrollmentsList = DatabaseManager.getAllEnrollments(course);
        this.dashboardFrame = dashboardFrame;
        initializeFrame();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        displayFrame();
    }

    void initializeFrame() {

        rosterPanel = new JPanel(new BorderLayout(0, 20));
        footerActionPanel = createFooterPanel();
        deleteStudentButton = createButton("Withdraw Student");
        footerActionPanel.add(deleteStudentButton);
        deleteStudentButton.setEnabled(false);

        if (studentList.isEmpty()) {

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

            // Get the Row Details of the selected Row:
            studentTable.addMouseListener(new MouseAdapter() {

                @Override
                public void mouseClicked(MouseEvent e) {
                    int viewRow = studentTable.rowAtPoint(e.getPoint());

                    if (viewRow != -1) {
                        Object value = studentTable.getModel().getValueAt(viewRow, 0);
                        System.out.println("Value : " + value);
                        for (Student student : studentList) {
                            System.out.println("Student List uNum : " + student.getuNumber());
                            if (student.getuNumber() == value) {
                                for (Enrollment enrollment : studentEnrollmentsList) {
                                    if (enrollment.getStudent().getStudentId() == student.getStudentId()) {
                                        studentObj = student;
                                        enrollmentObj = enrollment;
                                    }
                                }
                            }

                        }
                        deleteStudentButton.setEnabled(true);
                        deleteStudentButton.addActionListener(b -> {
                            deleteStudent();
                        });
                    }
                }
            });

            JScrollPane scrollPane = new JScrollPane(studentTable);

            rosterPanel.add(scrollPane, BorderLayout.CENTER);
        }
        add(rosterPanel);
        add(footerActionPanel, BorderLayout.SOUTH);
    }

    JTable createTableView() {

        columns = new String[] { "U-Number", "First Name", "Last Name", "Email", "Notes" };
        data = new Object[studentList.size()][columns.length];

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

    private JPanel createFooterPanel() {
        footerActionPanel = new JPanel();
        footerActionPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        return footerActionPanel;
    }

    private void deleteStudent() {
        int result = DatabaseManager.deleteStudentFromCourse(enrollmentObj);

        if (result < 0) {
            JOptionPane.showMessageDialog(deleteStudentButton, "Student couldn't be removed.");
        } else {
            // If Save is successful give a small message
            JOptionPane.showMessageDialog(
                    deleteStudentButton,
                    "Successfully removed student " + studentObj.getFirstName() + ".");

            // refresh the table
            gradeBookPanelRefresh();
        }
    }

    private void gradeBookPanelRefresh() {

        remove(rosterPanel);
        remove(footerActionPanel);

        // Fetch updated data from DB
        studentList = DatabaseManager.getAllStudents(course);
        studentEnrollmentsList = DatabaseManager.getAllEnrollments(course);

        studentObj = null;
        enrollmentObj = null;

        initializeFrame();

        revalidate();
        repaint();
        dashboardFrame.revalidateDashboard();
    }
}
