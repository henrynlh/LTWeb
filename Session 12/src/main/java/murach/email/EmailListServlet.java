package murach.email;

import java.io.*;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

import murach.business.User;
import murach.data.UserDB;
import murach.util.MailUtil;

public class EmailListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        getServletContext().getRequestDispatcher("/email.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String url = "/email.jsp";

        // get current action
        String action = request.getParameter("action");
        if (action == null) {
            action = "join";  // default action
        }

        // perform action and set URL to appropriate page
        if (action.equals("join")) {
            url = "/email.jsp";    // the "join" page
        }
        else if (action.equals("add")) {
            // get parameters from the request
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");

            // store data in User object
            User user = new User(firstName, lastName, email);

            // validate the parameters
            String message;
            if (email == null || email.isBlank() || firstName == null || firstName.isBlank()
                    || lastName == null || lastName.isBlank()
                    || email.length() > 50 || firstName.length() > 50 || lastName.length() > 50) {
                message = "Please enter all fields (maximum 50 characters each).";
                url = "/email.jsp";
            } else if (!isEmailAddress(email)) {
                message = "Please enter a valid email address.";
                url = "/email.jsp";
            } else if (UserDB.insert(user) == 0) {
                message = "This email address already exists.\n" +
                          "Please enter another email address.";
                url = "/email.jsp";
            }
            else {
                message = "";
                // Send a welcome email after saving the new user.
                String subject = "Welcome to our email list";
                String body = "Dear " + firstName + ",\n\n"
                        + "Thanks for joining our email list. We'll keep you updated "
                        + "on new products and promotions.\n\n"
                        + "Have a great day!\n\n"
                        + "The Email List Team";

                try {
                    MailUtil.sendMail(email, subject, body, false);
                    request.setAttribute("mailMessage", "The welcome email was sent.");
                } catch (MessagingException e) {
                    log("Unable to send welcome email: " + e.getClass().getSimpleName());
                    request.setAttribute("mailMessage",
                            "Your registration was saved, but the welcome email could not be sent.");
                }
                url = "/thanks.jsp";
            }
            request.setAttribute("user", user);
            request.setAttribute("message", message);
        }
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    private boolean isEmailAddress(String email) {
        try {
            InternetAddress address = new InternetAddress(email, true);
            address.validate();
            return !address.isGroup() && email.equals(address.getAddress());
        } catch (AddressException e) {
            return false;
        }
    }
}
