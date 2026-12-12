package gui;

import db.DatabaseManager;
import models.Course;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

//Java Spinner Imports for Date Type
import javax.swing.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class CreateCoursesFrame extends BaseFrame {

    private DashboardFrame dashboardFrame;

    JTextField courseName;
    JTextField courseCode;

    private JButton createCourseBtn;
    private JButton cancelCourseBtn;
    private JButton updateCourseBtn;

    JTextField courseNote;

    // Below 2 to be changed to Date type later
    JFormattedTextField courseStartDate;
    JFormattedTextField courseEndDate;

    LocalDate startDate;
    LocalDate endDate;

    private boolean isUpdate;
    private Course course;

    CreateCoursesFrame(boolean isUpdate, Course course, DashboardFrame dashboardFrame) {
        super("Grading Assistant", 750, 700);

        this.dashboardFrame = dashboardFrame;
        this.isUpdate = isUpdate;

        // In case of Update scenario we will pass the Course Object
        if (course != null) {
            this.course = course;
        }

        if (!isUpdate)
            createHeader("Add New Course", "", true);
        else
            createHeader("Course Details", "You can modify the course details", true);
        initializeCreateCourseForm();
    }

    void initializeCreateCourseForm() {

        JPanel classDetailsPanel = createDetailsPanel();
        classDetailsPanel.setPreferredSize(new Dimension(570, 460));
        classDetailsPanel.setMaximumSize(new Dimension(570, 460));
        classDetailsPanel.setBackground(Color.WHITE);
        JLabel detailHeaderLabel = createLabel("Class Details", new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        JLabel detailSubHeaderLabel = createLabel("Define the course code, title and academic term dates",
                new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        classDetailsPanel.add(Box.createVerticalStrut(20));
        classDetailsPanel.add(detailHeaderLabel);
        classDetailsPanel.add(detailSubHeaderLabel);

        JPanel inputPanel = createInputPanel();
        JPanel classInfoPanel = createClassInfoPanel();
        JLabel courseNameLabel = createLabel("Course Name", new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        JLabel courseCodeLabel = createLabel("Course Code", new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        // Create the Text Field for Course Name and Code
        courseName = createdTextField(Color.decode("#D9D9D9"));

        // If this is an Update Operation then we shall Fill the Text Field with the
        // Course Name
        courseName.setText(
                course != null
                        ? course.getName()
                        : "");

        courseCode = createdTextField(Color.decode("#D9D9D9"));

        // If this is an Update Operation then we shall Fill the Text Field with the
        // Course Code
        courseCode.setText(
                course != null
                        ? course.getCourseNum()
                        : "");

        courseName.setPreferredSize(new Dimension(165, 35));
        courseName.setMaximumSize(new Dimension(165, 35));

        courseCode.setPreferredSize(new Dimension(165, 35));
        courseCode.setMaximumSize(new Dimension(165, 35));

        courseNameLabel.setAlignmentX(CENTER_ALIGNMENT);
        courseName.setAlignmentX(CENTER_ALIGNMENT);

        courseCodeLabel.setAlignmentX(CENTER_ALIGNMENT);
        courseCode.setAlignmentX(CENTER_ALIGNMENT);

        classInfoPanel.add(Box.createVerticalStrut(50));
        classInfoPanel.add(courseNameLabel);
        classInfoPanel.add(courseName);
        classInfoPanel.add(Box.createVerticalStrut(20));
        classInfoPanel.add(courseCodeLabel);
        classInfoPanel.add(courseCode);

        JPanel dateInfoPanel = createDateInfoPanel();
        JLabel courseStartDateLabel = createLabel("Start Date", new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        JLabel courseEndDateLabel = createLabel("End Date", new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
        dateFormat.setLenient(false);

        courseStartDate = new JFormattedTextField(dateFormat);

        // If this is an Update Operation then we shall Fill the Text Field with the
        // Course Start Date
        // We will need a LocalDate Formatter first so that we can read from db
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        courseStartDate.setText(
                course != null
                        ? course.getStartDate().format(formatter)
                        : "");

        courseEndDate = new JFormattedTextField(dateFormat);

        courseEndDate.setText(
                course != null
                        ? course.getEndDate().format(formatter)
                        : "");

        courseStartDate.setBackground(Color.decode("#D9D9D9"));
        courseEndDate.setBackground(Color.decode("#D9D9D9"));
        courseStartDate.setPreferredSize(new Dimension(165, 35));
        courseStartDate.setMaximumSize(new Dimension(165, 35));
        courseEndDate.setPreferredSize(new Dimension(165, 35));
        courseEndDate.setMaximumSize(new Dimension(165, 35));

        courseStartDate.setAlignmentX(CENTER_ALIGNMENT);
        courseStartDateLabel.setAlignmentX(CENTER_ALIGNMENT);
        courseEndDate.setAlignmentX(CENTER_ALIGNMENT);
        courseEndDateLabel.setAlignmentX(CENTER_ALIGNMENT);

        dateInfoPanel.add(Box.createVerticalStrut(50));
        dateInfoPanel.add(courseStartDateLabel);
        dateInfoPanel.add(courseStartDate);
        dateInfoPanel.add(Box.createVerticalStrut(20));
        dateInfoPanel.add(courseEndDateLabel);
        dateInfoPanel.add(courseEndDate);

        inputPanel.add(classInfoPanel);
        inputPanel.add(dateInfoPanel);

        JPanel notesPanel = createNotesPanel();
        notesPanel.setOpaque(false);
        JLabel notesLabel = createLabel("Course Notes", new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        courseNote = createdTextField(Color.decode("#D9D9D9"));

        // If this is an Update Operation then we shall Fill the Text Field with the
        // Course Notes
        courseNote.setText(
                course != null
                        ? course.getNotes()
                        : "");

        courseNote.setPreferredSize(new Dimension(460, 70));
        courseNote.setMaximumSize(new Dimension(460, 70));

        courseNote.setAlignmentX(CENTER_ALIGNMENT);
        notesLabel.setAlignmentX(CENTER_ALIGNMENT);

        notesPanel.add(notesLabel);
        notesPanel.add(courseNote);

        JPanel wrapper = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 30));

        wrapper.add(notesPanel);
        wrapper.setOpaque(false);
        classDetailsPanel.add(inputPanel);
        classDetailsPanel.add(wrapper);

        // If isUpdate is false then we will create Class, else we will create the
        // Update Button
        if (isUpdate == false) {
            createCourseBtn = createButton("Create Course");
            createCourseBtn.setAlignmentX(RIGHT_ALIGNMENT);
            classDetailsPanel.add(createCourseBtn);
            createCourseBtn.addActionListener(e -> {
                System.out.println(
                        "New Course " + courseName.getText() + " - " + courseCode.getText() + " is created and saved");
                createCourse();
            });
        } else {
            updateCourseBtn = createButton("Update Course");
            updateCourseBtn.setAlignmentX(RIGHT_ALIGNMENT);
            classDetailsPanel.add(updateCourseBtn);
            updateCourseBtn.addActionListener(e -> {
                updateCourse();
            });
        }

        cancelCourseBtn = createButton("Cancel");
        cancelCourseBtn.setAlignmentX(RIGHT_ALIGNMENT);
        classDetailsPanel.add(cancelCourseBtn);
        // If Cancel Button is pressed just close the current Frame.
        cancelCourseBtn.addActionListener(e -> {
            dispose();
        });

        inputPanel.setOpaque(false);
        classInfoPanel.setOpaque(false);
        dateInfoPanel.setOpaque(false);

        JPanel courseFormPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 30));

        courseFormPanel.add(classDetailsPanel);

        add(courseFormPanel, BorderLayout.CENTER);
        displayFrame();
    }

    JPanel createDetailsPanel() {
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));

        return detailsPanel;
    }

    JPanel createInputPanel() {
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(1, 2));

        return inputPanel;
    }

    JPanel createClassInfoPanel() {
        JPanel classInfoPanel = new JPanel();
        classInfoPanel.setLayout(new BoxLayout(classInfoPanel, BoxLayout.Y_AXIS));

        return classInfoPanel;
    }

    JPanel createDateInfoPanel() {
        JPanel dateInfoPanel = new JPanel();
        dateInfoPanel.setLayout(new BoxLayout(dateInfoPanel, BoxLayout.Y_AXIS));

        return dateInfoPanel;
    }

    JPanel createNotesPanel() {
        JPanel notesPanel = new JPanel();

        notesPanel.setLayout(new BoxLayout(notesPanel, BoxLayout.Y_AXIS));

        return notesPanel;
    }

    // JPanel createSemesterPanel(){

    // }

    // JPanel createDatePanel(){

    // }

    // JPanel createActionPanel(){

    // }

    void initializeListeners() {
    }

    void validateInput() {

    }

    void createCourse() {

        // Format the Dates into Local Date Format to be used by the Course Class for
        // initialisation
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        startDate = LocalDate.parse(courseStartDate.getText(), formatter);

        endDate = LocalDate.parse(courseEndDate.getText(), formatter);

        Course course = new Course(courseName.getText(), courseCode.getText(), startDate, endDate,
                courseNote.getText());
        DatabaseManager.saveCourse(course);
        dashboardFrame.revalidateDashboard();
        dispose();
    }

    void updateCourse() {

        // Format the Dates into Local Date Format to be used by the Course Class for
        // initialisation
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        startDate = LocalDate.parse(courseStartDate.getText(), formatter);

        endDate = LocalDate.parse(courseEndDate.getText(), formatter);

        course.setCourseName(courseName.getText());
        course.setNotes(courseNote.getText());
        course.setCourseNum(courseCode.getText());
        course.setStartDate(startDate);
        course.setEnddate(endDate);

        int result = DatabaseManager.updateCourse(course);

        if (result > 0) {
            System.out.println("Update in db success");
            dashboardFrame.revalidateDashboard();
            dispose();
        } else {
            System.out.println("Update failed for course : " + course.getName());
        }

    }

    void cancelCourseCreation() {

    }

}
