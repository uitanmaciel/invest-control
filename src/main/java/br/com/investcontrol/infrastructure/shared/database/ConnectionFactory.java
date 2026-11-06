package br.com.investcontrol.infrastructure.shared.database;

import br.com.investcontrol.infrastructure.shared.configuration.Configuration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private final Configuration configuration;

    public ConnectionFactory(Configuration configuration) {
        this.configuration = configuration;
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(configuration.jdbcUrl(), configuration.user(), configuration.password());
    }
}
