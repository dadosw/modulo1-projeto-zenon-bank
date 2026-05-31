package br.com.zenon.fraud;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionFactory {

    private ConnectionFactory() {}

    public static Connection getConnection(){
        try {
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/zenon_frauds?rewriteBatchedStatements=true", "root", "senha123");
        } catch (java.sql.SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
