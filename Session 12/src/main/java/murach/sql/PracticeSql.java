package murach.sql;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import murach.business.User;
import murach.data.UserDB;

final class PracticeSql {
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

    static String execute(String sql) {
        if (sql.length() <= 1000) {
            Matcher select = SELECT.matcher(sql);
            if (select.matches()) {
                if (select.group(1) == null) return SQLUtil.getHtmlTable(UserDB.selectUsers());
                User user = UserDB.selectUser(value(select, 1));
                return SQLUtil.getHtmlTable(user == null ? List.of() : List.of(user));
            }
            Matcher insert = INSERT.matcher(sql);
            if (insert.matches()) {
                int count = UserDB.insert(new User(value(insert, 2), value(insert, 3), value(insert, 1)));
                return count == 0 ? "<p>This email address already exists.</p>" : affected(count);
            }
            Matcher update = UPDATE.matcher(sql);
            if (update.matches()) {
                String column = update.group(1);
                String secondColumn = update.group(3);
                if (column.equalsIgnoreCase(secondColumn)) {
                    throw new IllegalArgumentException("Each column can only be updated once.");
                }
                String first = value(update, 2);
                String second = secondColumn == null ? null : value(update, 4);
                return affected(UserDB.update(value(update, 5), user -> {
                    setField(user, column, first);
                    if (secondColumn != null) setField(user, secondColumn, second);
                }));
            }
            Matcher delete = DELETE.matcher(sql);
            if (delete.matches()) return affected(UserDB.delete(value(delete, 1)));
        }
        throw new IllegalArgumentException("Use a SELECT, INSERT, UPDATE or DELETE example from sql/examples.sql.");
    }

    private static String value(Matcher match, int group) {
        String value = match.group(group).replace("''", "'");
        if (value.isBlank() || value.length() > 50) {
            throw new IllegalArgumentException("Enter a value between 1 and 50 characters.");
        }
        return value;
    }

    private static void setField(User user, String column, String value) {
        switch (column.toLowerCase(Locale.ROOT)) {
            case "email" -> user.setEmail(value);
            case "firstname" -> user.setFirstName(value);
            case "lastname" -> user.setLastName(value);
            default -> throw new IllegalArgumentException("Unknown field.");
        }
    }

    private static String affected(int count) {
        return "<p>The statement executed successfully.<br>" + count + " row(s) affected.</p>";
    }
}
