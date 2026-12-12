package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import db.DatabaseManager;
import models.AssignmentType;
import models.Course;
import models.GradebookWeight;

/**
 * Lets the professor set the weight of each assignment type.
 * Opens from the "Set Weights" button in AssignmentFrame.
 * The weights must add up to 100%.
 */
public class GradebookWeightFrame extends BaseFrame {

    private Course course;
    private AssignmentType[] types = AssignmentType.values();

    private JTable weightTable;
    private JLabel statusLabel;

    GradebookWeightFrame(Course course) {
        super("Grading Assistant", 700, 500);
        // No Log Out button here. This window has Cancel instead.
        createHeader("Assignments & Weights", course.getName() + " - " + course.getCourseNum(), true);
        this.course = course;
        initializeFrame();
        // Closing this window only closes this window, not the whole app
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        displayFrame();
    }

    void initializeFrame() {
        // Cancel goes in the top right
        JPanel cancelPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20));
        cancelPanel.setOpaque(false);
        JButton cancelButton = createButton("Cancel");
        cancelButton.setPreferredSize(new Dimension(120, 35));
        cancelButton.addActionListener(e -> {
            dispose();
        });
        cancelPanel.add(cancelButton);
        getHeaderPanel().add(cancelPanel, BorderLayout.EAST);

        // White box with the weights table
        JPanel weightsPanel = new JPanel(new BorderLayout(0, 10));
        weightsPanel.setBackground(Color.WHITE);
        weightsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(createLabel("Assignment Weights"));
        titlePanel.add(createLabel("The weights must add up to 100%", new Font(Font.SANS_SERIF, Font.PLAIN, 14)));
        weightsPanel.add(titlePanel, BorderLayout.NORTH);

        String[] columns = { "Assignment Type", "Weight %" };
        Object[][] data = new Object[types.length][columns.length];
        GradebookWeight weights = course.getGradebookWeight();

        for (int i = 0; i < types.length; i++) {
            data[i][0] = types[i];
            data[i][1] = AssignmentFrame.formatNumber(weights.getWeight(types[i]));
        }

        // Only the weight column (index 1) can be edited
        weightTable = createJTable(data, columns, 1);
        weightTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        weightTable.setRowHeight(28);
        weightTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 15));
        weightsPanel.add(new JScrollPane(weightTable), BorderLayout.CENTER);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        contentPanel.add(weightsPanel, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // Footer with the error message and Save button
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        statusLabel = showMessages(" ");
        statusLabel.setForeground(Color.RED);

        JButton saveButton = createButton("Save Weights");
        saveButton.addActionListener(e -> {
            saveWeights();
        });

        footerPanel.add(statusLabel);
        footerPanel.add(saveButton);
        add(footerPanel, BorderLayout.SOUTH);
    }

    // Checks the weights, saves them, and closes the window.
    // Nothing is saved if a weight is missing or they don't add up to 100.
    void saveWeights() {
        // Finish any edit that is still open, so Save sees the new value
        if (weightTable.isEditing()) {
            weightTable.getCellEditor().stopCellEditing();
        }

        GradebookWeight newWeights = new GradebookWeight();
        double total = 0;

        for (int i = 0; i < types.length; i++) {
            double value;
            try {
                value = Double.parseDouble(String.valueOf(weightTable.getValueAt(i, 1)).trim());
            } catch (NumberFormatException e) {
                statusLabel.setText(types[i] + " needs a number.");
                return;
            }

            if (Double.isNaN(value) || !newWeights.setWeightType(types[i], value)) {
                statusLabel.setText(types[i] + " must be between 0 and 100.");
                return;
            }
            total += value;
        }

        if (!newWeights.isValid()) {
            statusLabel.setText("The weights add up to " + AssignmentFrame.formatNumber(total) + "%, not 100%.");
            return;
        }

        GradebookWeight oldWeights = course.getGradebookWeight();
        course.setGradebookWeight(newWeights);

        if (DatabaseManager.saveGradebookWeights(course) == -1) {
            // Put the old weights back so the course matches the database
            course.setGradebookWeight(oldWeights);
            statusLabel.setText("Could not save the weights. See the console for details.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Weights saved.");
        dispose();
    }
}
