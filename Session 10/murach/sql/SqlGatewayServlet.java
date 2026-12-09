package murach.sql;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;
import murach.data.DemoUserTable;

public class SqlGatewayServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        getServletContext().getRequestDispatcher("/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String sqlStatement = request.getParameter("sqlStatement");
        String sqlResult;
        if (sqlStatement == null || sqlStatement.isBlank()) {
            sqlResult = "<p>Please enter an SQL statement.</p>";
        } else {
            sqlStatement = sqlStatement.trim();
            try {
                Class.forName("org.postgresql.Driver");
                String dbURL = System.getenv("DB_URL");
                String username = System.getenv("DB_USER");
                String password = System.getenv("DB_PASSWORD");
                if (dbURL == null || dbURL.isBlank() || username == null || username.isBlank() || password == null) {
                    throw new SQLException("Set DB_URL, DB_USER and DB_PASSWORD before running this application.");
                }
                try (Connection connection = DriverManager.getConnection(dbURL, username, password)) {
                    sqlResult = execute(connection, sqlStatement);
                }
            } catch (ClassNotFoundException | SQLException e) {
                sqlResult = "<p>Error executing the SQL statement:<br>"
                        + SQLUtil.escapeHtml(e.getMessage()) + "</p>";
            }
        }
        request.setAttribute("sqlStatement", sqlStatement);
        request.setAttribute("sqlResult", sqlResult);
        getServletContext().getRequestDispatcher("/index.jsp").forward(request, response);
    }

    private String execute(Connection connection, String sql) throws SQLException {
        if (DemoUserTable.isEnabled()) {
            try (PreparedStatement statement = PracticeSql.prepare(connection, sql)) {
                DemoUserTable.initialize(connection);
                statement.setMaxRows(100);
                statement.setQueryTimeout(15);
                return displayResult(statement, statement.execute());
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.setQueryTimeout(15);
            return displayResult(statement, statement.execute(sql));
        }
    }

    private String displayResult(Statement statement, boolean query) throws SQLException {
        if (query) {
            try (ResultSet resultSet = statement.getResultSet()) {
                return SQLUtil.getHtmlTable(resultSet);
            }
        }
        int count = statement.getUpdateCount();
        String result = "<p>The statement executed successfully.";
        if (count > 0) {
            result += "<br>" + count + " row(s) affected.";
        }
        return result + "</p>";
    }
}
