package gui;

import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import models.Instructor;
import gui.DashboardFrame;

import java.awt.BorderLayout;
import java.awt.Dimension;

/**
 * Creates the instructor login page, handles user input,
 * validates login credentials and displays authentication messages.
 * Extends BaseFrame to reuse common GUI components.
 */

public class LoginFrame extends BaseFrame {

    private JButton loginButton;
    private JTextField usernameTextField;
    private JPasswordField passwordField;
    private JPanel loginPanel;

    private Instructor instructor;

    private JLabel msg;
    private JLabel okmsg;

    // Constructor that calls the superclass constructor
    public LoginFrame() {
        super("Grading Assistant", 500, 433);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        instructor = new Instructor();
        initializeLoginForm();
    }

    // Creates and arranges the login components
    void initializeLoginForm() {

        // Create a common Login Panel which will house the other components
        loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));

        super.createHeader("Instructor Sign In", "", true);

        // Create Username & Password Labels
        JLabel username = super.createLabel("Username");
        JLabel password = super.createLabel("Password");

        username.setPreferredSize(new Dimension(105, 30));
        password.setPreferredSize(new Dimension(105, 30));

        // Create Username & Password Panels
        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // Username & Password Fields to input
        usernameTextField = super.createdTextField();
        passwordField = super.creatPasswordField();

        usernameTextField.setPreferredSize(new Dimension(240, 30));
        usernamePanel.add(username);
        usernamePanel.add(usernameTextField);

        usernamePanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 0, 0));
        usernamePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, usernamePanel.getPreferredSize().height));
        loginPanel.add(usernamePanel);

        passwordField.setPreferredSize(new Dimension(240, 30));
        passwordPanel.add(password);
        passwordPanel.add(passwordField);

        passwordPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 0, 0));
        passwordPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, passwordPanel.getPreferredSize().height));
        loginPanel.add(passwordPanel);

        // Create a button
        loginButton = super.createButton("Log In");

        loginButton.setAlignmentX(CENTER_ALIGNMENT);
        getRootPane().setDefaultButton(loginButton);

        loginPanel.add(loginButton);

        // Set Default msg then change it with .setText
        msg = setErrorMessage("");
        okmsg = setOKMessage("");

        loginPanel.add(msg);
        loginPanel.add(okmsg);

        super.add(loginPanel, BorderLayout.CENTER);
        initializeListeners();
        displayFrame();
    }

    // Registers button event listeners
    void initializeListeners() {
        loginButton.addActionListener(e -> {
            handleLogin();
        });
    }

    // Retrieves credentials and invokes authentication
    void handleLogin() {

        String username = usernameTextField.getText();
        String password = String.valueOf(passwordField.getPassword());

        // Hide previous messages
        msg.setVisible(false);
        okmsg.setVisible(false);

        if (username.trim().isEmpty() || password.isEmpty()) {
            msg.setText("Username & Password are mandatory fields!");
            msg.setVisible(true);
        } else if (instructor.authenticateUser(username, password)) {
            okmsg.setText("Login Successful!");
            msg.setVisible(false);
            okmsg.setVisible(true);
            showDashboard();

        } else {

            msg.setText("Invalid username or password.");
            msg.setVisible(true);

            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }

        loginPanel.revalidate();
        loginPanel.repaint();

    }

    // Opens the dashboard after successful authentication
    void showDashboard() {
        dispose();
        DashboardFrame dashboardFrame = new DashboardFrame();
    }
}
