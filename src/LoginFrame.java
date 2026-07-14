import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class LoginFrame extends JFrame {
    private ATMService atmService;
    private CardLayout cardLayout;
    private JPanel mainCardPanel;

    // Login Widgets
    private JTextField loginPhoneField;
    private JPasswordField loginPasscodeField;
    private JButton loginButton;
    private JLabel loginFeedbackLabel;

    // Register Widgets
    private JTextField regNameField;
    private JTextField regPhoneField;
    private JPasswordField regPasscodeField;
    private JPasswordField regConfirmPasscodeField;
    private JButton regButton;
    private JLabel regFeedbackLabel;

    public LoginFrame(ATMService service) {
        this.atmService = service;

        setTitle("UPI Pay - Secure Entrance");
        setSize(420, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainCardPanel = new JPanel(cardLayout);

        mainCardPanel.add(createLoginPanel(), "LOGIN");
        mainCardPanel.add(createRegisterPanel(), "REGISTER");

        add(mainCardPanel);
        cardLayout.show(mainCardPanel, "LOGIN");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(45, 45, 45, 45));

        JLabel titleLabel = new JLabel("UPI Pay");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 36));
        titleLabel.setForeground(new Color(142, 68, 173)); // Modern Purple accent
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Your Personal Banking & UPI Wallet");
        subtitleLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginPhoneField = new JTextField();
        loginPhoneField.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));
        loginPhoneField.putClientProperty("JTextField.placeholderText", "Enter 10-Digit Mobile Number");

        loginPasscodeField = new JPasswordField();
        loginPasscodeField.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));
        loginPasscodeField.putClientProperty("JTextField.placeholderText", "Enter 6-Digit App Passcode");

        loginFeedbackLabel = new JLabel("Enter details to sign in.");
        loginFeedbackLabel.setFont(new Font("Inter", Font.ITALIC, 12));
        loginFeedbackLabel.setForeground(Color.GRAY);
        loginFeedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton = new JButton("Unlock Wallet");
        loginButton.setMaximumSize(new Dimension(Short.MAX_VALUE, 42));
        loginButton.setBackground(new Color(142, 68, 173));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Inter", Font.BOLD, 15));
        loginButton.setEnabled(false);

        loginButton.addActionListener(e -> handleLogin());

        JButton toggleRegisterButton = new JButton("New to UPI Pay? Register Profile");
        toggleRegisterButton.setBorderPainted(false);
        toggleRegisterButton.setContentAreaFilled(false);
        toggleRegisterButton.setForeground(new Color(41, 128, 185));
        toggleRegisterButton.setFont(new Font("Inter", Font.BOLD, 12));
        toggleRegisterButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        toggleRegisterButton.addActionListener(e -> cardLayout.show(mainCardPanel, "REGISTER"));

        // Document Listener for Login Form
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validateLogin(); }
            public void removeUpdate(DocumentEvent e) { validateLogin(); }
            public void changedUpdate(DocumentEvent e) { validateLogin(); }
        };
        loginPhoneField.getDocument().addDocumentListener(dl);
        loginPasscodeField.getDocument().addDocumentListener(dl);

        // Layout Packing
        panel.add(Box.createVerticalStrut(10));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitleLabel);
        panel.add(Box.createVerticalStrut(40));

        panel.add(createLabelFieldWrapper("Registered Mobile Number"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(loginPhoneField);
        panel.add(Box.createVerticalStrut(25));

        panel.add(createLabelFieldWrapper("6-Digit App Passcode"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(loginPasscodeField);
        panel.add(Box.createVerticalStrut(25));

        panel.add(loginFeedbackLabel);
        panel.add(Box.createVerticalStrut(25));
        panel.add(loginButton);
        panel.add(Box.createVerticalGlue());
        panel.add(toggleRegisterButton);

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 45, 30, 45));

        JLabel titleLabel = new JLabel("Register Profile");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(new Color(142, 68, 173));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        regNameField = new JTextField();
        regNameField.setMaximumSize(new Dimension(Short.MAX_VALUE, 38));
        regNameField.putClientProperty("JTextField.placeholderText", "Your Full Name");

        regPhoneField = new JTextField();
        regPhoneField.setMaximumSize(new Dimension(Short.MAX_VALUE, 38));
        regPhoneField.putClientProperty("JTextField.placeholderText", "10-Digit Mobile Number");

        regPasscodeField = new JPasswordField();
        regPasscodeField.setMaximumSize(new Dimension(Short.MAX_VALUE, 38));
        regPasscodeField.putClientProperty("JTextField.placeholderText", "Choose 6-Digit Passcode");

        regConfirmPasscodeField = new JPasswordField();
        regConfirmPasscodeField.setMaximumSize(new Dimension(Short.MAX_VALUE, 38));
        regConfirmPasscodeField.putClientProperty("JTextField.placeholderText", "Confirm 6-Digit Passcode");

        regFeedbackLabel = new JLabel("All fields are required.");
        regFeedbackLabel.setFont(new Font("Inter", Font.ITALIC, 12));
        regFeedbackLabel.setForeground(Color.GRAY);
        regFeedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        regButton = new JButton("Create App Profile");
        regButton.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));
        regButton.setBackground(new Color(39, 174, 96));
        regButton.setForeground(Color.WHITE);
        regButton.setFont(new Font("Inter", Font.BOLD, 14));
        regButton.setEnabled(false);

        regButton.addActionListener(e -> handleRegister());

        JButton toggleLoginButton = new JButton("Already have Profile? Sign In");
        toggleLoginButton.setBorderPainted(false);
        toggleLoginButton.setContentAreaFilled(false);
        toggleLoginButton.setForeground(new Color(41, 128, 185));
        toggleLoginButton.setFont(new Font("Inter", Font.BOLD, 12));
        toggleLoginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        toggleLoginButton.addActionListener(e -> cardLayout.show(mainCardPanel, "LOGIN"));

        // Document Listener for Register form
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validateRegister(); }
            public void removeUpdate(DocumentEvent e) { validateRegister(); }
            public void changedUpdate(DocumentEvent e) { validateRegister(); }
        };
        regNameField.getDocument().addDocumentListener(dl);
        regPhoneField.getDocument().addDocumentListener(dl);
        regPasscodeField.getDocument().addDocumentListener(dl);
        regConfirmPasscodeField.getDocument().addDocumentListener(dl);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(25));

        panel.add(createLabelFieldWrapper("Full Name"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regNameField);
        panel.add(Box.createVerticalStrut(15));

        panel.add(createLabelFieldWrapper("Mobile Number"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regPhoneField);
        panel.add(Box.createVerticalStrut(15));

        panel.add(createLabelFieldWrapper("Create Passcode (6 digits)"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regPasscodeField);
        panel.add(Box.createVerticalStrut(15));

        panel.add(createLabelFieldWrapper("Confirm Passcode"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regConfirmPasscodeField);
        panel.add(Box.createVerticalStrut(20));

        panel.add(regFeedbackLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(regButton);
        panel.add(Box.createVerticalGlue());
        panel.add(toggleLoginButton);

        return panel;
    }

    private JPanel createLabelFieldWrapper(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setMaximumSize(new Dimension(Short.MAX_VALUE, 20));
        JLabel l = new JLabel(text);
        l.setFont(new Font("Inter", Font.BOLD, 12));
        p.add(l);
        return p;
    }

    private void validateLogin() {
        String phone = loginPhoneField.getText().trim();
        String code = new String(loginPasscodeField.getPassword()).trim();

        if (phone.isEmpty() || code.isEmpty()) {
            loginFeedbackLabel.setForeground(Color.GRAY);
            loginFeedbackLabel.setText("Enter details to sign in.");
            loginButton.setEnabled(false);
            return;
        }

        if (!phone.matches("\\d{10}")) {
            loginFeedbackLabel.setForeground(Color.RED);
            loginFeedbackLabel.setText("Mobile number must be exactly 10 digits.");
            loginButton.setEnabled(false);
            return;
        }

        if (!code.matches("\\d{6}")) {
            loginFeedbackLabel.setForeground(Color.RED);
            loginFeedbackLabel.setText("Passcode must be exactly 6 digits.");
            loginButton.setEnabled(false);
            return;
        }

        loginFeedbackLabel.setForeground(new Color(46, 204, 113));
        loginFeedbackLabel.setText("Format looks good! Select unlock.");
        loginButton.setEnabled(true);
    }

    private void validateRegister() {
        String name = regNameField.getText().trim();
        String phone = regPhoneField.getText().trim();
        String pass = new String(regPasscodeField.getPassword()).trim();
        String confirm = new String(regConfirmPasscodeField.getPassword()).trim();

        if (name.isEmpty() || phone.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            regFeedbackLabel.setForeground(Color.GRAY);
            regFeedbackLabel.setText("All fields are required.");
            regButton.setEnabled(false);
            return;
        }

        if (!phone.matches("\\d{10}")) {
            regFeedbackLabel.setForeground(Color.RED);
            regFeedbackLabel.setText("Mobile number must be exactly 10 digits.");
            regButton.setEnabled(false);
            return;
        }

        if (atmService.profileExists(phone)) {
            regFeedbackLabel.setForeground(Color.RED);
            regFeedbackLabel.setText("An account already exists for this mobile number.");
            regButton.setEnabled(false);
            return;
        }

        if (!pass.matches("\\d{6}")) {
            regFeedbackLabel.setForeground(Color.RED);
            regFeedbackLabel.setText("Passcode must be exactly 6 digits.");
            regButton.setEnabled(false);
            return;
        }

        if (!pass.equals(confirm)) {
            regFeedbackLabel.setForeground(Color.RED);
            regFeedbackLabel.setText("Passcodes do not match.");
            regButton.setEnabled(false);
            return;
        }

        regFeedbackLabel.setForeground(new Color(46, 204, 113));
        regFeedbackLabel.setText("Checks complete! Press Create App Profile.");
        regButton.setEnabled(true);
    }

    private void handleLogin() {
        String phone = loginPhoneField.getText().trim();
        String pass = new String(loginPasscodeField.getPassword()).trim();

        if (atmService.login(phone, pass)) {
            DashboardFrame dashboard = new DashboardFrame(atmService);
            dashboard.setVisible(true);
            this.dispose();
        } else {
            loginFeedbackLabel.setForeground(Color.RED);
            loginFeedbackLabel.setText("Invalid credentials or profile not registered.");
        }
    }

    private void handleRegister() {
        String name = regNameField.getText().trim();
        String phone = regPhoneField.getText().trim();
        String pass = new String(regPasscodeField.getPassword()).trim();

        if (atmService.register(name, phone, pass)) {
            // Auto link a default bank account to make testing immediate and pleasant
            atmService.login(phone, pass);
            // Default link SBI with ₹10,000 and UPI PIN "1234"
            atmService.linkBankAccount("State Bank of India", 10000.00, "1234");
            
            JOptionPane.showMessageDialog(this,
                    "Profile created successfully!\n\nLinked starting account:\nState Bank of India (Balance: ₹10,000)\nDefault UPI PIN: 1234",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);

            DashboardFrame dashboard = new DashboardFrame(atmService);
            dashboard.setVisible(true);
            this.dispose();
        } else {
            regFeedbackLabel.setForeground(Color.RED);
            regFeedbackLabel.setText("Registration error. Mobile might be taken.");
        }
    }
}
