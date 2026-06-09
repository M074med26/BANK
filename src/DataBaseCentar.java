import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataBaseCentar {

    private static final String URL = "jdbc:sqlite:DataBase.db";
    private static Connection connection;
    private static Statement statement;


    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
            statement = connection.createStatement();
        }
        return connection;
    }

    public static Connection connection() throws SQLException {
        return getConnection();
    }


    public static void insertCustomer(String id, String userName, String pass, String fullName,
                                      String email, String role, String address) {
        String sql = "INSERT INTO Employe (id, userName, pass, fullName, Email, Role, position, addres) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, userName);
            ps.setString(3, pass);
            ps.setString(4, fullName);
            ps.setString(5, email);
            ps.setString(6, role);
            ps.setString(7, "");       // position فاضية للـ customer
            ps.setString(8, address);
            ps.execute();
        } catch (SQLException e) {
            System.out.println("insertCustomer error: " + e.getMessage());
        }
    }

    public static void insertEmployee(String id, String userName, String pass, String fullName,
                                      String email, String role, String position, String address) {
        String sql = "INSERT INTO Employe (id, userName, pass, fullName, Email, Role, position, addres) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, userName);
            ps.setString(3, pass);
            ps.setString(4, fullName);
            ps.setString(5, email);
            ps.setString(6, role);
            ps.setString(7, position);
            ps.setString(8, address);
            ps.execute();
        } catch (SQLException e) {
            System.out.println("insertEmployee error: " + e.getMessage());
        }
    }

    public static void selectAllEmployees() {
        String sql = "SELECT * FROM Employe";
        try (ResultSet rs = statement.executeQuery(sql)) {
            System.out.println("--- Employee Data ---");
            while (rs.next()) {
                System.out.println(
                    "ID: " + rs.getString("id") +
                    " | User: " + rs.getString("userName") +
                    " | Name: " + rs.getString("fullName") +
                    " | Email: " + rs.getString("Email") +
                    " | Role: " + rs.getString("Role") +
                    " | Address: " + rs.getString("addres")
                );
            }
        } catch (SQLException e) {
            System.out.println("selectAllEmployees error: " + e.getMessage());
        }
    }

    public static Customer login(String id, String pass) {
        String sql = "SELECT * FROM Employe WHERE id = ? AND pass = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Login successful.");
                    return new Customer(
                        id,
                        rs.getString("userName"),
                        pass,
                        rs.getString("fullName"),
                        rs.getString("Email"),
                        rs.getString("Role"),
                        rs.getString("addres")
                    );
                } else {
                    System.out.println("Invalid ID or password.");
                    return null;
                }
            }
        } catch (SQLException e) {
            System.out.println("login error: " + e.getMessage());
            return null;
        }
    }

    public static Admin selectAdmin(String id, String pass) {
        String sql = "SELECT * FROM Employe WHERE id = ? AND pass = ? AND position IN('Admin','IT')";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Admin login successful.");
                    return new Admin(
                        id,
                        rs.getString("userName"),
                        pass,
                        rs.getString("fullName"),
                        rs.getString("Email"),
                        rs.getString("Role"),
                        rs.getString("addres"),
                        rs.getString("position")
                    );
                } else {
                    System.out.println("Admin not found.");
                    return null;
                }
            }
        } catch (SQLException e) {
            System.out.println("selectAdmin error: " + e.getMessage());
            return null;
        }
    }


    public static void insertAccount(String accountNumber, String id,
                                     String accountType, double balance, String status) {
        String sql = "INSERT INTO Account (accountNumber, id, accountType, balance, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, id);
            ps.setString(3, accountType);
            ps.setDouble(4, balance);
            ps.setString(5, status);
            ps.execute();
        } catch (SQLException e) {
            System.out.println("insertAccount error: " + e.getMessage());
        }
    }

    public static void insertAccount(String accountNumber, String id, String accountType,
                                     double balance, String status,
                                     double interestRate, double minBalance, int withdrawLimit) {
        String sql = "INSERT INTO Account (accountNumber, id, accountType, balance, status, " +
                     "interstRate, minBalance, withdrawalLimt) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, id);
            ps.setString(3, accountType);
            ps.setDouble(4, balance);
            ps.setString(5, status);
            ps.setDouble(6, interestRate);
            ps.setDouble(7, minBalance);
            ps.setInt(8, withdrawLimit);
            ps.execute();
        } catch (SQLException e) {
            System.out.println("insertAccount (saving) error: " + e.getMessage());
        }
    }


    public static SavingAccount selectAccountById(String accountNumber) {
        String sql = "SELECT * FROM Account WHERE accountNumber = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Account found.");
                    return new SavingAccount(
                        accountNumber,
                        rs.getString("id"),
                        rs.getString("accountType"),
                        rs.getDouble("balance"),
                        rs.getString("status"),
                        rs.getDouble("interstRate"),
                        rs.getDouble("minBalance"),
                        rs.getInt("withdrawalLimt")
                    );
                } else {
                    System.out.println("Account not found.");
                    return null;
                }
            }
        } catch (SQLException e) {
            System.out.println("selectAccountById error: " + e.getMessage());
            return null;
        }
    }

    public static List<Account> getAccountsByCustomerId(String customerId) {
        List<Account> result = new ArrayList<>();
        String sql = "SELECT * FROM Account WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString("accountType");
                    if ("Saving".equalsIgnoreCase(type)) {
                        result.add(new SavingAccount(
                            rs.getString("accountNumber"),
                            rs.getString("id"),
                            rs.getString("accountType"),
                            rs.getDouble("balance"),
                            rs.getString("status"),
                            rs.getDouble("interstRate"),
                            rs.getDouble("minBalance"),
                            rs.getInt("withdrawalLimt")
                        ));
                    } else {
                        result.add(new CheckingAccount(
                            rs.getString("accountNumber"),
                            rs.getString("id"),
                            rs.getDouble("balance")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("getAccountsByCustomerId error: " + e.getMessage());
        }
        return result;
    }

    public static void updateAccountBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE Account SET balance = ? WHERE accountNumber = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, newBalance);
            ps.setString(2, accountNumber);
            ps.execute();
        } catch (SQLException e) {
            System.out.println("updateAccountBalance error: " + e.getMessage());
        }
    }


    public static void insertTransaction(String transactionID, String sourceAccount,
                                         String destinationAccount, double amount, boolean status) {
        String sql = "INSERT INTO Transactions (transactionID, sourceAccount, destinationAccount, amount, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, transactionID);
            ps.setString(2, sourceAccount);
            ps.setString(3, destinationAccount);
            ps.setDouble(4, amount);
            ps.setBoolean(5, status);
            ps.execute();
        } catch (SQLException e) {
            System.out.println("insertTransaction error: " + e.getMessage());
        }
    }

    public static void selectTransactionsByAccount(String sourceAccount) {
        String sql = "SELECT * FROM Transactions WHERE sourceAccount = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, sourceAccount);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("--- Transactions for account: " + sourceAccount + " ---");
                while (rs.next()) {
                    System.out.println(
                        "TxID: " + rs.getString("transactionID") +
                        " | From: " + rs.getString("sourceAccount") +
                        " | To: " + rs.getString("destinationAccount") +
                        " | Amount: $" + rs.getDouble("amount") +
                        " | Status: " + rs.getBoolean("status")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("selectTransactions error: " + e.getMessage());
        }
    }


    public static void deleteAll() {
        try {
            statement.executeUpdate("DELETE FROM Transactions");
            statement.executeUpdate("DELETE FROM Account");
            statement.executeUpdate("DELETE FROM Employe");
            System.out.println("All data deleted.");
        } catch (SQLException e) {
            System.out.println("deleteAll error: " + e.getMessage());
        }
    }
}
