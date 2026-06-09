import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;



public class BankFile {
    File userFile = new File("userFile.txt");
    File checkingAccountFile = new File("checkingAccountFile.txt");
    File savingAccountFile = new File("savingAccountFile.txt");
    File transFile = new File("transFile.txt");
    File adminFile = new File("adminFile.txt" );



    BankFile() {
        try {
            userFile.createNewFile();
            checkingAccountFile.createNewFile();
            savingAccountFile.createNewFile();
            transFile.createNewFile();
            adminFile.createNewFile();
            System.out.println("connect is success");
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }



    private List<Customer> customers = new ArrayList<>();
    private List<Admin> admins =new ArrayList<>();
    private List<CheckingAccount> checkingAccount = new ArrayList<>();
    private List<SavingAccount> savingAccounts = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();
    private List<Employee>employees = new ArrayList<>();



    public List<CheckingAccount> getCheckingAccount() {
        return checkingAccount;
    }



    public void setCheckingAccount(List<CheckingAccount> checkingAccount) {
        this.checkingAccount = checkingAccount;
    }



    public List<Transaction> getTransactions() {
        return transactions;
    }



    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }



    public List<Customer> getCustomers() {
        return customers;
    }



    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
    }



    public List<Admin> getAdmins() {
        return admins;
    }



    public void setAdmins(List<Admin> admins) {
        this.admins = admins;
    }



    public List<Employee> getEmployees() {
        return employees;
    }



    public void setEmployees(List<Employee> employees) {
        this.employees = employees;
    }



    public void createUser(Customer customer) {
        customers.add(customer);
        try (PrintWriter PR = new PrintWriter(new FileWriter(userFile));){
            PR.println(customer.getUserID());
            PR.println(customer.getuserName());
            PR.println(customer.getPassword());
            PR.println(customer.getName());
            PR.println(customer.getEmail());
            PR.println(customer.getRole());
            PR.println(customer.getAddress());
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }



    public Customer login(String username, String password) {
        Customer customer;
        try (Scanner readUser = new Scanner(userFile);){
            String id;
            String usname;
            String pass;
            String name;
            String email;
            String role;
            String address;
            while (readUser.hasNext()){
                id = readUser.nextLine();
                usname = readUser.nextLine();
                pass = readUser.nextLine();
                name = readUser.nextLine();
                email = readUser.nextLine();
                role = readUser.nextLine();
                address = readUser.nextLine();
                if (username.equals(usname)&&password.equals(pass)) {
                    customer = new Customer(id,username,password,name,email,role,address);
                    customers.add(customer);
                    return customer;
                }

            }
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
        }
return null;
    }



    public void createEmployee(Employee employee) {
        employees.add(employee);
        try (PrintWriter PR = new PrintWriter(new FileWriter(adminFile));){
            PR.println(employee.getUserID());
            PR.println(employee.getuserName());
            PR.println(employee.getPassword());
            PR.println(employee.getName());
            PR.println(employee.getEmail());
            PR.println(employee.getRole());
            PR.println(employee.getAddress());
            PR.println(employee.getPosition());

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }



    public Employee loginEmployee(String username, String password) {
        Employee employee;
        try (Scanner readEmployee = new Scanner(adminFile);) {
            String id;
            String usname;
            String pass;
            String name;
            String email;
            String role;
            String address;
            String position;
            while (readEmployee.hasNext()) {
                id = readEmployee.nextLine();
                usname = readEmployee.nextLine();
                pass = readEmployee.nextLine();
                name = readEmployee.nextLine();
                email = readEmployee.nextLine();
                role = readEmployee.nextLine();
                address = readEmployee.nextLine();
                position = readEmployee.nextLine();
                if (username.equals(usname) && password.equals(pass)) {
                    employee = new Employee(id,username,password,name, email, role, address,position);
                    employees.add(employee);
                    return employee;
                }

            }
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }



    public void createAdmin(Admin admin) {
        admins.add(admin);
        try (PrintWriter PR = new PrintWriter(new FileWriter(adminFile));){
            PR.println(admin.getUserID());
            PR.println(admin.getuserName());
            PR.println(admin.getPassword());
            PR.println(admin.getName());
            PR.println(admin.getEmail());
            PR.println(admin.getRole());
            PR.println(admin.getAddress());
            PR.println(admin.getPosition());

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }



    public Admin loginAdmin(String username, String password) {
        Admin admin;
        try (Scanner readAdmin = new Scanner(adminFile);) {
            String id;
            String usname;
            String pass;
            String name;
            String email;
            String role;
            String address;
            String position;
            while (readAdmin.hasNext()) {
                id = readAdmin.nextLine();
                usname = readAdmin.nextLine();
                pass = readAdmin.nextLine();
                name = readAdmin.nextLine();
                email = readAdmin.nextLine();
                role = readAdmin.nextLine();
                address = readAdmin.nextLine();
                position = readAdmin.nextLine();
                if (username.equals(usname) && password.equals(pass)) {
                    admin = new Admin(id,username,password,name, email, role, address,position);
                    admins.add(admin);
                    return admin;
                }

            }
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }



public void createAccount(CheckingAccount checkingAccount) {
    try( PrintWriter PR = new PrintWriter(new FileWriter(checkingAccountFile))) {
       PR.println(checkingAccount.getAccountNumber());
       PR.println(checkingAccount.getID());
       PR.println("Checking");
       PR.println(checkingAccount.getBalance());
       PR.println(checkingAccount.getStatus());
    } catch (IOException e) {
        System.out.println(e.getMessage());
    }

}



public CheckingAccount selectCheckingAccount(String accountNumber) {
    CheckingAccount checkingAccount1;
    try (Scanner readAccount = new Scanner(checkingAccountFile)) {
        String acnum;
        String iD;
        String type;
        double balance;
        String status;
        while (readAccount.hasNext()) {
            acnum = readAccount.nextLine();
            iD = readAccount.nextLine();
            type = readAccount.nextLine();
            balance = readAccount.nextDouble();
            status = readAccount.nextLine();
            if (accountNumber.equals(acnum)) {
                checkingAccount1 = new CheckingAccount(acnum, iD, balance);
                return checkingAccount1;
            }
        }

    } catch (FileNotFoundException e) {
        System.out.println(e.getMessage());

    }
    return null;
}



    public void createAccount(SavingAccount savingAccount) {
        try( PrintWriter PR = new PrintWriter(new FileWriter(savingAccountFile))) {
            PR.println(savingAccount.getAccountNumber());
            PR.println(savingAccount.getID());
            PR.println("Saving");
            PR.println(savingAccount.getBalance());
            PR.println(savingAccount.getStatus());
            PR.println(savingAccount.getInterestRate());
            PR.println(savingAccount.getMinimumBalance());
            PR.println(savingAccount.getWithdrawLimit());

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }



    public SavingAccount selectSavingAccount(String accountNumber) {
        SavingAccount savingAccount;
        try (Scanner readAccount = new Scanner(checkingAccountFile)) {
            String acnum;
            String iD;
            String type;
            double balance;
            String status;
            double rate;
            double min;
            int lim;
            while (readAccount.hasNext()) {
                acnum = readAccount.nextLine();
                iD = readAccount.nextLine();
                type = readAccount.nextLine();
                balance = readAccount.nextDouble();
                status = readAccount.nextLine();
                rate = readAccount.nextDouble();
                min = readAccount.nextDouble();
                lim = readAccount.nextInt();
                if (accountNumber.equals(acnum)) {
                    savingAccount = new SavingAccount(acnum, iD, type,balance,status,rate,min,lim);

                    return savingAccount;
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());

        }
        return null;
    }



void addTransaction(Transaction transaction) {
    try (PrintWriter PR =new PrintWriter(new FileWriter(transFile))){
        PR.println(transaction.getTransactionId());
        PR.println(transaction.getAmount());
        PR.println(transaction.getSourceAccount());
        PR.println(transaction.getDestinationAccount());
        PR.println(transaction.getStatus());


    } catch (IOException e) {
        System.out.println(e.getMessage());
    }

}



List<Transaction> selectTransaction(Scanner sourceAccount) {
        Transaction transaction;
        List<Transaction> transactionlist =new ArrayList<>();
    try (Scanner readTransaction = new Scanner(transFile)) {
        String id ;
        double amount;
        String srcA;
        String destination;
        String status;
        while (readTransaction.hasNext()) {
            id = readTransaction.nextLine();
            amount = readTransaction.nextDouble();
            srcA = readTransaction.nextLine();
            destination = readTransaction.nextLine();
            status = readTransaction.nextLine();
            if (sourceAccount.equals(srcA)){
            transaction = new Transaction(id,amount,srcA,destination,status);
            transactionlist.add(transaction);

            }
        }
        return transactionlist;
    } catch (FileNotFoundException e) {
        System.out.println(e.getMessage());
    }
    return null;
        }




}
