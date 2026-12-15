package murach.sql;

import java.util.List;
import murach.business.User;

public class SQLUtil {
    // Escape database text before putting it inside HTML.
    public static String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }


    public static String getHtmlTable(List<User> users) {
        StringBuilder html = new StringBuilder("<table><tr><th>userid</th><th>email</th><th>firstname</th><th>lastname</th></tr>");
        for (User user : users) {
            html.append("<tr><td>").append(user.getUserId())
                .append("</td><td>").append(escapeHtml(user.getEmail()))
                .append("</td><td>").append(escapeHtml(user.getFirstName()))
                .append("</td><td>").append(escapeHtml(user.getLastName())).append("</td></tr>");
        }
        return html.append("</table>").toString();
    }
}
