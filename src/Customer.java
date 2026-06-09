import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Customer extends User {
    private List<Account> accounts;

    public Customer(String userId, String username, String password, String name,
                    String email, String role, String address) {
        super(userId, username, password, name, email, role, address);
        this.accounts = new ArrayList<>();
    }

    // =========== METHODS ===========

    @Override
    public boolean login(String username, String password) {
        if (this.getuserName().equals(username) && this.getPassword().equals(password)) {
            System.out.println("Customer " + username + " logged in successfully.");
            return true;
        }
        return false;
    }

    public void openAccount(Account account) {
        if (account != null) {
            this.accounts.add(account);
            System.out.println("Account " + account.getAccountNumber() + " created successfully.");
        } else {
            System.out.println("Invalid account.");
        }
    }

    public void viewAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found for " + getName());
            return;
        }
        System.out.println("Accounts for " + getName() + ":");
        for (Account acc : accounts) {
            System.out.println("  - " + acc.getAccountNumber() +
                               " | Balance: $" + acc.getBalance() +
                               " | Status: " + acc.getStatus());
        }
    }

    public void makeTransaction() {
        Scanner input = new Scanner(System.in);
        System.out.println("--- Make Transaction ---");
        System.out.print("Enter Account Number: ");
        String accNum = input.next();

        Account selectedAcc = null;
        for (Account acc : accounts) {
            if (acc.getAccountNumber().equals(accNum)) {
                selectedAcc = acc;
                break;
            }
        }

        if (selectedAcc == null) {
            System.out.println("Account not found.");
            return;
        }

        System.out.println("1. Deposit");
        System.out.println("2. Withdraw");
        System.out.print("Choose: ");
        int choice = input.nextInt();
        System.out.print("Enter amount: ");
        double amount = input.nextDouble();

        if (choice == 1) {
            selectedAcc.deposit(amount);
        } else if (choice == 2) {
            selectedAcc.withdraw(amount);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    // =========== GETTERS AND SETTERS ===========

    public List<Account> getAccounts() { return accounts; }
}
