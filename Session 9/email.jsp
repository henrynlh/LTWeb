<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="includes/header.html" %>
<h1>Đăng ký nhận tin</h1>
<c:if test="${not empty message}"><p class="message" role="alert"><c:out value="${message}" /></p></c:if>
<c:set var="form" value="${empty requestScope.formUser ? sessionScope.user : requestScope.formUser}" />
<form action="emailList" method="post" class="registration-form">
    <input type="hidden" name="action" value="add">
    <label for="lastName">Họ</label>
    <input type="text" id="lastName" name="lastName" value="<c:out value='${form.lastName}' />" required>
    <label for="firstName">Tên</label>
    <input type="text" id="firstName" name="firstName" value="<c:out value='${form.firstName}' />" required>
    <label for="email">Email</label>
    <input type="email" id="email" name="email" value="<c:out value='${form.email}' />" required>
    <input type="submit" value="Đăng ký nhận tin">
</form>
<p><a href="loadProducts">Về danh sách album</a></p>

<%@ include file="includes/footer.html" %>
