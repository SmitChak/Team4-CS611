package gui;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

public class CreateCoursesFrame extends BaseFrame {

    JTextField courseName;
    JTextField courseCode;

    JButton createCourseBtn;
    JButton cancelCourseBtn;

    JTextField courseNote;

    // Below 2 to be changed to Date type later
    JTextField courseStartDate;
    JTextField courseEndDate;

    CreateCoursesFrame() {
        super("Grading Assistant", 750, 700);
        createHeader("Add New Course", "", false);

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
        courseCode = createdTextField(Color.decode("#D9D9D9"));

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

        courseStartDate = createdTextField(Color.decode("#D9D9D9"));
        courseEndDate = createdTextField(Color.decode("#D9D9D9"));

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

        createCourseBtn = createButton("Create Course");
        initializeListeners();

        createCourseBtn.setAlignmentX(RIGHT_ALIGNMENT);
        classDetailsPanel.add(createCourseBtn);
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
        createCourseBtn.addActionListener(e ->{
            System.out.println("New Course " + courseName.getText() + " - " + courseCode.getText() + " is created and saved");
            createCourse();
            dispose();
        });
    }

    void validateInput() {

    }

    void createCourse() {

    }

    void cancelCourseCreation() {

    }

    public static void main(String[] args) {
        new CreateCoursesFrame();
    }
}
