package gui;

import java.awt.*;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.BorderFactory;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

/**
 * Abstract superclass for all GUI frames in the grading system.
 * Provides common window settings, headers, buttons, labels,
 * input fields and feedback messages to maintain a consistent GUI
 * and reduce code duplication across pages.
 */

public abstract class BaseFrame extends JFrame {

    private JPanel headerPanel;
    private JButton logOut;
    private JPanel logOutPanel;
    private String title;

    private int width;
    private int height;

    BaseFrame(String title, int width, int height) {
        // Initialises title, width and height of the window
        this.title = title;
        this.width = width;
        this.height = height;

        // Intialises the header and content Panel
        headerPanel = new JPanel();

        // Initialises the Frame
        intializeFrame();
    }

    // Initialises JFrame Class from java swing
    private void intializeFrame() {

        // Create a JFrame Object with the specified title
        setTitle(title);

        // Set the Dimension of the content window
        // setSize(width, height);

        // Set the default close operation of the window to DISPOSE on close
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Set Window location to the center of the screen
        setLocationRelativeTo(null);

        // Set Background Color to White for now (Will check if this needs to be sent as
        // a configuration to the constructor)
        getContentPane().setBackground(Color.decode("#D9D9D9"));
        headerPanel.setBackground(Color.decode("#D9D9D9"));

        // Set Resize to False - Since we do not support Auto Scaling properly at this
        // point
        setResizable(false);
        // setMinimumSize(new Dimension(width, height));

        // Set Default Frame Layout
        setLayout(new BorderLayout());

    }

    void displayFrame() {
        Rectangle screenBounds = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        setSize(
                Math.min(width, screenBounds.width),
                Math.min(height, screenBounds.height));

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Returns haderPanel
    protected JPanel getHeaderPanel() {
        return headerPanel;
    }

    // Returns Logout Panel
    JPanel getLogoutPanel() {
        return logOutPanel;
    }

    // Creates a common Header
    protected void createHeader(String title, String subtitle, boolean hideLogout) {
        // Import the BU Icon

        ImageIcon rawIcon = new ImageIcon(
                BaseFrame.class.getResource("/icons/BU_icon_cropped.png"));

        Image scaledImg = rawIcon.getImage()
                .getScaledInstance(140, -1, Image.SCALE_SMOOTH);

        ImageIcon logoIcon = new ImageIcon(scaledImg);

        // Set headerPanel 's layout to Border Layout so that we can use it to set the
        // Icon on the WEST side
        headerPanel.setLayout(new BorderLayout());

        // Create a JLabel to store the BU icon - left alligned
        JLabel logoLabel = new JLabel(logoIcon);

        // Add the Jlable to our JPanel
        headerPanel.add(logoLabel, BorderLayout.WEST);

        logOutPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 20, 20));

        logOutPanel.setOpaque(false);

        headerPanel.add(logOutPanel, BorderLayout.EAST);
        // If it is a Login Page then dont add the Logout Button else add it
        if (!hideLogout) {
            logOut = createButton("Log Out");
            logOut.setPreferredSize(new Dimension(120, 35));
            logOutPanel.add(logOut);
            logOut.addActionListener(e -> {
                dispose();
                new LoginFrame();
            });
        }
        // Create a new JPanel for the Title & Subtitle since they will use a seperate
        // LayoutManager (BoxLayout)
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        // JLabel to store Header Title
        JLabel headerTitle = new JLabel(title, JLabel.CENTER);
        headerTitle.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        headerTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));

        headerTitle.setAlignmentX(CENTER_ALIGNMENT);

        // Add the Jlable to our JPanel
        titlePanel.add(headerTitle);
        titlePanel.setOpaque(false);

        // If Subtitle Present then Use it as well
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            JLabel subHeaderTitle = new JLabel(subtitle, JLabel.CENTER);
            subHeaderTitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
            subHeaderTitle.setAlignmentX(CENTER_ALIGNMENT);

            titlePanel.add(subHeaderTitle);
            titlePanel.setOpaque(false);
        }

        // Add our titlePanel to HeaderPanel
        headerPanel.add(titlePanel, BorderLayout.CENTER);

        // Add our JPanel to our JFrame
        add(headerPanel, BorderLayout.NORTH);
    }

    // Create a consistently styled button.
    protected JButton createButton(String text) {

        JButton button = new JButton(text);

        Dimension preferred = button.getPreferredSize();

        button.setPreferredSize(new Dimension(
                Math.max(120, preferred.width + 20),
                Math.max(35, preferred.height)));

        return button;
    }

    // Create consistently styled text labels.
    protected JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        return label;
    }

    // Create consistently styled text labels & provide custom fonts.
    protected JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);

        return label;
    }

    // Create a reusable styled text input field.
    protected JTextField createdTextField() {
        JTextField textField = new JTextField();
        return textField;
    }

    // Custom Input Text Method with Background Color
    protected JTextField createdTextField(Color color) {
        JTextField textField = new JTextField();
        textField.setBackground(color);
        return textField;
    }

    // Create an input field that masks sensitive text.
    protected JPasswordField creatPasswordField() {
        JPasswordField passwordField = new JPasswordField();
        return passwordField;
    }

    // Display feedback to the instructor. Eg: Invalid Login Credential / Class
    // Created Succesfully !
    // Will Check this later (TODO)
    protected JLabel showMessages(String message) {
        JLabel feedbackMessage = new JLabel(message);

        feedbackMessage.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        return feedbackMessage;
    }

    protected JLabel setErrorMessage(String message) {
        JLabel msg;
        msg = showMessages(message);
        msg.setForeground(Color.RED);
        msg.setAlignmentX(CENTER_ALIGNMENT);
        msg.setVisible(false);

        return msg;
    }

    protected JLabel setOKMessage(String message) {
        JLabel msg;
        msg = showMessages(message);
        msg.setForeground(Color.GREEN);
        msg.setAlignmentX(CENTER_ALIGNMENT);
        msg.setVisible(false);

        return msg;
    }

    protected JTable createJTable(Object[][] data, String[] columns, int editableColumn) {
        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only column index 3 is editable; all others behave like read-only JLabels
                return column == editableColumn;
            }
        };

        return new JTable(model);
    }
}
