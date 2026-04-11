package io.github.shinyruo.hellocucumber.agent;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;

import java.sql.*;
import java.util.*;

@Getter
@Log4j2
public class MySqlAgent extends AbstractAgent implements JDBCAgent {

    private HikariDataSource dataSource;

    public MySqlAgent(String agentName, Properties properties) {
        super(agentName, properties);
    }

    @Override
    public void connect() {
        String jdbcUrl = getProperties().getProperty("jdbcUrl");
        String username = getProperties().getProperty("username", "");
        String password = getProperties().getProperty("password", "");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);

        String maxPoolSize = getProperties().getProperty("maximumPoolSize", "10");
        config.setMaximumPoolSize(Integer.parseInt(maxPoolSize));

        String connectionTimeout = getProperties().getProperty("connectionTimeout", "30000");
        config.setConnectionTimeout(Long.parseLong(connectionTimeout));

        this.dataSource = new HikariDataSource(config);
        log.info("MySqlAgent {} connected to {}", getAgentName(), jdbcUrl);
    }

    @Override
    public void disconnect() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
            log.info("MySqlAgent {} disconnected", getAgentName());
        }
    }

    @Override
    public ResultSet executeQuery(String query, Object... params) {
        try {
            PreparedStatement ps = dataSource.getConnection().prepareStatement(query);
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeQuery();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute query: " + query, e);
        }
    }

    @Override
    public int executeUpdate(String query, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute update: " + query, e);
        }
    }

    @Override
    public List<Map<String, Object>> queryForList(String query, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ResultSet rs = ps.executeQuery();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            List<Map<String, Object>> results = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnLabel(i), rs.getObject(i));
                }
                results.add(row);
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute queryForList: " + query, e);
        }
    }

    @Override
    public void cleanup() {
        disconnect();
    }
}
