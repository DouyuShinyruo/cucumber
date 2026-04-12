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
    private Connection transactionConnection;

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
        if (transactionConnection != null) {
            try { transactionConnection.close(); } catch (Exception ignored) {}
            transactionConnection = null;
        }
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
            log.info("MySqlAgent {} disconnected", getAgentName());
        }
    }

    @Override
    public void beginTransaction() {
        try {
            if (transactionConnection == null || transactionConnection.isClosed()) {
                transactionConnection = dataSource.getConnection();
            }
            transactionConnection.setAutoCommit(false);
            log.info("MySqlAgent {} transaction started", getAgentName());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to begin transaction", e);
        }
    }

    @Override
    public void commitTransaction() {
        try {
            if (transactionConnection != null) {
                transactionConnection.commit();
                transactionConnection.setAutoCommit(true);
                transactionConnection.close();
                transactionConnection = null;
                log.info("MySqlAgent {} transaction committed", getAgentName());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to commit transaction", e);
        }
    }

    @Override
    public void rollbackTransaction() {
        try {
            if (transactionConnection != null) {
                transactionConnection.rollback();
                transactionConnection.setAutoCommit(true);
                transactionConnection.close();
                transactionConnection = null;
                log.info("MySqlAgent {} transaction rolled back", getAgentName());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to rollback transaction", e);
        }
    }

    private Connection getConnection() throws SQLException {
        if (transactionConnection != null && !transactionConnection.isClosed()) {
            return transactionConnection;
        }
        return dataSource.getConnection();
    }

    private void prepareStatement(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    @Override
    public ResultSet executeQuery(String query, Object... params) {
        try {
            PreparedStatement ps = getConnection().prepareStatement(query);
            prepareStatement(ps, params);
            return ps.executeQuery();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute query: " + query, e);
        }
    }

    @Override
    public int executeUpdate(String query, Object... params) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            prepareStatement(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute update: " + query, e);
        }
    }

    @Override
    public List<Map<String, Object>> queryForList(String query, Object... params) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            prepareStatement(ps, params);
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
    public int[] executeBatch(String query, List<Object[]> paramsList) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            for (Object[] params : paramsList) {
                prepareStatement(ps, params);
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            log.info("MySqlAgent {} batch executed {} statements", getAgentName(), results.length);
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute batch: " + query, e);
        }
    }

    @Override
    public void cleanup() {
        disconnect();
    }
}
