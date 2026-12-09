package murach.sql;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;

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
                boolean onRender = "true".equals(System.getenv("RENDER"));
                String dbURL = System.getenv(onRender ? "SQL_GATEWAY_DB_URL" : "DB_URL");
                String username = System.getenv(onRender ? "SQL_GATEWAY_DB_USER" : "DB_USER");
                String password = System.getenv(onRender ? "SQL_GATEWAY_DB_PASSWORD" : "DB_PASSWORD");
                if (dbURL == null || dbURL.isBlank() || username == null || username.isBlank() || password == null) {
                    throw new SQLException(onRender
                            ? "The SQL practice database is not configured."
                            : "Set DB_URL, DB_USER and DB_PASSWORD before running this application.");
                }
                if (onRender && username.equals(System.getenv("DB_USER"))) {
                    throw new SQLException("The SQL practice database requires a separate account.");
                }
                try (Connection connection = DriverManager.getConnection(dbURL, username, password);
                     Statement statement = connection.createStatement()) {
                    statement.setQueryTimeout(15);
                    if (statement.execute(sqlStatement)) {
                        try (ResultSet resultSet = statement.getResultSet()) {
                            sqlResult = SQLUtil.getHtmlTable(resultSet);
                        }
                    } else {
                        int count = statement.getUpdateCount();
                        sqlResult = "<p>The statement executed successfully.";
                        if (count > 0) sqlResult += "<br>" + count + " row(s) affected.";
                        sqlResult += "</p>";
                    }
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
}
