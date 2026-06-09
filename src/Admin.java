public class Admin extends Employee {

    private String securityClearance;
    private String adminPrivileges;

    public Admin(String userId, String username, String password, String name, String email,
                 String role, String address, String position) {
        super(userId, username, password, name, email, role, address, position);
    }

    // =========== METHODS ===========

    public void createEmployee() {
        System.out.println("Admin " + getName() + " is creating a new employee account.");
    }

    public void modifySystemSettings() {
        System.out.println("System settings have been modified by Admin " + getName() + ".");
    }

    public void overrideTransactionLimits(Account account, double amount) {
        System.out.println("Admin override approved.");
        if (account.getBalance() >= amount) {
            account.withdraw(amount);
        } else {
            System.out.println("Insufficient balance, override denied.");
        }
        System.out.println("New balance: $" + account.getBalance());
    }

    // =========== GETTERS AND SETTERS ===========

    public String getSecurityClearance() { return securityClearance; }
    public void setSecurityClearance(String securityClearance) { this.securityClearance = securityClearance; }

    public String getAdminPrivileges() { return adminPrivileges; }
    public void setAdminPrivileges(String adminPrivileges) { this.adminPrivileges = adminPrivileges; }
}
