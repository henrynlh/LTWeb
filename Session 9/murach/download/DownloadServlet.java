package murach.download;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import murach.business.*;
import murach.data.*;
import murach.util.CookieUtil;

public class DownloadServlet extends HttpServlet {
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String url = "/view_cookies.jsp";
        if ("checkUser".equals(action)) {
            url = checkUser(request, response);
        } else if ("deleteCookies".equals(action)) {
            url = deleteCookies(request, response);
        } else if (!"viewCookies".equals(action)) {
            url = "/loadProducts";
        }
        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String url = "/loadProducts";
        if ("registerUser".equals(action)) {
            url = registerUser(request, response);
        }
        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    private String checkUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String productCode = request.getParameter("productCode");
        if (productCode == null) {
            return "/loadProducts";
        }
        String productPath = getServletContext().getRealPath("/WEB-INF/products.txt");
        Product product = ProductIO.getProduct(productCode, productPath);
        if (product == null) {
            response.sendError(404, "Unknown album");
            return "/loadProducts";
        }
        HttpSession session = request.getSession();
        session.setAttribute("product", product);
        User user = (User) session.getAttribute("user");
        if (user == null) {
            String email = CookieUtil.getCookieValue(request.getCookies(), "userEmail");
            if (!email.isEmpty()) {
                String path = getServletContext().getRealPath("/WEB-INF/EmailList.txt");
                user = UserIO.getUser(email, path);
                if (user != null && !user.getEmail().isEmpty()) {
                    session.setAttribute("user", user);
                } else {
                    user = null;
                }
            }
        }
        if (user == null) {
            return "/register.jsp";
        }
        return "/" + product.getCode() + "_download.jsp";
    }

    private String registerUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        Product product = (Product) session.getAttribute("product");
        if (product == null) {
            return "/loadProducts";
        }
        String email = request.getParameter("email");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        User user = new User(firstName, lastName, email);
        if (email == null || firstName == null || lastName == null
                || email.isBlank() || firstName.isBlank() || lastName.isBlank()) {
            request.setAttribute("message", "Vui lòng nhập đủ họ, tên và email.");
            request.setAttribute("formUser", user);
            return "/register.jsp";
        }
        String path = getServletContext().getRealPath("/WEB-INF/EmailList.txt");
        UserIO.addRecord(user, path);
        session.setAttribute("user", user);
        Cookie emailCookie = new Cookie("userEmail", email);
        emailCookie.setMaxAge(60 * 60 * 24 * 365 * 3);
        emailCookie.setPath(getCookiePath(request));
        emailCookie.setHttpOnly(true);
        response.addCookie(emailCookie);
        Cookie nameCookie = new Cookie("firstNameCookie", URLEncoder.encode(firstName, StandardCharsets.UTF_8));
        nameCookie.setMaxAge(60 * 60 * 24 * 365 * 3);
        nameCookie.setPath(getCookiePath(request));
        nameCookie.setHttpOnly(true);
        response.addCookie(nameCookie);
        return "/" + product.getCode() + "_download.jsp";
    }

    private String deleteCookies(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("userEmail") || cookie.getName().equals("firstNameCookie")) {
                    cookie.setMaxAge(0);
                    cookie.setPath(getCookiePath(request));
                    response.addCookie(cookie);
                }
            }
        }
        return "/delete_cookies.jsp";
    }

    private String getCookiePath(HttpServletRequest request) {
        String path = request.getContextPath();
        if (path.isEmpty()) {
            return "/";
        }
        return path;
    }
}
