<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="includes/header.html" %>


<h1>Tải nhạc</h1>

<h2><c:out value='${sessionScope.product.description}'/></h2>

<table>
<tr>
    <th>Song title</th>
    <th>Audio Format</th>
</tr>
<tr>
    <td>You Are a Star</td>
    <td><a href="${pageContext.request.contextPath}/sound/<c:out value='${sessionScope.product.code}'/>/star.mp3">MP3</a></td>
</tr>
<tr>
    <td>Don't Make No Difference</td>
    <td><a href="${pageContext.request.contextPath}/sound/<c:out value='${sessionScope.product.code}'/>/no_difference.mp3">MP3</a></td>
</tr>
</table>

<p><a href="loadProducts">Về danh sách album</a></p>

<p><a href="download?action=viewCookies">View All Cookies</a></p>


<%@ include file="includes/footer.html" %>
