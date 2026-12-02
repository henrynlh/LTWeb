package murach.cart;

import java.io.IOException;
import java.util.ArrayList;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import murach.business.Product;
import murach.data.ProductIO;
import murach.util.CookieUtil;

public class ProductsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = getServletContext().getRealPath("/WEB-INF/products.txt");
        ArrayList<Product> products = ProductIO.getProducts(path);
        request.getSession().setAttribute("products", products);
        String firstName = CookieUtil.getCookieValue(request.getCookies(), "firstNameCookie");
        request.setAttribute("welcomeName", firstName);
        getServletContext().getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
