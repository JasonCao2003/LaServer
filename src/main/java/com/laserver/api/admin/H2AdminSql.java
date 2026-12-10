package com.laserver.api.admin;

import org.h2.util.ScriptReader;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.StringJoiner;

public final class H2AdminSql {

    private H2AdminSql() {
    }

    public static void main(String[] args) {
        try (var connection = DriverManager.getConnection(args[0], args[1], System.getenv("DB_PASSWORD"));
             var statement = connection.createStatement();
             var script = new ScriptReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            connection.setAutoCommit(false);
            try {
                String sql;
                while ((sql = script.readStatement()) != null) {
                    if (!sql.isBlank() && statement.execute(sql)) {
                        try (var rows = statement.getResultSet()) {
                            printRows(rows);
                        }
                    }
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("H2: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void printRows(ResultSet rows) throws SQLException {
        int columns = rows.getMetaData().getColumnCount();
        while (rows.next()) {
            var line = new StringJoiner("\t");
            for (int column = 1; column <= columns; column++) {
                Object value = rows.getObject(column);
                if (value instanceof Boolean flag) {
                    value = flag ? 1 : 0;
                }
                line.add(value == null ? "NULL" : value.toString()
                        .replace('\t', ' ').replace('\r', ' ').replace('\n', ' '));
            }
            System.out.println(line);
        }
    }
}
