import java.util.ArrayList;
import java.util.List;

public abstract class Account {

    private String accountNumber;
    private String iD;
    private String accountType;
    private double balance;
    private String status;

    private List<String> transactions = new ArrayList<>();

    Account(String accountNumber, String iD, String accountType, double balance, String status) {
        this.accountNumber = accountNumber;
        this.iD = iD;
        this.accountType = accountType;
        this.status = status;
        this.balance = balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            transactions.add("Deposited: $" + amount);
            System.out.println("Deposit successful. New balance: $" + balance);
        } else {
            System.out.println("Invalid deposit amount.");
        }
    }

    public abstract void withdraw(double amount);

    public double getBalance() {
        return balance;
    }

    public void getTransactionHistory() {
        System.out.println("Transaction History for Account: " + accountNumber);
        for (String t : transactions) {
            System.out.println("- " + t);
        }
    }

    // =========== GETTERS AND SETTERS ===========

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getID() {
        return iD;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<String> transactions) {
        this.transactions = transactions;
    }
}
