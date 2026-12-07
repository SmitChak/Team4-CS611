package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import java.awt.Dimension;
import java.awt.color.*;

public class DashboardFrame extends BaseFrame {

    JPanel dashBoardPanel;
    JPanel actionPanel;

    JButton actionButton;

    // Initialise the Dashboard using BaseFrame
    DashboardFrame() {
        super("Grading Assistant", 1240, 1030);
        initializeDashboard();
    }

    // Create and arrange dashboard components.
    void initializeDashboard() {

        // Create the Basic Header for this Window
        createHeader("Classes", "Select Classes to configure assignment weights or enter student grades", false);

        // Create our DashBoard Panel that will be our Parent Panel for all components
        // in this window
        dashBoardPanel = new JPanel();
        dashBoardPanel.setLayout(new BoxLayout(dashBoardPanel, BoxLayout.Y_AXIS));
        dashBoardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Creates the Action Panel that will house the Create Class Button
        actionPanel = new JPanel();
        actionPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        // Creates the JButton for New Class and then adds to the action panel
        actionButton = createButton("Create New Courses");
        actionPanel.add(actionButton);
        initializeListeners();

        actionPanel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                actionPanel.getPreferredSize().height));

        // Create the JPanel for the Cards of Courses to be shown
        JPanel currentCoursePanel = new JPanel();
        currentCoursePanel.setLayout(new GridLayout(0, 2, 20, 20));

        // Here we will be fetching the Data From the db and looping throught the
        // existing courses/classes and showing them in this page
        currentCoursePanel.add(createCourseCard("CS 611", "Sept 02 2026", "Dec 18 2026", 20,
                4, "80%")); ///TESTS
        currentCoursePanel.add(createCourseCard("CS 580", "Sept 02 2026", "Dec 18 2026", 30,
                6, "90%")); // TESTS

        JPanel previousCoursePanel = new JPanel();
        previousCoursePanel.setLayout(new GridLayout(0, 2, 20, 20));

        previousCoursePanel.add(createCourseCard("CS 501",
                "Jan 15 2026", "May 10 2026"));

        JPanel currentSemesterPanel = createCourseSection(
                "Current Semester", currentCoursePanel);

        JPanel previousClassesPanel = createCourseSection(
                "Previous Classes", previousCoursePanel);

        dashBoardPanel.add(actionPanel);
        dashBoardPanel.add(Box.createVerticalStrut(20));
        dashBoardPanel.add(currentSemesterPanel);
        dashBoardPanel.add(Box.createVerticalStrut(30));
        dashBoardPanel.add(previousClassesPanel);
        add(dashBoardPanel, BorderLayout.CENTER);

        displayFrame();
    }

    // Create Semester Panels
    JPanel createCourseSection(String sectionName, JPanel coursePanel) {

        JPanel sectionPanel = new JPanel(new BorderLayout(0, 15));

        JLabel sectionLabel = createLabel(sectionName);
        sectionPanel.add(sectionLabel, BorderLayout.NORTH);
        // Need a courseWrapper Panel since the CENTER layout stretches the box on both
        // side but the NORTH mantains the component size
        // set in the createCourseCard method, then we can use CENTER on the whole thing
        JPanel courseWrapper = new JPanel(new BorderLayout());
        courseWrapper.add(coursePanel, BorderLayout.NORTH);

        sectionPanel.add(courseWrapper, BorderLayout.CENTER);

        sectionPanel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                sectionPanel.getPreferredSize().height));

        return sectionPanel;
    }

    // Create and return a panel displaying a course's information.
    JPanel createCourseCard(String courseName, String startDate, String endDate, int studentNum, int assignmentNum,
            String classAvg) {
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);

        cardPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel courseLabel = createLabel(courseName);
        JLabel dateLabel = createLabel(startDate + "-" + endDate, new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        
        JLabel studentCountLabel = createLabel("Students: " + studentNum, new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        JLabel assignmentNumLabel = createLabel("Assignments: " + assignmentNum,
                new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        JLabel classAvergLabel = createLabel("Class Avg: " + classAvg, new Font(Font.SANS_SERIF, Font.PLAIN, 15));

        cardPanel.setPreferredSize(new Dimension(540, 250));
        cardPanel.add(courseLabel);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(dateLabel);
        cardPanel.add(Box.createVerticalStrut(40));
        cardPanel.add(studentCountLabel);
        cardPanel.add(assignmentNumLabel);
        cardPanel.add(classAvergLabel);

        JPanel courseActionPanel = new JPanel();

        courseActionPanel.setAlignmentX(LEFT_ALIGNMENT);

        courseActionPanel.setLayout(new BorderLayout());
        JButton gradebookButton = createButton("Gradebook");
        gradebookButton.addActionListener(e -> {
            openGradebook(courseName);
        });

        JButton assignmeButton = createButton("Assignments");
        assignmeButton.addActionListener(e -> {
            openAssignments(courseName);
        });

        courseActionPanel.add(gradebookButton, BorderLayout.WEST);
        courseActionPanel.add(assignmeButton, BorderLayout.EAST);
        courseActionPanel.setOpaque(false);

        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(courseActionPanel);

        return cardPanel;
    }

        // Create and return a panel displaying a course's information with Less Information for Previous Semester
    JPanel createCourseCard(String courseName, String startDate, String endDate) {
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);

        cardPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel courseLabel = createLabel(courseName);
        JLabel dateLabel = createLabel(startDate + "-" + endDate, new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        

        cardPanel.setPreferredSize(new Dimension(540, 250));
        cardPanel.add(courseLabel);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(dateLabel);

        JPanel courseActionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0 , 0));

        courseActionPanel.setAlignmentX(LEFT_ALIGNMENT);

        JButton assignmeButton = createButton("Assignments");
        assignmeButton.addActionListener(e -> {
            openAssignments(courseName);
        });

        assignmeButton.setPreferredSize(new Dimension(125,35));
        courseActionPanel.add(assignmeButton);
        courseActionPanel.setOpaque(false);
        courseActionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE,courseActionPanel.getPreferredSize().height));

        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(courseActionPanel);
        //Since prev semester card contain less information we can keep it smaller
        cardPanel.setPreferredSize(new Dimension(540, 150));

        return cardPanel;
    }

    // Populate current and previous course sections.
    void displayCourses() {

    }

    // Register button event listeners.
    void initializeListeners() {
        // Logic for Clicking Create Class Button
        actionButton.addActionListener(e -> {
            System.out.println("New Course Created!");
            createCourse();
        });
    }

    // Open the CreateCourseFrame.
    void createCourse() {
        // Create a seperate Frame Class
        new CreateCoursesFrame();
    }

    // Open the selected course's page.
    void openCourse() {

    }

    // Opens the Gradebook for specific courses
    void openGradebook(String courseName) {
        System.out.println("Opening Gradebook for " + courseName);
    }

    // Opens the Assignment for specific courses
    void openAssignments(String courseName) {
        System.out.println("Opening Assignments for " + courseName);
    }

    // Close the dashboard and return to LoginFrame.
    void logout() {

    }

    public static void main(String[] args) {
        new DashboardFrame();
    }

}
