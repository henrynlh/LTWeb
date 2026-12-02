<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="includes/header.html" %>
<h1>Xem lại giỏ hàng</h1>
<c:choose>
    <c:when test="${empty sessionScope.cart.items}"><p>Giỏ hàng đang trống.</p></c:when>
    <c:otherwise>
        <table>
            <thead><tr><th scope="col">Album</th><th scope="col">Số lượng</th><th scope="col">Thành tiền</th></tr></thead>
            <tbody>
                <c:forEach var="item" items="${sessionScope.cart.items}">
                    <tr><td><c:out value="${item.product.description}" /></td><td><c:out value="${item.quantity}" /></td><td><c:out value="${item.totalCurrencyFormat}" /></td></tr>
                </c:forEach>
            </tbody>
        </table>
        <p class="total">Tổng cộng: <c:out value="${sessionScope.cart.totalCurrencyFormat}" /></p>
        <p>Bài thực hành chỉ hiển thị giỏ hàng, chưa xử lý đặt hàng hoặc thanh toán.</p>
    </c:otherwise>
</c:choose>
<p><a href="cart">Quay lại giỏ hàng</a></p>

<%@ include file="includes/footer.html" %>
