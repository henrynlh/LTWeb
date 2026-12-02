<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="includes/header.html" %>
<h1>Danh sách album</h1>
<c:if test="${cookie.firstNameCookie.value != null}">
    <p>Chào mừng trở lại, <c:out value="${requestScope.welcomeName}" />!</p>
</c:if>
<c:if test="${cookie.userEmail.value != null}">
    <p>User Email: <c:out value="${cookie.userEmail.value}" /></p>
</c:if>
<div class="table-scroll">
    <table>
        <thead>
            <tr>
                <th scope="col">Album</th>
                <th scope="col" class="price">Giá</th>
                <th scope="col">Giỏ hàng</th>
                <th scope="col">Tải nhạc</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="product" items="${sessionScope.products}">
                <tr>
                    <td><c:out value="${product.description}" /></td>
                    <td class="price"><c:out value="${product.priceCurrencyFormat}" /></td>
                    <td class="actions">
                        <form action="cart" method="post">
                            <input type="hidden" name="action" value="add">
                            <input type="hidden" name="productCode" value="<c:out value='${product.code}' />">
                            <input type="submit" value="Thêm vào giỏ">
                        </form>
                    </td>
                    <td class="actions">
                        <c:url var="downloadUrl" value="download">
                            <c:param name="action" value="checkUser" />
                            <c:param name="productCode" value="${product.code}" />
                        </c:url>
                        <a href="<c:out value='${downloadUrl}' />">Tải nhạc</a>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="includes/footer.html" %>
