import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private JTextField     idField;
    private JPasswordField passField;
    private JComboBox<String> roleBox;
    private JButton        loginBtn;
    private JLabel         statusLabel;

    public LoginFrame() {
        super("Bank System — Login");
        UITheme.setGlobalTheme();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        connectDB();
    }

    private void connectDB() {
        try {
            DataBaseCentar.connection();
        } catch (SQLException e) {
            statusLabel.setText("DB Error: " + e.getMessage());
            statusLabel.setForeground(UITheme.DANGER);
        }
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(40, 44, 40, 44)
        ));
        card.setMaximumSize(new Dimension(380, 560));

        // Logo / Title
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setBackground(UITheme.BG_CARD);
        JLabel logo = new JLabel("Hello");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        logoPanel.add(logo);
        card.add(logoPanel);
        card.add(Box.createVerticalStrut(8));

        JLabel title = UITheme.label("Bank System", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title);

        JLabel subtitle = UITheme.label("Sign in to your account", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));

        // Role selector
        card.add(fieldLabel("Login as"));
        card.add(Box.createVerticalStrut(6));
        String[] roles = {"Customer", "Admin / Employee"};
        roleBox = new JComboBox<>(roles);
        roleBox.setBackground(UITheme.BG_INPUT);
        roleBox.setForeground(UITheme.TEXT_PRIMARY);
        roleBox.setFont(UITheme.FONT_BODY);
        roleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        roleBox.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        card.add(roleBox);
        card.add(Box.createVerticalStrut(16));

        // ID field
        card.add(fieldLabel("User ID"));
        card.add(Box.createVerticalStrut(6));
        idField = UITheme.styledField("");
        idField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        card.add(idField);
        card.add(Box.createVerticalStrut(16));

        // Password field
        card.add(fieldLabel("Password"));
        card.add(Box.createVerticalStrut(6));
        passField = UITheme.styledPassword();
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        card.add(passField);
        card.add(Box.createVerticalStrut(28));

        //Sign In button
        loginBtn = UITheme.primaryButton("Sign In");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(12));

        // Divider
        JPanel divider = new JPanel(new GridBagLayout());
        divider.setBackground(UITheme.BG_CARD);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JSeparator sep1 = new JSeparator();
        sep1.setForeground(UITheme.BORDER);
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(UITheme.BORDER);
        JLabel orLbl = UITheme.label("  or  ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        divider.add(sep1, gbc);
        gbc.weightx = 0;
        divider.add(orLbl, gbc);
        gbc.weightx = 1.0;
        divider.add(sep2, gbc);
        card.add(divider);
        card.add(Box.createVerticalStrut(12));

        //Create Account button
        JButton registerBtn = UITheme.ghostButton("Create New Account");
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> showRegisterDialog());
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(16));

        // Status label
        statusLabel = UITheme.label("", UITheme.FONT_SMALL, UITheme.DANGER);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(statusLabel);

        // Enter key shortcuts
        passField.addActionListener(e -> doLogin());
        idField.addActionListener(e -> passField.requestFocus());

        root.add(card);
        setVisible(true);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = UITheme.label(text, UITheme.FONT_H3, UITheme.TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // Login logic
    private void doLogin() {
        String id   = idField.getText().trim();
        String pass = new String(passField.getPassword());

        if (id.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Please enter ID and password.");
            return;
        }

        loginBtn.setEnabled(false);
        loginBtn.setText("Signing in...");

        SwingWorker<Object, Void> worker = new SwingWorker<>() {
            protected Object doInBackground() {
                if (roleBox.getSelectedIndex() == 0) {
                    return DataBaseCentar.login(id, pass);
                } else {
                    return DataBaseCentar.selectAdmin(id, pass);
                }
            }
            protected void done() {
                loginBtn.setEnabled(true);
                loginBtn.setText("Sign In");
                try {
                    Object result = get();
                    if (result instanceof Admin admin) {
                        dispose();
                        new AdminFrame(admin);
                    } else if (result instanceof Customer customer) {
                        dispose();
                        new CustomerFrame(customer);
                    } else {
                        statusLabel.setForeground(UITheme.DANGER);
                        statusLabel.setText("Invalid credentials. Please try again.");
                        passField.setText("");
                    }
                } catch (Exception ex) {
                    statusLabel.setText("Error: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    //Register Dialog
    private void showRegisterDialog() {

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // الحقول بالترتيب: label ← field
        String[] labels = {"User ID *", "Username *", "Password *", "Confirm Password *",
                           "Full Name *", "Email *", "Address"};
        JTextField[]    textFields = new JTextField[labels.length];
        JPasswordField  passF      = null;
        JPasswordField  confirmF   = null;

        for (int i = 0; i < labels.length; i++) {
            form.add(UITheme.label(labels[i], UITheme.FONT_BODY, UITheme.TEXT_MUTED));
            if (i == 2) {
                passF = UITheme.styledPassword();
                textFields[i] = passF;
                form.add(passF);
            } else if (i == 3) {
                confirmF = UITheme.styledPassword();
                textFields[i] = confirmF;
                form.add(confirmF);
            } else {
                textFields[i] = UITheme.styledField("");
                form.add(textFields[i]);
            }
        }

        // نسخ final عشان نستخدمهم جوا الـ lambda
        final JPasswordField finalPassF    = passF;
        final JPasswordField finalConfirmF = confirmF;

        JScrollPane scroll = new JScrollPane(form);
        scroll.setPreferredSize(new Dimension(420, 320));
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        scroll.getViewport().setBackground(UITheme.BG_CARD);

        int result = JOptionPane.showConfirmDialog(
            this, scroll,
            "Create New Customer Account",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        //Validation
        String newId       = textFields[0].getText().trim();
        String username    = textFields[1].getText().trim();
        String password    = new String(finalPassF.getPassword());
        String confirm     = new String(finalConfirmF.getPassword());
        String fullName    = textFields[4].getText().trim();
        String email       = textFields[5].getText().trim();
        String address     = textFields[6].getText().trim();

        if (newId.isEmpty() || username.isEmpty() || password.isEmpty()
                || fullName.isEmpty() || email.isEmpty()) {
            showStatus("All required fields (*) must be filled.", UITheme.DANGER);
            return;
        }
        if (password.length() < 6) {
            showStatus("Password must be at least 6 characters.", UITheme.DANGER);
            return;
        }
        if (!password.equals(confirm)) {
            showStatus("Passwords do not match.", UITheme.DANGER);
            return;
        }

        // ---- حفظ في الـ DB ثم تسجيل دخول أوتوماتيك ----
        try {
            DataBaseCentar.insertCustomer(newId, username, password, fullName, email, "customer", address);
            Customer newCustomer = DataBaseCentar.login(newId, password);
            if (newCustomer != null) {
                showStatus("Account created! Welcome, " + fullName , UITheme.SUCCESS);
                // تأخير بسيط عشان يشوف الرسالة
                Timer timer = new Timer(1200, e -> {
                    dispose();
                    new CustomerFrame(newCustomer);
                });
                timer.setRepeats(false);
                timer.start();
            } else {
                showStatus("Account created. Please sign in.", UITheme.SUCCESS);
            }
        } catch (Exception ex) {
            showStatus("Registration failed: " + ex.getMessage(), UITheme.DANGER);
        }
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
