package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ToolTipManager;

import db.DatabaseManager;
import models.Course;
import utilities.GradeCalculator;
import utilities.GradeDistribution;

import java.awt.Dimension;

public class DashboardFrame extends BaseFrame {

    JPanel dashBoardPanel;
    JPanel actionPanel;
    JPanel currentCoursePanel;
    JPanel previousCoursePanel;
    JButton actionButton;

    // Initialise the Dashboard using BaseFrame
    DashboardFrame() {

        super("Grading Assistant", 1240, 800);
        ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
        ToolTipManager.sharedInstance().setInitialDelay(200);
        // Create the Basic Header for this Window
        createHeader("Classes", "Select Classes to configure assignment weights or enter student grades", false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        initializeDashboard();

        displayFrame();
    }

    // Revalidates and Repaints the Dashboard Panel after any Updates
    public void revalidateDashboard() {
        remove(dashBoardPanel);
        initializeDashboard();
        revalidate();
        repaint();
    }

    // Create and arrange dashboard components.
    private void initializeDashboard() {

        // Create our DashBoard Panel that will be our Parent Panel for all components
        // in this window
        dashBoardPanel = new JPanel();
        dashBoardPanel.setLayout(new BoxLayout(dashBoardPanel, BoxLayout.Y_AXIS));
        dashBoardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Creates the Action Panel that will house the Create Class Button
        actionPanel = new JPanel();
        actionPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        // Creates the JButton for New Class and then adds to the action panel
        actionButton = createButton("Create New Course");
        actionPanel.add(actionButton);
        initializeListeners();

        actionPanel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                actionPanel.getPreferredSize().height));

        // Create the JPanel for the Cards of Courses to be shown
        currentCoursePanel = new JPanel();
        currentCoursePanel.setLayout(new GridLayout(0, 2, 20, 20));

        // Here we will be fetching the Data From the db and looping throught the
        // existing courses/classes and showing them in this page
        List<Course> currentCourseList = DatabaseManager.getCurrentCourses();

        if (currentCourseList.isEmpty()) {
            currentCoursePanel.add(
                    createLabel("No current courses available"));
        }

        for (Course course : currentCourseList) {
            currentCoursePanel.add(
                    createCourseCard(course.getName(), course.getStartDate().toString(), course.getEndDate().toString(),
                            DatabaseManager.getAllStudents(course).size(),
                            DatabaseManager.getAllAssignments(course).size(), GradeCalculator.getClassAverage(course),
                            course));
        }

        JScrollPane scrollPaneCurrentCourse = new JScrollPane(
                currentCoursePanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        scrollPaneCurrentCourse.setPreferredSize(
                new Dimension(1120, 300));

        scrollPaneCurrentCourse.getVerticalScrollBar()
                .setUnitIncrement(16);

        previousCoursePanel = new JPanel();
        previousCoursePanel.setLayout(new GridLayout(0, 2, 20, 20));

        // previousCoursePanel.add(createCourseCard("CS 501",
        // "Jan 15 2026", "May 10 2026"));

        List<Course> pastCourseList = DatabaseManager.getPastCourses();

        if (pastCourseList.isEmpty()) {
            previousCoursePanel.add(
                    createLabel("No previous courses available"));

        }
        for (Course course : pastCourseList) {
            previousCoursePanel.add(
                    createCourseCard(course.getName(), course.getStartDate().toString(),
                            course.getEndDate().toString(), DatabaseManager.getAllStudents(course).size(),
                            DatabaseManager.getAllAssignments(course).size(), GradeCalculator.getClassAverage(course),
                            course));
        }

        JScrollPane scrollPanePreviousCourse = new JScrollPane(
                previousCoursePanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        scrollPanePreviousCourse.setPreferredSize(
                new Dimension(1120, 200));

        JPanel currentSemesterPanel = createCourseSection(
                "Current Semester", scrollPaneCurrentCourse);

        JPanel previousClassesPanel = createCourseSection(
                "Previous Classes", scrollPanePreviousCourse);

        dashBoardPanel.add(actionPanel);
        dashBoardPanel.add(Box.createVerticalStrut(20));
        dashBoardPanel.add(currentSemesterPanel);
        dashBoardPanel.add(Box.createVerticalStrut(30));
        dashBoardPanel.add(previousClassesPanel);
        add(dashBoardPanel, BorderLayout.CENTER);
    }

    // Create Semester Panels
    private JPanel createCourseSection(String sectionName, JComponent coursePanel) {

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
    private JPanel createCourseCard(String courseName, String startDate, String endDate, int studentNum,
            int assignmentNum,
            double classAvg, Course course) {
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);

        cardPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel courseLabel = createLabel(courseName);

        courseLabel.setForeground(
                Color.decode("#315E9E"));

        // Set the tooltip to fetch Notes
        String notes = course.getNotes();
        if (notes != null && !notes.trim().isEmpty()) {
            // Wrapping in <html> allows multi-line notes and automatic word-wrapping
            courseLabel.setToolTipText("<html><p style='width: 250px;'>" + notes + "</p></html>");
        }

        // courseLabel will be clickable so that user can either modify the course or
        // check the Notes within it by hovering over the Name
        courseLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        courseLabel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                courseLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                openCourse(course);
            }
        });

        JLabel dateLabel = createLabel(startDate + " to " + endDate, new Font(Font.SANS_SERIF, Font.PLAIN, 15));

        JLabel studentCountLabel = createLabel("Students: " + studentNum, new Font(Font.SANS_SERIF, Font.PLAIN, 15));

        // Setting option to view the Student Roster
        studentCountLabel.setForeground(
                Color.decode("#315E9E"));

        studentCountLabel.setToolTipText(
                "Click to view Student Roster");
        studentCountLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        studentCountLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                studentCountLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                openRoster(course);
            }
        });

        JLabel assignmentNumLabel = createLabel("Assignments: " + assignmentNum,
                new Font(Font.SANS_SERIF, Font.PLAIN, 15));

        JLabel classAvergLabel = createLabel(
                String.format("Class Average: %.2f%%", classAvg),
                new Font(Font.SANS_SERIF, Font.PLAIN, 15));

        // Course details on the left, grade distribution chart on the right
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setOpaque(false);
        detailsPanel.add(dateLabel);
        detailsPanel.add(Box.createVerticalStrut(20));
        detailsPanel.add(studentCountLabel);
        detailsPanel.add(assignmentNumLabel);
        detailsPanel.add(classAvergLabel);

        JPanel detailsAndChartPanel = new JPanel(new BorderLayout(15, 0));
        detailsAndChartPanel.setOpaque(false);
        detailsAndChartPanel.setAlignmentX(LEFT_ALIGNMENT);
        detailsAndChartPanel.add(detailsPanel, BorderLayout.WEST);
        detailsAndChartPanel.add(new GradeDistributionChart(GradeDistribution.forCourse(course)), BorderLayout.CENTER);

        cardPanel.setPreferredSize(new Dimension(540, 250));
        cardPanel.add(courseLabel);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(detailsAndChartPanel);

        JPanel courseActionPanel = new JPanel();

        courseActionPanel.setAlignmentX(LEFT_ALIGNMENT);

        courseActionPanel.setLayout(new BorderLayout());
        JButton gradebookButton = createButton("Gradebook");
        gradebookButton.addActionListener(e -> {
            openGradebook(course);
        });

        JButton assignmeButton = createButton("Assignments");
        assignmeButton.addActionListener(e -> {
            openAssignments(course);
        });

        courseActionPanel.add(gradebookButton, BorderLayout.WEST);
        courseActionPanel.add(assignmeButton, BorderLayout.EAST);
        courseActionPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 35));

        courseActionPanel.setPreferredSize(
                new Dimension(0, 35));

        courseActionPanel.setOpaque(false);

        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(courseActionPanel);

        return cardPanel;
    }

    // Create and return a panel displaying a course's information with Less
    // Information for Previous Semester
    // TODO : Need to Check if we want this to be clickable for now as what we did
    // for current semester
    private JPanel createCourseCard(String courseName, String startDate, String endDate, Course course) {
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);

        cardPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel courseLabel = createLabel(courseName);
        JLabel dateLabel = createLabel(startDate + " to " + endDate, new Font(Font.SANS_SERIF, Font.PLAIN, 15));

        cardPanel.setPreferredSize(new Dimension(540, 250));
        cardPanel.add(courseLabel);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(dateLabel);

        JPanel courseActionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        courseActionPanel.setAlignmentX(LEFT_ALIGNMENT);

        JButton assignmeButton = createButton("Assignments");
        assignmeButton.addActionListener(e -> {
            openAssignments(course);
        });

        assignmeButton.setPreferredSize(new Dimension(125, 35));
        courseActionPanel.add(assignmeButton);
        courseActionPanel.setOpaque(false);
        courseActionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, courseActionPanel.getPreferredSize().height));

        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(courseActionPanel);
        // Since prev semester card contain less information we can keep it smaller
        cardPanel.setPreferredSize(new Dimension(540, 150));

        return cardPanel;
    }

    // Register button event listeners.
    private void initializeListeners() {
        // Logic for Clicking Create Class Button
        actionButton.addActionListener(e -> {
            createCourse();
        });
    }

    // Open the CreateCourseFrame.
    private void createCourse() {
        // Create a seperate Frame Class
        new CreateCoursesFrame(false, null, this);
    }

    // Open the selected course's page.
    private void openCourse(Course course) {
        new CreateCoursesFrame(true, course, this);
    }

    // Opens the Gradebook for specific courses
    private void openGradebook(Course course) {
        System.out.println("Opening Gradebook for " + course.getName());
        new GradebookFrame(course, this);
    }

    // Opens the Assignment for specific courses
    private void openAssignments(Course course) {
        System.out.println("Opening Assignments for " + course.getName());
        new AssignmentFrame(course, this);
    }

    // Opens the available student Roster for this Course
    private void openRoster(Course course) {
        new StudentRosterFrame(course, this);
    }

}
