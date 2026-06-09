public class CheckingAccount extends Account {



    public CheckingAccount(String accountNumber, String ownerId, double initialBalance) {
        super(accountNumber, ownerId, "Checking", initialBalance, "Active");
    }

    // =========== METHODS ===========

    @Override
    public void withdraw(double amount) {
        // Checking account: مفيش حد لعدد مرات السحب، بس الرصيد لازم يكفي
        if (amount > 0 && amount <= getBalance()) {
            setBalance(getBalance() - amount);
            getTransactions().add("Withdrawn (Checking): $" + amount);
            System.out.println("Withdrawal successful! New balance: $" + getBalance());
        } else {
            System.out.println("Transaction failed: Insufficient balance or invalid amount.");
        }
    }
}
