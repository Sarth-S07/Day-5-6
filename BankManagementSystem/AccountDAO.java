
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    TransactionDAO transactionDAO = new TransactionDAO();

public void createAccount(Account account) {

    String sql = "INSERT INTO accounts " +
                 "(account_holder, email, balance, account_type, created_date) " +
                 "VALUES (?, ?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try (PreparedStatement ps = con.prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, account.getAccountHolder());
            ps.setString(2, account.getEmail());
            ps.setBigDecimal(3, account.getBalance());
            ps.setString(4, account.getAccountType());
            ps.setDate(5, account.getCreatedDate());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int accountId = rs.getInt(1);

                    if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                        transactionDAO.addTransaction(
                            con, accountId, "CREDIT",
                            account.getBalance(), "Initial Deposit"
                        );
                    }
                }
            }

            con.commit();

            System.out.println("Account created successfully!");

        } catch (SQLException e) {
            con.rollback();
            throw e;
        }

    } catch (SQLException e) {
        System.out.println("Database Error: " + e.getMessage());
        System.out.println("Error Code: " + e.getErrorCode());
        System.out.println("SQL State: " + e.getSQLState());
    }
}


public void deposit(int accountId, BigDecimal amount) {

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
        System.out.println("Amount must be greater than zero!");
        return;
    }

    String sql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Account not found!");
            }

            transactionDAO.addTransaction(
                con, accountId, "CREDIT", amount, "Money Deposit"
            );

            con.commit();

            System.out.println("Money deposited successfully!");

        } catch (SQLException e) {
            con.rollback();
            throw e;
        }

    } catch (SQLException e) {
        System.out.println("Database Error: " + e.getMessage());
    }
}


public void withdraw(int accountId, BigDecimal amount) {

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
        System.out.println("Amount must be greater than zero!");
        return;
    }

    String sql = "UPDATE accounts SET balance = balance - ? " +
                 "WHERE account_id = ? AND balance >= ?";

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountId);
            ps.setBigDecimal(3, amount);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException(
                    "Account not found or insufficient balance!"
                );
            }

            transactionDAO.addTransaction(
                con, accountId, "DEBIT", amount, "Money Withdrawal"
            );

            con.commit();

            System.out.println("Money withdrawn successfully!");

        } catch (SQLException e) {
            con.rollback();
            throw e;
        }

    } catch (SQLException e) {
        System.out.println("Database Error: " + e.getMessage());
    }
}


public void transfer(int fromId, int toId, BigDecimal amount) {

    if (fromId == toId) {
        System.out.println("Cannot transfer to the same account!");
        return;
    }

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
        System.out.println("Amount must be greater than zero!");
        return;
    }

    String debitSQL = "UPDATE accounts SET balance = balance - ? " +
                      "WHERE account_id = ? AND balance >= ?";

    String creditSQL = "UPDATE accounts SET balance = balance + ? " +
                       "WHERE account_id = ?";

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try {

            // Deduct money from sender
            try (PreparedStatement ps = con.prepareStatement(debitSQL)) {

                ps.setBigDecimal(1, amount);
                ps.setInt(2, fromId);
                ps.setBigDecimal(3, amount);

                if (ps.executeUpdate() == 0) {
                    throw new SQLException(
                        "Sender account not found or insufficient balance!"
                    );
                }
            }

            // Create a savepoint
            Savepoint sp = con.setSavepoint("AfterDebit");

            // Add money to receiver
            try (PreparedStatement ps = con.prepareStatement(creditSQL)) {

                ps.setBigDecimal(1, amount);
                ps.setInt(2, toId);

                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Receiver account not found!");
                }
            }

            // Record both transactions
            transactionDAO.addTransaction(
                con, fromId, "DEBIT", amount, "Fund Transfer"
            );

            transactionDAO.addTransaction(
                con, toId, "CREDIT", amount, "Fund Transfer"
            );

            con.commit();

            System.out.println("Money transferred successfully!");

        } catch (SQLException e) {

            con.rollback();

            throw e;
        }

    } catch (SQLException e) {
        System.out.println("Transfer Failed: " + e.getMessage());
    }
}


public void viewAccount(int accountId) {

    String sql = "SELECT * FROM accounts WHERE account_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, accountId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                System.out.println("\n===== ACCOUNT DETAILS =====");
                System.out.println("Account ID: " + rs.getInt("account_id"));
                System.out.println("Holder: " + rs.getString("account_holder"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Balance: ₹" + rs.getBigDecimal("balance"));
                System.out.println("Account Type: " + rs.getString("account_type"));
                System.out.println("Created Date: " + rs.getDate("created_date"));

            } else {
                System.out.println("Account not found!");
            }
        }

    } catch (SQLException e) {
        System.out.println("Database Error: " + e.getMessage());
    }
}


public void viewAllAccounts() {

    String sql = "SELECT * FROM accounts";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        ResultSetMetaData meta = rs.getMetaData();

        int columns = meta.getColumnCount();

        System.out.println("\n===== ALL BANK ACCOUNTS =====");

        for (int i = 1; i <= columns; i++) {
            System.out.print(meta.getColumnName(i) + "\t");
        }

        System.out.println();

        while (rs.next()) {

            for (int i = 1; i <= columns; i++) {
                System.out.print(rs.getString(i) + "\t");
            }

            System.out.println();
        }

    } catch (SQLException e) {
        System.out.println("Database Error: " + e.getMessage());
    }
}


public void batchCreateAccounts(List<Account> accounts) {

    String sql = "INSERT INTO accounts " +
                 "(account_holder, email, balance, account_type, created_date) " +
                 "VALUES (?, ?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (Account account : accounts) {

                ps.setString(1, account.getAccountHolder());
                ps.setString(2, account.getEmail());
                ps.setBigDecimal(3, account.getBalance());
                ps.setString(4, account.getAccountType());
                ps.setDate(5, account.getCreatedDate());

                ps.addBatch();
            }

            ps.executeBatch();

            con.commit();

            System.out.println("Accounts created successfully in batch!");

        } catch (SQLException e) {

            con.rollback();
            throw e;
        }

    } catch (SQLException e) {

        System.out.println("Batch Error: " + e.getMessage());
        System.out.println("Error Code: " + e.getErrorCode());
        System.out.println("SQL State: " + e.getSQLState());
    }
}


public void updateBalanceUsingResultSet(int accountId, BigDecimal newBalance) {

    if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
        System.out.println("Balance cannot be negative!");
        return;
    }

    String sql = "SELECT * FROM accounts WHERE account_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(
             sql,
             ResultSet.TYPE_SCROLL_SENSITIVE,
             ResultSet.CONCUR_UPDATABLE)) {

        ps.setInt(1, accountId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                rs.updateBigDecimal("balance", newBalance);

                rs.updateRow();

                System.out.println("Balance updated successfully!");

            } else {
                System.out.println("Account not found!");
            }
        }

    } catch (SQLException e) {
        System.out.println("Database Error: " + e.getMessage());
    }
}

}
