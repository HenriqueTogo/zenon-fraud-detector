package br.com.zenon;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DriverManagerFactory {

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/zenon?rewriteBatchedStatements=true", "root", "root");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
