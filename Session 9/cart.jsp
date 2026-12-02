<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="includes/header.html" %>
<h1>Giỏ hàng</h1>
<c:if test="${not empty message}">
    <p class="message" role="alert"><c:out value="${message}" /></p>
</c:if>
<c:choose>
    <c:when test="${empty sessionScope.cart.items}">
        <p>Giỏ hàng của bạn đang trống.</p>
    </c:when>
    <c:otherwise>
        <div class="table-scroll">
            <table>
                <thead>
                    <tr><th scope="col">Số lượng</th><th scope="col">Sản phẩm</th><th scope="col">Giá</th><th scope="col">Thành tiền</th><th scope="col">Thao tác</th></tr>
                </thead>
                <tbody>
                    <c:forEach var="item" items="${sessionScope.cart.items}">
                        <tr>
                            <td class="actions">
                                <form action="cart" method="post">
                                    <input type="hidden" name="action" value="update">
                                    <input type="hidden" name="productCode" value="<c:out value='${item.product.code}' />">
                                    <input type="number" name="quantity" value="${item.quantity}" min="0" max="999" aria-label="Số lượng" required>
                                    <input type="submit" value="Cập nhật">
                                </form>
                            </td>
                            <td><c:out value="${item.product.description}" /></td>
                            <td class="price"><c:out value="${item.product.priceCurrencyFormat}" /></td>
                            <td class="price"><c:out value="${item.totalCurrencyFormat}" /></td>
                            <td>
                                <c:url var="removeUrl" value="cart">
                                    <c:param name="action" value="update" />
                                    <c:param name="productCode" value="${item.product.code}" />
                                    <c:param name="quantity" value="0" />
                                </c:url>
                                <a href="<c:out value='${removeUrl}' />">Xóa</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="total">Tổng cộng: <c:out value="${sessionScope.cart.totalCurrencyFormat}" /></p>
        <form action="cart" method="post">
            <input type="hidden" name="action" value="checkout">
            <input type="submit" value="Xem lại giỏ hàng">
        </form>
    </c:otherwise>
</c:choose>
<p><a href="loadProducts">Tiếp tục mua sắm</a></p>

<%@ include file="includes/footer.html" %>
