package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import db.DatabaseManager;
import models.Assignment;
import models.Course;
import models.Enrollment;
import models.FinalGradeScale;
import models.Grade;
import models.Student;
import utilities.FileLoader;
import utilities.GradeCalculator;

public class GradebookFrame extends BaseFrame {

    private JPanel headerPanel;
    private JPanel gradeBookPanel;
    private JPanel footerActionPanel;

    // References to other objects
    private final Course course;
    private final DashboardFrame dashboardFrame;

    // Action buttons
    private JButton csvButton;
    private JButton calcGradeButton;
    private JButton saveNotesButton;
    private JButton exportGradesButton;

    // Student and assignment information
    private List<Student> studentList;
    private List<Assignment> assignmentList;
    private List<Enrollment> studentEnrollmentsList;

    // Student notes mapping
    private Map<String, String> studentListMapper;

    // Table components
    JTable studentTable;
    private String[] columns;
    private Object[][] data;

    GradebookFrame(Course course, DashboardFrame dashboardFrame) {
        super("Grading Assistant", 1280, 700);
        createHeader("Gradebook", course.getName() + " - " + course.getCourseNum(), false);
        headerPanel = getLogoutPanel();
        this.course = course;
        this.dashboardFrame = dashboardFrame;
        setResizable(true);
        initializeFrame();
        displayFrame();
    }

    private void initializeFrame() {

        csvButton = createButton("Import CSV");

        csvButton.addActionListener(e -> {
            importCSV();
        });

        calcGradeButton = createButton("Calculate Grades");
        calcGradeButton.addActionListener(e -> {
            calculateAvgGrades();

            // gradeBookPanelRefresh();
        });
        headerPanel.add(csvButton, 0);
        headerPanel.add(calcGradeButton, 1);

        gradeBookPanel = createGradeBookPanel();
        if (DatabaseManager.getAllStudents(course).size() == 0) {
            JLabel gradeBookLabel = createLabel(
                    "No Student Grades have been imported yet");

            gradeBookLabel.setHorizontalAlignment(JLabel.CENTER);
            gradeBookPanel.add(gradeBookLabel, BorderLayout.CENTER);

            studentTable = null;
            calcGradeButton.setEnabled(false);
        } else {
            loadStudentData();

            studentTable = createJTable(data, columns, columns.length - 1);
            configureTableColumns();
            studentTable.setRowHeight(45);

            // 1. Change the font of the table cells
            Font cellFont = new Font("SansSerif", Font.PLAIN, 14);
            studentTable.setFont(cellFont);

            // 2. Adjust row height so larger text doesn't get clipped
            studentTable.setRowHeight(24);

            // 3. Change the font of the table header
            Font headerFont = new Font("SansSerif", Font.BOLD, 15);
            studentTable.getTableHeader().setFont(headerFont);

            JScrollPane scrollPane = new JScrollPane(studentTable);

            gradeBookPanel.add(scrollPane, BorderLayout.CENTER);
        }

        add(gradeBookPanel, BorderLayout.CENTER);

        // Create a Footer Panel to accomodate our Close Button
        footerActionPanel = createFooterPanel();

        saveNotesButton = createButton("Save Notes");
        exportGradesButton = createButton("Export Grades");
        saveNotesButton.setEnabled(studentTable != null);
        exportGradesButton.setEnabled(studentTable != null);

        exportGradesButton.addActionListener(e ->{
            exportGrades();
        });

        saveNotesButton.addActionListener(e -> {

            if (studentTable.isEditing()) {
                if (!studentTable.getCellEditor().stopCellEditing()) {
                    return;
                }
            }

            fetchNotes();

            int result = 0;
            // Need to Save the Notes to DB
            studentEnrollmentsList = DatabaseManager.getAllEnrollments(course);
            for (Enrollment enrollment : studentEnrollmentsList) {
                enrollment.setNotes(studentListMapper.get(enrollment.getStudent().getuNumber()));
                // For Now we will be saving all Comments to DB everytime we click the Save
                // Button
                result = DatabaseManager.saveEnrollment(enrollment);
            }

            // If Save Note Fails then abort
            if (result < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Student note(s) could not be saved.",
                        "Save Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                // If Save is successful give a small message
                JOptionPane.showMessageDialog(
                        this,
                        "Student notes saved successfully.");
            }
        });

        JButton closeButton = createButton("Close");
        closeButton.addActionListener(e -> {

            if (dashboardFrame != null) {
                dashboardFrame.revalidateDashboard();
            }

            dispose();
        });
        footerActionPanel.add(exportGradesButton, 0);
        footerActionPanel.add(saveNotesButton, 1);
        footerActionPanel.add(closeButton, 2);
        add(footerActionPanel, BorderLayout.SOUTH);
    }

    private JPanel createGradeBookPanel() {
        JPanel gradebookPanel = new JPanel();
        gradebookPanel.setLayout(new BorderLayout());
        gradebookPanel.setOpaque(false);
        return gradebookPanel;
    }

    private JPanel createFooterPanel() {
        footerActionPanel = new JPanel();
        footerActionPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        return footerActionPanel;
    }

    private void importCSV() {
        String fileName;

        JFileChooser fileChooser = new JFileChooser();

        // Optional: set the starting directory
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        // Show the dialog (pass your JFrame or panel instead of null to center it)
        int result = fileChooser.showOpenDialog(null);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            fileName = selectedFile.getAbsolutePath();

            FileLoader.readCSV(fileName, course);

            gradeBookPanelRefresh();
        }
    }

    private void loadStudentData() {

        int counter = 0;
        studentList = DatabaseManager.getAllStudents(course);
        List<Grade> gradeListPerStudent;
        assignmentList = DatabaseManager.getAllAssignments(course);
        studentEnrollmentsList = DatabaseManager.getAllEnrollments(course);

        int n = studentList.size();

        // +4 because all the assignments + Full Name + Final Grade + Letter Grade and
        // Notes
        columns = new String[assignmentList.size() + 4];
        for (int i = 0; i < columns.length; i++) {

            if (i == 0)
                columns[i] = "Student Name";
            else if (i == columns.length - 3)
                columns[i] = "Final Grades";
            else if (i == columns.length - 2)
                columns[i] = "Letter Grade";
            else if (i == columns.length - 1)
                columns[i] = "Notes";
            else {
                columns[i] = assignmentList.get(counter).getAssignmentName() + " (%)";
                counter++;
            }
        }
        data = new Object[n][columns.length];

        for (int i = 0; i < n; i++) {
            gradeListPerStudent = DatabaseManager.getGradesForStudentInCourse(studentList.get(i), course);

            for (int j = 0; j < columns.length; j++) {
                if (j == 0)
                    data[i][j] = studentList.get(i).getFirstName() + " " + studentList.get(i).getLastName();
                else if (j == columns.length - 3 || j == columns.length - 2) {

                    if (data[i][j] == null)
                        data[i][j] = "";

                } else if (j == columns.length - 1) {
                    // Notes
                    for (Enrollment studEnrollment : studentEnrollmentsList) {
                        if (studEnrollment.getStudent().getuNumber().equals(studentList.get(i).getuNumber())) {
                            data[i][j] = studEnrollment.getNotes();
                        }
                    }
                } else {
                    for (Grade grade : gradeListPerStudent) {

                        if (grade.getAssignment().getAssignmentId() == assignmentList.get(j - 1).getAssignmentId()) {

                            data[i][j] = String.format("%.2f", grade.getPercentage());
                            break;
                        }
                    }
                }
            }
        }
    }

    public void fetchNotes() {

        studentListMapper = new HashMap<>();

        int col = assignmentList.size() + 4;

        for (int i = 0; i < studentList.size(); i++) {
            studentListMapper.put(studentList.get(i).getuNumber(), (String) studentTable.getValueAt(i, col - 1));
        }
    }

    public void calculateAvgGrades() {

        // If there is not Students & assignments , dont calculate Grade
        if (studentTable == null || assignmentList.isEmpty()) {
            return;
        }

        DefaultTableModel model = (DefaultTableModel) studentTable.getModel();
        // The course's letter grade scale (the standard scale if none is saved yet)
        FinalGradeScale gradeScale = DatabaseManager.getGradeScale(course);

        int columns = assignmentList.size() + 4;
        for (int i = 0; i < studentList.size(); i++) {
            double average = GradeCalculator.getAverage(course, studentList.get(i));

            model.setValueAt(average, i, columns - 3);
            model.setValueAt(gradeScale.getLetterGrade(average), i, columns - 2);
        }

    }

    public Object getStudentNote(String uNumber) {
        return studentListMapper.get(uNumber);
    }

    private void gradeBookPanelRefresh() {

        remove(gradeBookPanel);
        remove(footerActionPanel);

        headerPanel.remove(csvButton);
        headerPanel.remove(calcGradeButton);

        initializeFrame();

        revalidate();
        repaint();
    }

    private void configureTableColumns() {

        studentTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int col = studentTable.getColumnCount();

        for (int i = 0; i < col; i++) {

            int width = 140;

            if (i == 0) {
                width = 200;
            } else if (i == col - 3) {
                width = 120;
            } else if (i == col - 2) {
                width = 110;
            } else if (i == col - 1) {
                width = 250;
            }

            studentTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(width);
        }
    }

    private void exportGrades()
    {
        int result = FileLoader.exportFinalGrades(course);

        if (result < 0) {
            JOptionPane.showMessageDialog(this, "Grades couldn't be exported successfully.");
        } else {
            // If Save is successful give a small message
            JOptionPane.showMessageDialog(
                    this,
                    "Grades exported successfully.");

            // refresh the table
            gradeBookPanelRefresh();
        }
    }
}
