import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.UUID;

public class CustomerFrame extends JFrame {

    private final Customer customer;
    private JPanel  contentPanel;
    private CardLayout cardLayout;

    // Panels
    private JPanel dashPanel;
    private JPanel accountsPanel;
    private JPanel transactPanel;

    // Stat labels (updated live)
    private JLabel totalBalanceLbl;
    private JLabel numAccountsLbl;

    public CustomerFrame(Customer customer) {
        super("Bank System — Customer: " + customer.getName());
        this.customer = customer;
        UITheme.setGlobalTheme();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 580));
        buildUI();
        loadAccountsFromDB();
        setVisible(true);
    }

    // بتجيب الأكاونتس من الـ DB وتحطها في الـ customer object
    private void loadAccountsFromDB() {
        SwingWorker<java.util.List<Account>, Void> w = new SwingWorker<>() {
            protected java.util.List<Account> doInBackground() {
                return DataBaseCentar.getAccountsByCustomerId(customer.getUserID());
            }
            protected void done() {
                try {
                    java.util.List<Account> dbAccounts = get();
                    for (Account acc : dbAccounts) {
                        boolean exists = customer.getAccounts().stream()
                            .anyMatch(a -> a.getAccountNumber().equals(acc.getAccountNumber()));
                        if (!exists) customer.openAccount(acc);
                    }
                    refreshAccounts();
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    // Layout
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);

        cardLayout  = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.BG_DARK);

        dashPanel    = buildDashboard();
        accountsPanel = buildAccountsPanel();
        transactPanel = buildTransactionsPanel();

        contentPanel.add(dashPanel,    "dashboard");
        contentPanel.add(accountsPanel,"accounts");
        contentPanel.add(transactPanel,"transactions");

        root.add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "dashboard");
    }

    // Sidebar
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(UITheme.BG_CARD);
        side.setPreferredSize(new Dimension(210, 0));
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER));

        side.add(Box.createVerticalStrut(24));
        JLabel logo = UITheme.label("Bank", UITheme.FONT_H2, UITheme.TEXT_PRIMARY);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        side.add(logo);
        side.add(Box.createVerticalStrut(6));

        JLabel userInfo = UITheme.label(customer.getName(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        userInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        userInfo.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        side.add(userInfo);
        side.add(Box.createVerticalStrut(28));

        addSidebarBtn(side, "  Dashboard",    () -> cardLayout.show(contentPanel, "dashboard"));
        addSidebarBtn(side, "  My Accounts",  () -> { refreshAccounts(); cardLayout.show(contentPanel, "accounts"); });
        addSidebarBtn(side, "  Transactions", () -> { refreshTransactions(); cardLayout.show(contentPanel, "transactions"); });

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

    private void addSidebarBtn(JPanel side, String label, Runnable action) {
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
    private JPanel buildDashboard() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Header
        JLabel heading = UITheme.label("Welcome back, " + customer.getName() ,
                UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        p.add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UITheme.BG_DARK);
        body.add(Box.createVerticalStrut(28));

        // Stat cards row
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setBackground(UITheme.BG_DARK);
        totalBalanceLbl = new JLabel("$0.00");
        numAccountsLbl  = new JLabel("0");
        refreshStatLabels(totalBalanceLbl, numAccountsLbl);
        stats.add(buildStatCard("Total Balance",  totalBalanceLbl, UITheme.SUCCESS));
        stats.add(buildStatCard("Accounts",       numAccountsLbl,  UITheme.ACCENT));
        stats.add(buildStatCard("Customer ID",
                               new JLabel(customer.getUserID()), UITheme.WARNING));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        body.add(stats);
        body.add(Box.createVerticalStrut(28));

        // Quick actions
        JLabel actTitle = UITheme.label("Quick Actions", UITheme.FONT_H2, UITheme.TEXT_PRIMARY);
        body.add(actTitle);
        body.add(Box.createVerticalStrut(14));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setBackground(UITheme.BG_DARK);

        JButton btnDeposit    = UITheme.successButton(" Deposit");
        JButton btnWithdraw   = UITheme.dangerButton(" Withdraw");
        JButton btnTransfer   = UITheme.primaryButton(" Transfer");
        JButton btnNewAccount = UITheme.ghostButton(" New Account");

        btnDeposit.addActionListener(e  -> showDepositDialog());
        btnWithdraw.addActionListener(e -> showWithdrawDialog());
        btnTransfer.addActionListener(e -> showTransferDialog());
        btnNewAccount.addActionListener(e -> showNewAccountDialog());

        actions.add(btnDeposit);
        actions.add(btnWithdraw);
        actions.add(btnTransfer);
        actions.add(btnNewAccount);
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

    private void refreshStatLabels(JLabel balLbl, JLabel numLbl) {
        List<Account> accs = customer.getAccounts();
        double total = accs.stream().mapToDouble(Account::getBalance).sum();
        balLbl.setText(String.format("$%.2f", total));
        numLbl.setText(String.valueOf(accs.size()));
    }

    // Accounts Panel
    private DefaultTableModel accountsModel;

    private JPanel buildAccountsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = UITheme.label("My Accounts", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        p.add(heading, BorderLayout.NORTH);

        String[] cols = {"Account #", "Type", "Balance", "Status"};
        accountsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = UITheme.styledTable(new Object[0][0], cols);
        table.setModel(accountsModel);
        refreshAccounts();

        p.add(UITheme.scrollPane(table), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        btnRow.setBackground(UITheme.BG_DARK);
        JButton add = UITheme.primaryButton(" New Account");
        add.addActionListener(e -> showNewAccountDialog());
        btnRow.add(add);
        p.add(btnRow, BorderLayout.SOUTH);

        return p;
    }

    private void refreshAccounts() {
        if (accountsModel == null) return;
        accountsModel.setRowCount(0);
        for (Account a : customer.getAccounts()) {
            accountsModel.addRow(new Object[]{
                a.getAccountNumber(),
                a instanceof SavingAccount ? "Saving" : "Checking",
                String.format("$%.2f", a.getBalance()),
                a.getStatus()
            });
        }
        if (totalBalanceLbl != null)
            refreshStatLabels(totalBalanceLbl, numAccountsLbl);
    }

    // Transactions Panel
    private DefaultTableModel txModel;

    private JPanel buildTransactionsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = UITheme.label("Transaction History", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        p.add(heading, BorderLayout.NORTH);

        String[] cols = {"Tx ID", "From", "To", "Amount", "Status"};
        txModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = UITheme.styledTable(new Object[0][0], cols);
        table.setModel(txModel);
        refreshTransactions();

        p.add(UITheme.scrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private void refreshTransactions() {
        if (txModel == null) return;
        txModel.setRowCount(0);
        for (Account a : customer.getAccounts()) {
            for (String t : a.getTransactions()) {
                txModel.addRow(new Object[]{
                    "no", a.getAccountNumber(), "no", t, "yes"
                });
            }
        }
    }

    // Dialogs
    private void showDepositDialog() {
        Account acc = pickAccount("Select account to deposit into:");
        if (acc == null) return;
        String val = UITheme.showInput(this, "Enter deposit amount ($):");
        if (val == null || val.isBlank()) return;
        try {
            double amount = Double.parseDouble(val);
            acc.deposit(amount);
            DataBaseCentar.updateAccountBalance(acc.getAccountNumber(), acc.getBalance());
            DataBaseCentar.insertTransaction(
                    uid(), acc.getAccountNumber(), acc.getAccountNumber(), amount, true);
            refreshAccounts();
            UITheme.showSuccess(this, String.format("Deposited $%.2f successfully!", amount));
        } catch (NumberFormatException ex) {
            UITheme.showError(this, "Invalid amount.");
        }
    }

    private void showWithdrawDialog() {
        Account acc = pickAccount("Select account to withdraw from:");
        if (acc == null) return;
        String val = UITheme.showInput(this, "Enter withdrawal amount ($):");
        if (val == null || val.isBlank()) return;
        try {
            double amount = Double.parseDouble(val);
            double before = acc.getBalance();
            acc.withdraw(amount);
            if (acc.getBalance() < before) {
                DataBaseCentar.updateAccountBalance(acc.getAccountNumber(), acc.getBalance());
                DataBaseCentar.insertTransaction(
                        uid(), acc.getAccountNumber(), acc.getAccountNumber(), amount, true);
                refreshAccounts();
                UITheme.showSuccess(this, String.format("Withdrew $%.2f successfully!", amount));
            } else {
                UITheme.showError(this, "Withdrawal failed. Check balance or limits.");
            }
        } catch (NumberFormatException ex) {
            UITheme.showError(this, "Invalid amount.");
        }
    }

    private void showTransferDialog() {
        List<Account> accs = customer.getAccounts();
        if (accs.size() < 2) { UITheme.showError(this, "You need at least 2 accounts to transfer."); return; }
        Account from = pickAccount("Select source account:");
        if (from == null) return;
        Account to   = pickAccount("Select destination account:");
        if (to == null || to == from) { UITheme.showError(this, "Select a different destination."); return; }
        String val = UITheme.showInput(this, "Enter transfer amount ($):");
        if (val == null || val.isBlank()) return;
        try {
            double amount = Double.parseDouble(val);
            double before = from.getBalance();
            from.withdraw(amount);
            if (from.getBalance() < before) {
                to.deposit(amount);
                DataBaseCentar.updateAccountBalance(from.getAccountNumber(), from.getBalance());
                DataBaseCentar.updateAccountBalance(to.getAccountNumber(), to.getBalance());
                DataBaseCentar.insertTransaction(
                        uid(), from.getAccountNumber(), to.getAccountNumber(), amount, true);
                refreshAccounts();
                UITheme.showSuccess(this, String.format("Transferred $%.2f successfully!", amount));
            } else {
                UITheme.showError(this, "Transfer failed. Insufficient funds.");
            }
        } catch (NumberFormatException ex) {
            UITheme.showError(this, "Invalid amount.");
        }
    }

    private void showNewAccountDialog() {
        String[] types = {"Checking Account", "Saving Account"};
        int choice = JOptionPane.showOptionDialog(this, "Choose account type:", "New Account",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
        if (choice < 0) return;
        String initStr = UITheme.showInput(this, "Initial deposit ($):");
        if (initStr == null || initStr.isBlank()) return;
        try {
            double init  = Double.parseDouble(initStr);
            String accNum = "ACC-" + System.currentTimeMillis() % 100000;
            Account acc;
            if (choice == 0) {
                acc = new CheckingAccount(accNum, customer.getUserID(), init);
                DataBaseCentar.insertAccount(accNum, customer.getUserID(), "Checking", init, "Active");
            } else {
                acc = new SavingAccount(accNum, customer.getUserID(), "Saving", init, "Active", 0.05, 200.0, 5);
                DataBaseCentar.insertAccount(accNum, customer.getUserID(), "Saving", init, "Active", 0.05, 200.0, 5);
            }
            customer.openAccount(acc);
            refreshAccounts();
            UITheme.showSuccess(this, "Account " + accNum + " created!");
        } catch (NumberFormatException ex) {
            UITheme.showError(this, "Invalid amount.");
        }
    }

    private Account pickAccount(String msg) {
        List<Account> accs = customer.getAccounts();
        if (accs.isEmpty()) { UITheme.showError(this, "No accounts found. Please create one first."); return null; }
        String[] options = accs.stream()
            .map(a -> a.getAccountNumber() + " — $" + String.format("%.2f", a.getBalance()))
            .toArray(String[]::new);
        String chosen = (String) JOptionPane.showInputDialog(
                this, msg, "Select Account",
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (chosen == null) return null;
        String num = chosen.split(" —")[0];
        return accs.stream().filter(a -> a.getAccountNumber().equals(num)).findFirst().orElse(null);
    }

    private String uid() {
        return "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
