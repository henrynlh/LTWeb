package murach.sql;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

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
                sqlResult = PracticeSql.execute(sqlStatement);
            } catch (IllegalArgumentException e) {
                sqlResult = "<p>Error executing the SQL statement:<br>"
                        + SQLUtil.escapeHtml(e.getMessage()) + "</p>";
            } catch (RuntimeException e) {
                log("Unable to run Session 12 database operation: " + e.getClass().getSimpleName());
                sqlResult = "<p>Database operation failed. Check the connection and run sql/setup.sql.</p>";
            }
        }
        request.setAttribute("sqlStatement", sqlStatement);
        request.setAttribute("sqlResult", sqlResult);
        getServletContext().getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
