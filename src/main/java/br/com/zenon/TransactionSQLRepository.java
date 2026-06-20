package br.com.zenon;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository {

    public static final int JDBC_BATCH = 2_500;

    private final String INSERT_TRANSACTION =
        """
        INSERT INTO TRANSACTIONS
        (step, transaction_type, amount, origin_name, origin_old_balance, origin_new_balance, recipient_name, recipient_old_balance, recipient_new_balance, is_fraud, is_flagged_fraud)
        VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
        """;

    private final String FIND_TRANSACTION_BY_ORIGIN_NAME =
        """
        SELECT *
        FROM TRANSACTIONS
        where ORIGIN_NAME = ?;
        """;


    @Override
    public Optional<Transaction> findTransactionByOriginName(String originName) {

        try (Connection conn = DriverManagerFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_TRANSACTION_BY_ORIGIN_NAME)) {
            ps.setString(1, originName);
            ps.executeQuery();
            ResultSet rs = ps.getResultSet();
            if (rs.next()) {
                long id = rs.getLong("id");
                long step = rs.getLong("step");
                String transactionType = rs.getString("transaction_type");
                BigDecimal amount = rs.getBigDecimal("amount");
                String originName1 = rs.getString("origin_name");
                BigDecimal originOldBalance = rs.getBigDecimal("origin_old_balance");
                BigDecimal originNewBalance = rs.getBigDecimal("origin_new_balance");
                String recipientName = rs.getString("recipient_name");
                BigDecimal recipientOldBalance = rs.getBigDecimal("recipient_old_balance");
                BigDecimal recipientNewBalance = rs.getBigDecimal("recipient_new_balance");
                boolean isFraud = rs.getBoolean("is_fraud");
                boolean isFlaggedFraud = rs.getBoolean("is_flagged_fraud");
                return Optional.of(new Transaction(
                        step,
                        TransactionType.valueOf(transactionType),
                        amount,
                        new TransactionCustomer(originName1, originOldBalance, originNewBalance),
                        new TransactionCustomer(recipientName, recipientOldBalance, recipientNewBalance),
                        isFraud,
                        isFlaggedFraud
                ));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(Transaction transaction) {
        try (Connection conn = DriverManagerFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_TRANSACTION)) {
            ps.setLong(1, transaction.step());
            ps.setString(2, transaction.transactionType().toString());
            ps.setBigDecimal(3, transaction.amount());
            ps.setString(4, transaction.origin().name());
            ps.setBigDecimal(5, transaction.origin().oldBalance());
            ps.setBigDecimal(6, transaction.origin().newBalance());
            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().oldBalance());
            ps.setBigDecimal(9, transaction.recipient().newBalance());
            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void batchSave(List<Transaction> transactions) {

        try (Connection conn = DriverManagerFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_TRANSACTION)) {
            conn.setAutoCommit(false);
            int cont = 0;
            for (Transaction transaction : transactions) {
                ps.setLong(1, transaction.step());
                ps.setString(2, transaction.transactionType().toString());
                ps.setBigDecimal(3, transaction.amount());
                ps.setString(4, transaction.origin().name());
                ps.setBigDecimal(5, transaction.origin().oldBalance());
                ps.setBigDecimal(6, transaction.origin().newBalance());
                ps.setString(7, transaction.recipient().name());
                ps.setBigDecimal(8, transaction.recipient().oldBalance());
                ps.setBigDecimal(9, transaction.recipient().newBalance());
                ps.setBoolean(10, transaction.isFraud());
                ps.setBoolean(11, transaction.isFlaggedFraud());
                ps.addBatch();
                cont++;
                if (cont == JDBC_BATCH) {
                    IO.println("Executando batch de " + JDBC_BATCH + " transações... (JDBC)");
                    ps.executeBatch();
                    conn.commit();
                    cont = 0;
                }
            }
            if (cont > 0) {
                IO.println("Executando batch final de " + cont + " transações... (JDBC)");
                ps.executeBatch();
                conn.commit();
            }
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
