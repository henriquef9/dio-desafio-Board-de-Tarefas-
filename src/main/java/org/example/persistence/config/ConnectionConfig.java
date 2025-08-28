package org.example.persistence.config;

import static lombok.AccessLevel.PRIVATE;
import lombok.NoArgsConstructor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@NoArgsConstructor(access = PRIVATE)
public class ConnectionConfig {

    private static final String URL = "jdbc:mysql://gondola.proxy.rlwy.net:56452/railway";
    private static final String USER = "root";
    private static final String PASSWORD = "JgdEyPAGPSTqQivrHnOvIJCLyDnMlFZG";

    public static Connection getConnection() throws SQLException {

        var connection = DriverManager.getConnection(URL, USER, PASSWORD);
        connection.setAutoCommit(false);
        return connection;

    }

}
