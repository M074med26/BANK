public class Employee extends User {

    private String position;

    public Employee(String userId, String username, String password, String name,
                    String email, String role, String address, String position) {
        super(userId, username, password, name, email, role, address);
        this.position = position;
    }

    // =========== METHODS ===========

    @Override
    public boolean login(String username, String password) {
        if (this.getuserName().equals(username) && this.getPassword().equals(password)) {
            System.out.println("Employee " + username + " (" + position + ") logged in successfully.");
            return true;
        }
        return false;
    }

    public void viewCustomerAccounts(Customer customer) {
        if (customer == null) {
            System.out.println("Invalid customer.");
            return;
        }
        System.out.println("Accounts for customer: " + customer.getName());
        customer.viewAccounts();
    }

    public void searchCustomer(String customerName) {
        System.out.println("Searching for customer: " + customerName);
    }

    public void generateReport() {
        System.out.println("Generating daily bank report by " + getName() + "...");
    }

    // =========== GETTERS AND SETTERS ===========

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
}
