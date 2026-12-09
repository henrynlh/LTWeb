package murach.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import murach.data.DemoUserTable;

final class PracticeSql {
    private static final String TABLE = DemoUserTable.NAME;
    private static final String LITERAL = "'((?:[^']|'')*)'";
    private static final Pattern SELECT = example("SELECT\\s+\\*\\s+FROM\\s+\"User\""
            + "(?:\\s+WHERE\\s+Email\\s*=\\s*" + LITERAL + ")?");
    private static final Pattern INSERT = example("INSERT\\s+INTO\\s+\"User\"\\s*"
            + "\\(\\s*Email\\s*,\\s*FirstName\\s*,\\s*LastName\\s*\\)\\s*VALUES\\s*"
            + "\\(\\s*" + LITERAL + "\\s*,\\s*" + LITERAL + "\\s*,\\s*" + LITERAL + "\\s*\\)");
    private static final String EDITABLE_COLUMN = "(Email|FirstName|LastName)";
    private static final Pattern UPDATE = example("UPDATE\\s+\"User\"\\s+SET\\s+"
            + EDITABLE_COLUMN + "\\s*=\\s*" + LITERAL
            + "(?:\\s*,\\s*" + EDITABLE_COLUMN + "\\s*=\\s*" + LITERAL + ")?"
            + "\\s+WHERE\\s+Email\\s*=\\s*" + LITERAL);
    private static final Pattern DELETE = example("DELETE\\s+FROM\\s+\"User\"\\s+WHERE\\s+Email\\s*=\\s*" + LITERAL);

    private PracticeSql() {
    }

    private static Pattern example(String expression) {
        return Pattern.compile(expression + "\\s*;?", Pattern.CASE_INSENSITIVE);
    }

    // Use fixed SQL against the practice table. Browser input can only supply values.
    static PreparedStatement prepare(Connection connection, String sql) throws SQLException {
        if (sql.length() <= 1000) {
            Matcher select = SELECT.matcher(sql);
            if (select.matches()) {
                if (select.group(1) != null) {
                    return bind(connection, "SELECT * FROM " + TABLE + " WHERE Email = ?", select.group(1));
                }
                return connection.prepareStatement("SELECT * FROM " + TABLE + " ORDER BY UserID DESC");
            }
            Matcher insert = INSERT.matcher(sql);
            if (insert.matches()) {
                return bind(connection, "INSERT INTO " + TABLE + " (Email, FirstName, LastName) VALUES (?, ?, ?)",
                        insert.group(1), insert.group(2), insert.group(3));
            }
            Matcher update = UPDATE.matcher(sql);
            if (update.matches()) {
                String firstColumn = update.group(1);
                String secondColumn = update.group(3);
                String query = "UPDATE " + TABLE + " SET " + firstColumn + " = ?";
                if (secondColumn == null) {
                    return bind(connection, query + " WHERE Email = ?", update.group(2), update.group(5));
                }
                if (firstColumn.equalsIgnoreCase(secondColumn)) {
                    throw new SQLException("Each column can only be updated once.");
                }
                return bind(connection, query + ", " + secondColumn + " = ? WHERE Email = ?",
                        update.group(2), update.group(4), update.group(5));
            }
            Matcher delete = DELETE.matcher(sql);
            if (delete.matches()) {
                return bind(connection, "DELETE FROM " + TABLE + " WHERE Email = ?", delete.group(1));
            }
        }
        throw new SQLException("Use a SELECT, INSERT, UPDATE or DELETE example from sql/examples.sql.");
    }

    private static PreparedStatement bind(Connection connection, String sql, String... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        try {
            for (int index = 0; index < values.length; index++) {
                statement.setString(index + 1, values[index].replace("''", "'"));
            }
            return statement;
        } catch (SQLException e) {
            statement.close();
            throw e;
        }
    }
}
