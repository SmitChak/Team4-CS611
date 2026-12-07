package gui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;


/**
 * Used to manually test the reusable GUI components
 * and layout provided by the BaseFrame superclass.
 */

public class TestBaseFrame extends BaseFrame{
    public TestBaseFrame()
    {
        super("Grading Assistant", 500, 433);

        super.createHeader("Instructor Sign In","Test", true);

        JPanel testPanel = new JPanel();
        testPanel.setLayout(new BoxLayout(testPanel, BoxLayout.Y_AXIS));

        //LABEL TEST & TEXT FIELD TEST
        JLabel username = super.createLabel("Username");
        JLabel password = super.createLabel("Password");

        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JTextField usernameTextField = super.createdTextField();
        JPasswordField passwordField = super.creatPasswordField();

        usernameTextField.setPreferredSize(new Dimension(240, 30)); //To be used like this        
        usernamePanel.add(username);
        usernamePanel.add(usernameTextField);

        usernamePanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 0, 0));
        usernamePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, usernamePanel.getPreferredSize().height));
        testPanel.add(usernamePanel);

        passwordField.setPreferredSize(new Dimension(240, 30)); //To be used like this
        passwordPanel.add(password);
        passwordPanel.add(passwordField);
        
        passwordPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 0, 0));
        passwordPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, passwordPanel.getPreferredSize().height));
        testPanel.add(passwordPanel);

        super.add(testPanel, BorderLayout.CENTER);
        //LABEL TEST

        //BUTTON TEST
        JButton button = super.createButton("Log In");    

        button.setAlignmentX(CENTER_ALIGNMENT);
        testPanel.add(button);

        super.add(testPanel, BorderLayout.CENTER);    
        //BUTTON TEST


        super.setVisible(true);


    }

    public static void main(String[] args) {
        new TestBaseFrame();
    }
}
