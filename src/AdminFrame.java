import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminFrame extends JFrame {

    private final Admin admin;
    private CardLayout cardLayout;
    private JPanel     contentPanel;

    // Tables
    private DefaultTableModel employeeModel;
    private DefaultTableModel accountModel;
    private DefaultTableModel txModel;

    public AdminFrame(Admin admin) {
        super("Bank System — Admin: " + admin.getName());
        this.admin = admin;
        UITheme.setGlobalTheme();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(960, 600));
        buildUI();
        setVisible(true);
    }

    // Layout
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.BG_DARK);

        contentPanel.add(buildDashboard(),         "dashboard");
        contentPanel.add(buildEmployeePanel(),     "employees");
        contentPanel.add(buildAccountsPanel(),     "accounts");
        contentPanel.add(buildTransactionsPanel(), "transactions");

        root.add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "dashboard");
    }

    // Sidebar
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(UITheme.BG_CARD);
        side.setPreferredSize(new Dimension(220, 0));
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER));

        side.add(Box.createVerticalStrut(24));
        JLabel logo = UITheme.label("Bank Admin", UITheme.FONT_H2, UITheme.TEXT_PRIMARY);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        side.add(logo);
        side.add(Box.createVerticalStrut(4));

        JLabel role = UITheme.label("Admin • " + admin.getPosition(), UITheme.FONT_SMALL, UITheme.WARNING);
        role.setAlignmentX(Component.LEFT_ALIGNMENT);
        role.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        side.add(role);
        side.add(Box.createVerticalStrut(28));

        addSideBtn(side, "Dashboard",    () -> { refreshDashStats(); cardLayout.show(contentPanel, "dashboard"); });
        addSideBtn(side, "Employees",    () -> { loadEmployees(); cardLayout.show(contentPanel, "employees"); });
        addSideBtn(side, "Accounts",     () -> { loadAccounts(); cardLayout.show(contentPanel, "accounts"); });
        addSideBtn(side, "Transactions", () -> { loadTransactions(); cardLayout.show(contentPanel, "transactions"); });

        side.add(Box.createVerticalGlue());

        JButton logout = UITheme.dangerButton("Logout");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logout.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        logout.addActionListener(e -> { dispose(); new LoginFrame(); });
        side.add(logout);
        side.add(Box.createVerticalStrut(20));
        return side;
    }

    private void addSideBtn(JPanel side, String label, Runnable action) {
        JButton btn = new JButton(label);
        btn.setBackground(UITheme.BG_CARD);
        btn.setForeground(UITheme.TEXT_PRIMARY);
        btn.setFont(UITheme.FONT_BODY);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(UITheme.BG_INPUT); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(UITheme.BG_CARD); }
        });
        btn.addActionListener(e -> action.run());
        side.add(btn);
    }

    // Dashboard
    private JLabel statEmpLbl, statAccLbl, statTxLbl;

    private JPanel buildDashboard() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = UITheme.label("Admin Dashboard", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        p.add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UITheme.BG_DARK);
        body.add(Box.createVerticalStrut(28));

        // Stat cards
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setBackground(UITheme.BG_DARK);
        statEmpLbl = new JLabel("...");
        statAccLbl = new JLabel("...");
        statTxLbl  = new JLabel("...");
        stats.add(buildStatCard("Total Employees", statEmpLbl, UITheme.ACCENT));
        stats.add(buildStatCard("Total Accounts",  statAccLbl, UITheme.SUCCESS));
        stats.add(buildStatCard("Transactions",    statTxLbl,  UITheme.WARNING));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        body.add(stats);
        body.add(Box.createVerticalStrut(28));
        refreshDashStats();

        // Quick actions
        JLabel actTitle = UITheme.label("Admin Actions", UITheme.FONT_H2, UITheme.TEXT_PRIMARY);
        body.add(actTitle);
        body.add(Box.createVerticalStrut(14));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setBackground(UITheme.BG_DARK);

        JButton addEmp    = UITheme.primaryButton(" Add Employee");
        JButton addCust   = UITheme.successButton(" Add Customer");
        JButton deleteAll = UITheme.dangerButton("  Clear All Data");

        addEmp.addActionListener(e    -> showAddEmployeeDialog());
        addCust.addActionListener(e   -> showAddCustomerDialog());
        deleteAll.addActionListener(e -> confirmDeleteAll());

        actions.add(addEmp);
        actions.add(addCust);
        actions.add(deleteAll);
        body.add(actions);

        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildStatCard(String title, JLabel valueLbl, Color color) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(UITheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        JLabel t = UITheme.label(title, UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLbl.setForeground(color);
        p.add(t, BorderLayout.NORTH);
        p.add(valueLbl, BorderLayout.CENTER);
        return p;
    }

    private void refreshDashStats() {
        SwingWorker<int[], Void> w = new SwingWorker<>() {
            protected int[] doInBackground() throws Exception {
                Connection c = DataBaseCentar.getConnection();
                int emp = 0, acc = 0, tx = 0;
                try (ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM Employe")) {
                    if (rs.next()) emp = rs.getInt(1);
                }
                try (ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM Account")) {
                    if (rs.next()) acc = rs.getInt(1);
                }
                try (ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM Transactions")) {
                    if (rs.next()) tx = rs.getInt(1);
                }
                return new int[]{emp, acc, tx};
            }
            protected void done() {
                try {
                    int[] v = get();
                    if (statEmpLbl != null) { statEmpLbl.setText(String.valueOf(v[0])); statAccLbl.setText(String.valueOf(v[1])); statTxLbl.setText(String.valueOf(v[2])); }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    // Employees Panel
    private JPanel buildEmployeePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = UITheme.label("Employees & Customers", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        p.add(heading, BorderLayout.NORTH);

        String[] cols = {"ID", "Username", "Full Name", "Email", "Role", "Position", "Address"};
        employeeModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = UITheme.styledTable(new Object[0][0], cols);
        table.setModel(employeeModel);
        loadEmployees();

        p.add(UITheme.scrollPane(table), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        btnRow.setBackground(UITheme.BG_DARK);
        JButton addEmp  = UITheme.primaryButton(" Add Employee");
        JButton addCust = UITheme.successButton(" Add Customer");
        JButton refresh = UITheme.ghostButton(" Refresh");
        addEmp.addActionListener(e  -> showAddEmployeeDialog());
        addCust.addActionListener(e -> showAddCustomerDialog());
        refresh.addActionListener(e -> loadEmployees());
        btnRow.add(addEmp); btnRow.add(addCust); btnRow.add(refresh);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private void loadEmployees() {
        if (employeeModel == null) return;
        employeeModel.setRowCount(0);
        SwingWorker<Void, Object[]> w = new SwingWorker<>() {
            protected Void doInBackground() throws Exception {
                Connection c = DataBaseCentar.getConnection();
                try (ResultSet rs = c.createStatement().executeQuery("SELECT * FROM Employe")) {
                    while (rs.next()) {
                        publish(new Object[]{
                            rs.getString("id"), rs.getString("userName"),
                            rs.getString("fullName"), rs.getString("Email"),
                            rs.getString("Role"), rs.getString("position"),
                            rs.getString("addres")
                        });
                    }
                }
                return null;
            }
            protected void process(java.util.List<Object[]> rows) {
                rows.forEach(employeeModel::addRow);
            }
        };
        w.execute();
    }

    // Accounts Panel
    private JPanel buildAccountsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = UITheme.label("All Accounts", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        p.add(heading, BorderLayout.NORTH);

        String[] cols = {"Account #", "Owner ID", "Type", "Balance", "Status", "Interest Rate", "Min Balance"};
        accountModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = UITheme.styledTable(new Object[0][0], cols);
        table.setModel(accountModel);
        loadAccounts();

        p.add(UITheme.scrollPane(table), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        btnRow.setBackground(UITheme.BG_DARK);
        JButton refresh = UITheme.ghostButton(" Refresh");
        refresh.addActionListener(e -> loadAccounts());
        btnRow.add(refresh);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private void loadAccounts() {
        if (accountModel == null) return;
        accountModel.setRowCount(0);
        SwingWorker<Void, Object[]> w = new SwingWorker<>() {
            protected Void doInBackground() throws Exception {
                Connection c = DataBaseCentar.getConnection();
                try (ResultSet rs = c.createStatement().executeQuery("SELECT * FROM Account")) {
                    while (rs.next()) {
                        publish(new Object[]{
                            rs.getString("accountNumber"), rs.getString("id"),
                            rs.getString("accountType"),
                            String.format("$%.2f", rs.getDouble("balance")),
                            rs.getString("status"),
                            rs.getDouble("interstRate") > 0 ? (rs.getDouble("interstRate")*100)+"%" : "—",
                            rs.getDouble("minBalance")  > 0 ? "$"+rs.getDouble("minBalance") : "—"
                        });
                    }
                }
                return null;
            }
            protected void process(java.util.List<Object[]> rows) { rows.forEach(accountModel::addRow); }
        };
        w.execute();
    }

    //  Transactions Panel
    private JPanel buildTransactionsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = UITheme.label("All Transactions", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        p.add(heading, BorderLayout.NORTH);

        String[] cols = {"Tx ID", "From Account", "To Account", "Amount", "Status"};
        txModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = UITheme.styledTable(new Object[0][0], cols);
        table.setModel(txModel);
        loadTransactions();

        p.add(UITheme.scrollPane(table), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        btnRow.setBackground(UITheme.BG_DARK);
        JButton refresh = UITheme.ghostButton(" Refresh");
        refresh.addActionListener(e -> loadTransactions());
        btnRow.add(refresh);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private void loadTransactions() {
        if (txModel == null) return;
        txModel.setRowCount(0);
        SwingWorker<Void, Object[]> w = new SwingWorker<>() {
            protected Void doInBackground() throws Exception {
                Connection c = DataBaseCentar.getConnection();
                try (ResultSet rs = c.createStatement().executeQuery("SELECT * FROM Transactions")) {
                    while (rs.next()) {
                        publish(new Object[]{
                            rs.getString("transactionID"),
                            rs.getString("sourceAccount"),
                            rs.getString("destinationAccount"),
                            String.format("$%.2f", rs.getDouble("amount")),
                            rs.getBoolean("status") ? " Success" : " Failed"
                        });
                    }
                }
                return null;
            }
            protected void process(java.util.List<Object[]> rows) { rows.forEach(txModel::addRow); }
        };
        w.execute();
    }

    // Dialogs
    private void showAddEmployeeDialog() {
        JPanel form = buildPersonForm(true);
        JTextField[]  fields = (JTextField[]) form.getClientProperty("fields");
        int result = JOptionPane.showConfirmDialog(this, form,
                "Add New Employee", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            DataBaseCentar.insertEmployee(
                fields[0].getText(), fields[1].getText(), fields[2].getText(),
                fields[3].getText(), fields[4].getText(), "employee",
                fields[5].getText(), fields[6].getText()
            );
            loadEmployees(); refreshDashStats();
            UITheme.showSuccess(this, "Employee added successfully!");
        } catch (Exception ex) { UITheme.showError(this, ex.getMessage()); }
    }

    private void showAddCustomerDialog() {
        JPanel form = buildPersonForm(false);
        JTextField[] fields = (JTextField[]) form.getClientProperty("fields");
        int result = JOptionPane.showConfirmDialog(this, form,
                "Add New Customer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            DataBaseCentar.insertCustomer(
                fields[0].getText(), fields[1].getText(), fields[2].getText(),
                fields[3].getText(), fields[4].getText(), "customer", fields[6].getText()
            );
            loadEmployees(); refreshDashStats();
            UITheme.showSuccess(this, "Customer added successfully!");
        } catch (Exception ex) { UITheme.showError(this, ex.getMessage()); }
    }

    private JPanel buildPersonForm(boolean withPosition) {
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        String[] labels = {"ID*", "Username*", "Password*", "Full Name*", "Email*",
                           "Position", "Address"};
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            if (!withPosition && i == 5) { form.add(new JLabel()); form.add(new JLabel()); continue; }
            JLabel lbl = UITheme.label(labels[i], UITheme.FONT_BODY, UITheme.TEXT_MUTED);
            fields[i] = UITheme.styledField("");
            form.add(lbl);
            form.add(fields[i]);
        }
        form.putClientProperty("fields", fields);
        return form;
    }

    private void confirmDeleteAll() {
        int r = JOptionPane.showConfirmDialog(this,
            "This will delete ALL employees, accounts and transactions.\nAre you sure?",
            "Confirm Delete All", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            DataBaseCentar.deleteAll();
            loadEmployees(); loadAccounts(); loadTransactions(); refreshDashStats();
            UITheme.showSuccess(this, "All data deleted.");
        }
    }
}
