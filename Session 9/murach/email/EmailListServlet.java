package murach.email;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import murach.business.User;
import murach.data.UserIO;

public class EmailListServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String url = "/email.jsp";
        HttpSession session = request.getSession();
        String path = getServletContext().getRealPath("/WEB-INF/EmailList.txt");
        if ("add".equals(action)) {
            String email = request.getParameter("email");
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            User user = new User(firstName, lastName, email);
            if (email == null || firstName == null || lastName == null
                    || email.isBlank() || firstName.isBlank() || lastName.isBlank()) {
                request.setAttribute("message", "Vui lòng nhập đủ họ, tên và email.");
                request.setAttribute("formUser", user);
            } else {
                UserIO.addRecord(user, path);
                session.setAttribute("user", user);
                url = "/thanks.jsp";
            }
        }
        request.setAttribute("currentDate", new Date());
        ArrayList<User> users = UserIO.getUsers(path);
        session.setAttribute("users", users);
        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
