
import java.sql.*;
import java.math.BigDecimal;

public class TransactionDAO {

    // Record a transaction
    public void addTransaction(Connection con, int accountId,
                               String type, BigDecimal amount,
                               String description) throws SQLException {

        String sql = "INSERT INTO transactions " +
                     "(account_id, txn_type, amount, description) " +
                     "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setString(4, description);

            ps.executeUpdate();
        }
    }

    // Display last 5 transactions
    public void miniStatement(int accountId) {

        String sql = "SELECT * FROM transactions " +
                     "WHERE account_id = ? " +
                     "ORDER BY txn_date DESC, txn_id DESC LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== MINI STATEMENT =====");
                System.out.println("Transaction ID | Type | Amount | Date | Description");

                while (rs.next()) {

                    System.out.println(
                        rs.getInt("txn_id") + " | " +
                        rs.getString("txn_type") + " | " +
                        rs.getBigDecimal("amount") + " | " +
                        rs.getTimestamp("txn_date") + " | " +
                        rs.getString("description")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}
