package io.github.shinyruo.hellocucumber.agent;

import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

public interface JDBCAgent extends Agent {

    void connect();

    void disconnect();

    void beginTransaction();

    void commitTransaction();

    void rollbackTransaction();

    ResultSet executeQuery(String query, Object... params);

    int executeUpdate(String query, Object... params);

    List<Map<String, Object>> queryForList(String query, Object... params);

    int[] executeBatch(String query, List<Object[]> paramsList);
}
