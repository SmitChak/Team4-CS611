package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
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
    private Course course;

    private JButton csvButton;
    private JButton calcGradeButton;
    Enrollment enrollment;
    DashboardFrame dashboardFrame;

    private Map<String, String> studentListMapper;
    private List<Enrollment> studentEnrollmentsList;

    JTable studentTable;
    String[] columns;
    Object[][] data;

    GradebookFrame(Course course, DashboardFrame dashboardFrame) {
        super("Grading Assistant", 1400, 650);
        createHeader("Gradebook", course.getName() + " - " + course.getCourseNum(), false);
        headerPanel = getLogoutPanel();
        this.course = course;
        this.dashboardFrame = dashboardFrame;
        initializeFrame();
        displayFrame();
    }

    void initializeFrame() {

        csvButton = createButton("Import CSV");

        csvButton.addActionListener(e -> {
            importCSV();
        });

        calcGradeButton = createButton("Calculate Grades");
        calcGradeButton.addActionListener(e -> {
            calculateAvgGrades();

            //gradeBookPanelRefresh();
        });
        headerPanel.add(csvButton, 0);
        csvButton.setPreferredSize(new Dimension(120, 35));
        headerPanel.add(calcGradeButton, 1);
        calcGradeButton.setPreferredSize(new Dimension(120, 35));

        gradeBookPanel = createGradeBookPanel();
        if (DatabaseManager.getAllStudents(course).size() == 0) {
            JLabel gradeBookLabel = createLabel("No Student Grades have been imported yet");
            gradeBookLabel.setHorizontalAlignment(JLabel.CENTER);
            gradeBookPanel.add(gradeBookLabel, BorderLayout.CENTER);
        } else {
            loadStudentData();

            studentTable = createJTable(data, columns, columns.length - 1);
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
        JPanel footerActionPanel = createFooterPanel();

        JButton saveNotesButton = createButton("Save Notes");
        saveNotesButton.addActionListener(e -> {
            fetchNotes();
            // System.out.println(studentListMapper.get("U23454534"));
            //Need to Save the Notes to DB
            studentEnrollmentsList = DatabaseManager.getAllEnrollments(course);
            for(Enrollment enrollment : studentEnrollmentsList){
                System.out.println("HashMap : " + studentListMapper);
                System.out.println("Student Uid : " + enrollment.getStudent().getuNumber());
                System.out.println("Notes for Student : "+ enrollment.getStudent().getFirstName() + " :" + studentListMapper.get(enrollment.getStudent().getuNumber()));

                enrollment.setNotes(studentListMapper.get(enrollment.getStudent().getuNumber()));
                //For Now we will be saving all Comments to DB everytime we click the Save Button
                DatabaseManager.saveEnrollment(enrollment);
            }
        });

        JButton closeButton = createButton("Close");
        closeButton.addActionListener(e -> {
            dashboardFrame.revalidateDashboard();
            dispose();
        });
        footerActionPanel.add(saveNotesButton, 0);
        footerActionPanel.add(closeButton, 1);
        add(footerActionPanel, BorderLayout.SOUTH);
    }

    JPanel createGradeBookPanel() {
        JPanel gradebookPanel = new JPanel();
        gradebookPanel.setLayout(new BorderLayout());
        gradebookPanel.setOpaque(false);
        return gradebookPanel;
    }

    JPanel createFooterPanel() {
        JPanel footerActionPanel = new JPanel();
        footerActionPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        return footerActionPanel;
    }

    void importCSV() {
        String fileName;

        JFileChooser fileChooser = new JFileChooser();

        // Optional: set the starting directory
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        // Show the dialog (pass your JFrame or panel instead of null to center it)
        int result = fileChooser.showOpenDialog(null);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            System.out.println("Selected file: " + selectedFile.getAbsolutePath());
            fileName = selectedFile.getAbsolutePath();

            FileLoader.readCSV(fileName, course);

            gradeBookPanelRefresh();
        }
    }

    void loadStudentData() {

        int counter = 0;
        List<Student> studentList = DatabaseManager.getAllStudents(course);
        List<Grade> gradeListPerStudent;
        List<Assignment> assignmentList = DatabaseManager.getAllAssignments(course);
        studentEnrollmentsList = DatabaseManager.getAllEnrollments(course);

        System.out.println(assignmentList);
        int n = studentList.size();

        // +4 because all the assignments + Full Name + Final Grade + Letter Grade and Notes
        columns = new String[assignmentList.size() + 4];
        System.out.println(columns.length);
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

                    System.out.println("Data Value for i and j " + i + " " + j + "data[i][j] = " + data[i][j]);
                    if (data[i][j] == null)
                        data[i][j] = "";

                } else if (j == columns.length - 1) {
                    //Notes
                    for(Enrollment studEnrollment : studentEnrollmentsList){
                        if(studEnrollment.getStudent().getuNumber().equals(studentList.get(i).getuNumber()))
                        {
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

    void fetchNotes() {
        List<Student> studentList = DatabaseManager.getAllStudents(course);
        List<Assignment> assignmentList = DatabaseManager.getAllAssignments(course);

        studentListMapper = new HashMap<>();

        int col = assignmentList.size() + 4;

        for (int i = 0; i < studentList.size(); i++) {
            System.out.println("Note Fetching From Table : " + (String)studentTable.getValueAt(i, col - 1) + " " +studentTable.getValueAt(i, col - 1));
            studentListMapper.put(studentList.get(i).getuNumber(), (String)studentTable.getValueAt(i, col - 1));
        }
    }

    void calculateAvgGrades() {
        System.out.println("Enter Calc Avg Grades");
        List<Student> studentList = DatabaseManager.getAllStudents(course);
        List<Assignment> assignmentList = DatabaseManager.getAllAssignments(course);
        DefaultTableModel model =  (DefaultTableModel) studentTable.getModel();
        // The course's letter grade scale (the standard scale if none is saved yet)
        FinalGradeScale gradeScale = DatabaseManager.getGradeScale(course);

        int columns = assignmentList.size() + 4;
        for (int i = 0; i < studentList.size(); i++) {
            double average = GradeCalculator.getAverage(course, studentList.get(i));
            System.out.println("Avg Grade for Student " + studentList.get(i).getFirstName() + " is " + average);

            model.setValueAt(average, i, columns-3);
            model.setValueAt(gradeScale.getLetterGrade(average), i, columns-2);
        }

        
    }

    public Object getStudentNote(String uNumber) {
    return studentListMapper.get(uNumber);
}

    void gradeBookPanelRefresh() {
        gradeBookPanel.removeAll();
        headerPanel.remove(csvButton);
        headerPanel.remove(calcGradeButton);
        initializeFrame();
        headerPanel.repaint();
        gradeBookPanel.repaint();
        headerPanel.revalidate();
        gradeBookPanel.revalidate();
    }
}
