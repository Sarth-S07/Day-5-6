
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.Date;

public class BankApp {

    static Scanner sc = new Scanner(System.in);

    static AccountDAO accountDAO = new AccountDAO();
    static TransactionDAO transactionDAO = new TransactionDAO();

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== BANK ACCOUNT MANAGEMENT SYSTEM =====");
            System.out.println("1. Create New Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Fund Transfer");
            System.out.println("5. View Account Details");
            System.out.println("6. View All Accounts");
            System.out.println("7. Mini Statement");
            System.out.println("8. Batch Create Accounts");
            System.out.println("9. Exit");

            System.out.print("Enter your choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {

                case 1:
                    createAccount();
                    break;

                case 2:
                    System.out.print("Enter Account ID: ");
                    int depositId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter Amount: ");
                    BigDecimal depositAmount = new BigDecimal(sc.nextLine());

                    accountDAO.deposit(depositId, depositAmount);
                    break;

                case 3:
                    System.out.print("Enter Account ID: ");
                    int withdrawId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter Amount: ");
                    BigDecimal withdrawAmount = new BigDecimal(sc.nextLine());

                    accountDAO.withdraw(withdrawId, withdrawAmount);
                    break;

                case 4:
                    System.out.print("Enter Sender Account ID: ");
                    int fromId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter Receiver Account ID: ");
                    int toId = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter Amount: ");
                    BigDecimal transferAmount = new BigDecimal(sc.nextLine());

                    accountDAO.transfer(fromId, toId, transferAmount);
                    break;

                case 5:
                    System.out.print("Enter Account ID: ");
                    int viewId = Integer.parseInt(sc.nextLine());

                    accountDAO.viewAccount(viewId);
                    break;

                case 6:
                    accountDAO.viewAllAccounts();
                    break;

                case 7:
                    System.out.print("Enter Account ID: ");
                    int statementId = Integer.parseInt(sc.nextLine());

                    transactionDAO.miniStatement(statementId);
                    break;

                case 8:
                    batchCreateAccounts();
                    break;

                case 9:
                    System.out.println("Thank you for using Bank Management System!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 9);

        sc.close();
    }

    // Create a single account
    static void createAccount() {

        Account account = readAccountDetails();

        accountDAO.createAccount(account);
    }

    // Read account details
    static Account readAccountDetails() {

        System.out.print("Enter Account Holder Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Initial Balance: ");
        BigDecimal balance = new BigDecimal(sc.nextLine());

        System.out.print("Enter Account Type (Savings/Current): ");
        String type = sc.nextLine();

        return new Account(
            0,
            name,
            email,
            balance,
            type,
            Date.valueOf(LocalDate.now())
        );
    }

    // Batch account creation
    static void batchCreateAccounts() {

        System.out.print("How many accounts do you want to create? ");
        int count = Integer.parseInt(sc.nextLine());

        if (count <= 0) {
            System.out.println("Invalid number of accounts!");
            return;
        }

        List<Account> accounts = new ArrayList<>();

        for (int i = 1; i <= count; i++) {

            System.out.println("\nEnter Details for Account " + i);

            Account account = readAccountDetails();

            accounts.add(account);
        }

        accountDAO.batchCreateAccounts(accounts);
    }
}
