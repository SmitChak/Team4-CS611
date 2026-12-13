package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import db.DatabaseManager;
import models.Assignment;
import models.AssignmentType;
import models.Course;
import models.FinalGradeScale;

/**
 * Lets the professor add, edit and delete assignments, choose a type for
 * each one, and set the course's letter grade scale. The category weights
 * are set in GradebookWeightFrame, which opens from the "Set Weights" button.
 */
public class AssignmentFrame extends BaseFrame {

    private Course course;
    private DashboardFrame dashboardFrame;

    private List<Assignment> assignmentList;
    JTable assignmentTable;

    private FinalGradeScale gradeScale;
    // Letter grade -> text field for its minimum percentage
    Map<String, JTextField> minFields = new LinkedHashMap<>();
    // Letter grade -> label showing which whole-number grades get that letter
    Map<String, JLabel> rangeLabels = new LinkedHashMap<>();

    JLabel statusLabel;

    AssignmentFrame(Course course, DashboardFrame dashboardFrame) {
        super("Grading Assistant", 1200, 650);
        createHeader("Assignments & Weights", course.getName() + " - " + course.getCourseNum(), false);
        this.course = course;
        this.dashboardFrame = dashboardFrame;
        assignmentList = DatabaseManager.getAllAssignments(course);
        gradeScale = DatabaseManager.getGradeScale(course);
        initializeFrame();
        // Closing this window only closes this window, not the whole app
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        displayFrame();
    }

    void initializeFrame() {
        // "Set Weights" goes in the top right, next to Log Out
        JButton weightsButton = createButton("Set Weights");
        weightsButton.setPreferredSize(new Dimension(120, 35));
        weightsButton.addActionListener(e -> {
            new GradebookWeightFrame(course);
        });
        getLogoutPanel().add(weightsButton, 0);

        // Assignment list on the left, grade scale on the right
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        contentPanel.add(createAssignmentPanel());
        contentPanel.add(createGradeScalePanel());
        add(contentPanel, BorderLayout.CENTER);

        // Footer with the status message and buttons
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));

        statusLabel = showMessages(" ");

        JButton resetButton = createButton("Reset Scale");
        resetButton.addActionListener(e -> {
            resetGradeScale();
        });

        JButton saveButton = createButton("Save Types & Scale");
        saveButton.addActionListener(e -> {
            save();
        });

        JButton closeButton = createButton("Close");
        closeButton.addActionListener(e -> {
            if (dashboardFrame != null) {
                dashboardFrame.revalidateDashboard();
            }
            dispose();
        });

        footerPanel.add(statusLabel);
        footerPanel.add(resetButton);
        footerPanel.add(saveButton);
        footerPanel.add(closeButton);
        add(footerPanel, BorderLayout.SOUTH);
    }

    // A white box with a title and a short description, like the dashboard cards
    JPanel createSectionPanel(String title, String description) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(createLabel(title));
        titlePanel.add(createLabel(description, new Font(Font.SANS_SERIF, Font.PLAIN, 14)));

        panel.add(titlePanel, BorderLayout.NORTH);
        return panel;
    }

    // Table of assignments with Add, Edit and Delete buttons under it.
    // The type column is a dropdown.
    JPanel createAssignmentPanel() {
        JPanel panel = createSectionPanel("Assignment List",
                "Click a type to change it. Importing a CSV also adds assignments.");

        String[] columns = { "Assignment", "Max Points", "Assignment Type" };
        Object[][] data = new Object[assignmentList.size()][columns.length];

        for (int i = 0; i < assignmentList.size(); i++) {
            Assignment assignment = assignmentList.get(i);
            data[i][0] = assignment.getAssignmentName();
            data[i][1] = formatNumber(assignment.getMaxPoints());
            data[i][2] = assignment.getAssignmentType();
        }

        // Only the type column (index 2) can be edited
        assignmentTable = createJTable(data, columns, 2);
        JComboBox<AssignmentType> typeDropdown = new JComboBox<>(AssignmentType.values());
        assignmentTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(typeDropdown));

        // One row at a time, so Edit and Delete know which assignment to use
        assignmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Give the assignment names the most room
        assignmentTable.getColumnModel().getColumn(0).setPreferredWidth(260);
        assignmentTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        assignmentTable.getColumnModel().getColumn(2).setPreferredWidth(190);

        assignmentTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        assignmentTable.setRowHeight(28);
        assignmentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 15));

        panel.add(new JScrollPane(assignmentTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonPanel.setOpaque(false);

        JButton addButton = createButton("Add Assignment");
        addButton.addActionListener(e -> {
            showAddForm();
        });

        JButton editButton = createButton("Edit");
        editButton.addActionListener(e -> {
            showEditForm();
        });

        JButton deleteButton = createButton("Delete");
        deleteButton.addActionListener(e -> {
            confirmDelete();
        });

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    // Asks for a new assignment's details, then adds it
    void showAddForm() {
        stopEditing();
        AssignmentForm form = new AssignmentForm("", "", AssignmentType.UNASSIGNED);

        // Keep showing the form until it's filled in correctly or cancelled
        while (form.show(this, "Add Assignment")) {
            String error = addAssignment(form.getName(), form.getMaxPoints(), form.getType());
            if (error == null) {
                showOk("Added " + form.getName().trim() + ".");
                return;
            }
            JOptionPane.showMessageDialog(this, error, "Add Assignment", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Shows the selected assignment's details so they can be changed
    void showEditForm() {
        stopEditing();
        int row = assignmentTable.getSelectedRow();
        if (row == -1) {
            showError("Select an assignment to edit.");
            return;
        }

        Assignment assignment = assignmentList.get(row);
        AssignmentForm form = new AssignmentForm(assignment.getAssignmentName(),
                formatNumber(assignment.getMaxPoints()), (AssignmentType) assignmentTable.getValueAt(row, 2));

        while (form.show(this, "Edit Assignment")) {
            String error = editAssignment(row, form.getName(), form.getMaxPoints(), form.getType());
            if (error == null) {
                showOk("Saved changes to " + assignment.getAssignmentName() + ".");
                return;
            }
            JOptionPane.showMessageDialog(this, error, "Edit Assignment", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Asks before deleting the selected assignment, since its grades go too
    void confirmDelete() {
        stopEditing();
        int row = assignmentTable.getSelectedRow();
        if (row == -1) {
            showError("Select an assignment to delete.");
            return;
        }

        String name = assignmentList.get(row).getAssignmentName();
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + name + "\"?\nEvery student's grade for it will be deleted too.",
                "Delete Assignment", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String error = deleteAssignment(row);
        if (error == null) {
            showOk("Deleted " + name + ".");
        } else {
            showError(error);
        }
    }

    // Adds a new assignment to the course and the table.
    // Returns an error message, or null if it worked.
    String addAssignment(String name, String maxPointsText, AssignmentType type) {
        String error = checkAssignment(name, maxPointsText, null);
        if (error != null) {
            return error;
        }

        Assignment assignment = new Assignment(name.trim(), course, Double.parseDouble(maxPointsText.trim()));
        assignment.setAssignmentType(type);

        if (DatabaseManager.saveAssignment(assignment) <= 0) {
            return "The assignment could not be saved. See the console for details.";
        }

        assignmentList.add(assignment);
        getTableModel().addRow(new Object[] {
                assignment.getAssignmentName(), formatNumber(assignment.getMaxPoints()), type });
        return null;
    }

    // Changes the assignment in the given row.
    // Returns an error message, or null if it worked.
    String editAssignment(int row, String name, String maxPointsText, AssignmentType type) {
        Assignment assignment = assignmentList.get(row);
        String error = checkAssignment(name, maxPointsText, assignment);
        if (error != null) {
            return error;
        }

        // Keep the old values in case the save fails
        String oldName = assignment.getAssignmentName();
        double oldMaxPoints = assignment.getMaxPoints();
        AssignmentType oldType = assignment.getAssignmentType();

        assignment.setAssignmentName(name.trim());
        assignment.setMaxPoints(Double.parseDouble(maxPointsText.trim()));
        assignment.setAssignmentType(type);

        if (DatabaseManager.updateAssignment(assignment) <= 0) {
            assignment.setAssignmentName(oldName);
            assignment.setMaxPoints(oldMaxPoints);
            assignment.setAssignmentType(oldType);
            return "The changes could not be saved. See the console for details.";
        }

        DefaultTableModel model = getTableModel();
        model.setValueAt(assignment.getAssignmentName(), row, 0);
        model.setValueAt(formatNumber(assignment.getMaxPoints()), row, 1);
        model.setValueAt(type, row, 2);
        return null;
    }

    // Deletes the assignment in the given row, along with its grades.
    // Returns an error message, or null if it worked.
    String deleteAssignment(int row) {
        Assignment assignment = assignmentList.get(row);

        if (DatabaseManager.deleteAssignment(assignment) < 0) {
            return "The assignment could not be deleted. See the console for details.";
        }

        assignmentList.remove(row);
        getTableModel().removeRow(row);
        return null;
    }

    // Checks the name and max points typed into the form.
    // Returns an error message, or null if they're fine.
    // "editing" is the assignment being edited (null when adding), so it
    // doesn't count as a duplicate of itself.
    String checkAssignment(String name, String maxPointsText, Assignment editing) {
        if (name == null || name.trim().isEmpty()) {
            return "Enter a name.";
        }

        for (Assignment other : assignmentList) {
            if (other != editing && other.getAssignmentName().equalsIgnoreCase(name.trim())) {
                return "This course already has an assignment called " + other.getAssignmentName() + ".";
            }
        }

        double maxPoints;
        try {
            maxPoints = Double.parseDouble(maxPointsText.trim());
        } catch (NumberFormatException e) {
            return "Max points needs a number.";
        }

        if (!Double.isFinite(maxPoints) || maxPoints <= 0) {
            return "Max points must be more than 0.";
        }

        return null;
    }

    DefaultTableModel getTableModel() {
        return (DefaultTableModel) assignmentTable.getModel();
    }

    // One row per letter: the letter, its minimum percentage, and the grades it covers
    JPanel createGradeScalePanel() {
        JPanel panel = createSectionPanel("Final Grade Scale", "Set the minimum percentage for each letter grade");

        JPanel rowsPanel = new JPanel(new GridLayout(0, 3, 10, 4));
        rowsPanel.setOpaque(false);

        Font headerFont = new Font(Font.SANS_SERIF, Font.BOLD, 15);
        Font rowFont = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
        rowsPanel.add(createLabel("Letter", headerFont));
        rowsPanel.add(createLabel("Minimum %", headerFont));
        rowsPanel.add(createLabel("Grades Covered", headerFont));

        for (Map.Entry<String, Double> entry : gradeScale.getThresholds().entrySet()) {
            String letter = entry.getKey();

            JTextField minField = createdTextField();
            minField.setText(formatNumber(entry.getValue()));
            minField.setFont(rowFont);
            // F always starts at 0 so every grade gets a letter
            if (letter.equals("F")) {
                minField.setEditable(false);
            }

            JLabel rangeLabel = createLabel("", rowFont);

            rowsPanel.add(createLabel(letter, rowFont));
            rowsPanel.add(minField);
            rowsPanel.add(rangeLabel);

            minFields.put(letter, minField);
            rangeLabels.put(letter, rangeLabel);
        }
        updateRangeLabels();

        // Keep the rows at the top instead of stretching them to fill the box
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(rowsPanel, BorderLayout.NORTH);
        panel.add(holder, BorderLayout.CENTER);
        return panel;
    }

    // Shows which whole-number grades get each letter, e.g. A- covers 90 to 92.
    // Final grades are rounded to a whole number before getting a letter.
    void updateRangeLabels() {
        Map<String, Double> thresholds = gradeScale.getThresholds();
        List<String> letters = new ArrayList<>(thresholds.keySet());

        for (int i = 0; i < letters.size(); i++) {
            int low = (int) Math.ceil(thresholds.get(letters.get(i)));
            String text;

            if (i == 0) {
                text = low + " and up";
            } else {
                int high = (int) Math.ceil(thresholds.get(letters.get(i - 1))) - 1;
                text = low <= high ? low + " to " + high : "none";
            }
            rangeLabels.get(letters.get(i)).setText(text);
        }
    }

    // Fills in the standard scale. It isn't saved until Save is clicked.
    void resetGradeScale() {
        FinalGradeScale standard = new FinalGradeScale(course.getCourseId());
        for (Map.Entry<String, Double> entry : standard.getThresholds().entrySet()) {
            minFields.get(entry.getKey()).setText(formatNumber(entry.getValue()));
        }
        showOk("Standard scale filled in. Click Save to keep it.");
    }

    // Saves the assignment types and the grade scale.
    // Nothing is saved if the grade scale has a mistake.
    void save() {
        stopEditing();

        FinalGradeScale newScale = readGradeScale();
        if (newScale == null) {
            return;
        }

        int failed = saveAssignmentTypes();

        if (DatabaseManager.saveGradeScale(newScale) == -1) {
            failed++;
        } else {
            gradeScale = newScale;
            updateRangeLabels();
        }

        if (failed == 0) {
            showOk("Saved.");
        } else {
            showError("Some changes could not be saved. See the console for details.");
        }
    }

    // Reads the grade scale from the text fields.
    // Shows an error and returns null if a value is missing or out of order.
    FinalGradeScale readGradeScale() {
        Map<String, Double> values = new LinkedHashMap<>();
        String higherLetter = null;

        for (Map.Entry<String, JTextField> entry : minFields.entrySet()) {
            String letter = entry.getKey();

            if (letter.equals("F")) {
                values.put(letter, 0.0);
                continue;
            }

            double value;
            try {
                value = Double.parseDouble(entry.getValue().getText().trim());
            } catch (NumberFormatException e) {
                showError(letter + " needs a number.");
                return null;
            }

            if (Double.isNaN(value) || value <= 0 || value > 100) {
                showError(letter + " must be above 0 and at most 100.");
                return null;
            }

            if (higherLetter != null && value >= values.get(higherLetter)) {
                showError(letter + " must be lower than " + higherLetter + ".");
                return null;
            }

            values.put(letter, value);
            higherLetter = letter;
        }

        return new FinalGradeScale(gradeScale.getFinalGradeScaleId(), course.getCourseId(), values);
    }

    // Saves each assignment whose type was changed. Returns how many failed.
    int saveAssignmentTypes() {
        int failed = 0;
        for (int i = 0; i < assignmentList.size(); i++) {
            Assignment assignment = assignmentList.get(i);
            AssignmentType chosen = (AssignmentType) assignmentTable.getValueAt(i, 2);

            if (chosen != assignment.getAssignmentType()) {
                assignment.setAssignmentType(chosen);
                if (DatabaseManager.saveAssignment(assignment) == -1) {
                    failed++;
                }
            }
        }
        return failed;
    }

    // Finishes any dropdown edit that is still open, so Save sees the new value
    void stopEditing() {
        if (assignmentTable != null && assignmentTable.isEditing()) {
            assignmentTable.getCellEditor().stopCellEditing();
        }
    }

    void showError(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(message);
    }

    void showOk(String message) {
        statusLabel.setForeground(new Color(0, 128, 0));
        statusLabel.setText(message);
    }

    // Shows 10.0 as "10", but keeps 92.5 as "92.5"
    static String formatNumber(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    // The name / max points / type form used by Add and Edit
    private static class AssignmentForm {
        private JTextField nameField = new JTextField(20);
        private JTextField maxPointsField = new JTextField(20);
        private JComboBox<AssignmentType> typeDropdown = new JComboBox<>(AssignmentType.values());
        private JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));

        AssignmentForm(String name, String maxPoints, AssignmentType type) {
            nameField.setText(name);
            maxPointsField.setText(maxPoints);
            typeDropdown.setSelectedItem(type);

            panel.add(new JLabel("Name"));
            panel.add(nameField);
            panel.add(new JLabel("Max Points"));
            panel.add(maxPointsField);
            panel.add(new JLabel("Assignment Type"));
            panel.add(typeDropdown);
        }

        // Shows the form. Returns true if OK was clicked.
        boolean show(Component parent, String title) {
            int choice = JOptionPane.showConfirmDialog(parent, panel, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            return choice == JOptionPane.OK_OPTION;
        }

        String getName() {
            return nameField.getText();
        }

        String getMaxPoints() {
            return maxPointsField.getText();
        }

        AssignmentType getType() {
            return (AssignmentType) typeDropdown.getSelectedItem();
        }
    }
}
