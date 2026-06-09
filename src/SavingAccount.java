public class SavingAccount extends Account {

    private double interestRate;
    private double minimumBalance;
    private int withdrawLimit;
    private int withdrawsThisMonth;


    SavingAccount(String accountNumber, String id, String accountType, double balance,
                  String status, double interestRate, double minimumBalance, int withdrawLimit) {
        super(accountNumber, id, accountType, balance, status);
        this.interestRate = interestRate;
        this.minimumBalance = minimumBalance;
        this.withdrawLimit = withdrawLimit;
        this.withdrawsThisMonth = 0;
    }

    // =========== METHODS ===========

    @Override
    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid amount.");
        } else if (withdrawsThisMonth >= withdrawLimit) {
            System.out.println("Monthly withdrawal limit reached! (" + withdrawLimit + " withdrawals max)");
        } else if ((getBalance() - amount) < minimumBalance) {
            System.out.println("Cannot withdraw: minimum balance of $" + minimumBalance + " must be maintained.");
        } else {
            setBalance(getBalance() - amount);
            withdrawsThisMonth++;
            getTransactions().add("Savings Withdrawal: $" + amount);
            System.out.println("Withdrawal successful! Balance: $" + getBalance()
                    + " | Withdrawals this month: " + withdrawsThisMonth + "/" + withdrawLimit);
        }
    }

    public void calculateInterest() {
        double interest = getBalance() * interestRate;
        System.out.println("Expected annual interest: $" + interest);
    }

    public void applyMonthlyInterest() {
        double monthlyInterest = getBalance() * (interestRate / 12);
        setBalance(getBalance() + monthlyInterest);
        getTransactions().add("Monthly Interest: $" + monthlyInterest);
        System.out.println("Monthly interest added: $" + monthlyInterest);
    }

    // بتعمل reset للعداد في أول كل شهر
    public void resetMonthlyWithdrawals() {
        withdrawsThisMonth = 0;
        System.out.println("Monthly withdrawal counter reset.");
    }

    // =========== GETTERS AND SETTERS ===========

    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double interestRate) { this.interestRate = interestRate; }

    public double getMinimumBalance() { return minimumBalance; }
    public void setMinimumBalance(double minimumBalance) { this.minimumBalance = minimumBalance; }

    public int getWithdrawLimit() { return withdrawLimit; }
    public void setWithdrawLimit(int withdrawLimit) { this.withdrawLimit = withdrawLimit; }

    public int getWithdrawsThisMonth() { return withdrawsThisMonth; }
    public void setWithdrawsThisMonth(int withdrawsThisMonth) { this.withdrawsThisMonth = withdrawsThisMonth; }
}
