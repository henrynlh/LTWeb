package murach.cart;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import murach.business.*;
import murach.data.ProductIO;

public class CartServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
        }
        String action = request.getParameter("action");
        if (action == null) {
            action = "view";
        }
        String url = "/cart.jsp";
        if (action.equals("add") || action.equals("update")) {
            String productCode = request.getParameter("productCode");
            if (productCode == null) {
                response.sendError(400, "Missing product code");
                return;
            }
            String path = getServletContext().getRealPath("/WEB-INF/products.txt");
            Product product = ProductIO.getProduct(productCode, path);
            if (product == null) {
                response.sendError(400, "Unknown product code");
                return;
            }
            int quantity = 1;
            if (action.equals("update")) {
                try {
                    quantity = Integer.parseInt(request.getParameter("quantity"));
                    if (quantity < 0 || quantity > 999) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException e) {
                    request.setAttribute("message", "Số lượng phải là số nguyên từ 0 đến 999.");
                    getServletContext().getRequestDispatcher(url).forward(request, response);
                    return;
                }
            } else {
                for (LineItem item : cart.getItems()) {
                    if (item.getProduct().getCode().equals(productCode)) {
                        quantity = item.getQuantity() + 1;
                    }
                }
                if (quantity > 999) {
                    request.setAttribute("message", "Số lượng tối đa là 999.");
                    getServletContext().getRequestDispatcher(url).forward(request, response);
                    return;
                }
            }
            LineItem item = new LineItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            if (quantity == 0) {
                cart.removeItem(item);
            } else {
                cart.addItem(item);
            }
        } else if (action.equals("checkout")) {
            url = "/checkout.jsp";
        }
        session.setAttribute("cart", cart);
        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
