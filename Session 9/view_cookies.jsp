<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="includes/header.html" %>
<h1>Cookie của ứng dụng</h1>
<table>
    <thead><tr><th scope="col">Tên</th><th scope="col">Giá trị</th></tr></thead>
    <tbody>
        <c:forEach var="entry" items="${cookie}">
            <tr><td><c:out value="${entry.value.name}" /></td><td><c:out value="${entry.value.value}" /></td></tr>
        </c:forEach>
    </tbody>
</table>
<p><a href="download?action=deleteCookies">Xóa tất cả cookie lưu lâu dài</a></p>

<%@ include file="includes/footer.html" %>
