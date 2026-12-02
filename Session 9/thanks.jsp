<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="includes/header.html" %>
<h1>Cảm ơn bạn đã đăng ký!</h1>
<p>Thông tin bạn vừa nhập:</p>
<dl class="details">
    <dt>Email</dt><dd><c:out value="${sessionScope.user.email}" /></dd>
    <dt>Họ</dt><dd><c:out value="${sessionScope.user.lastName}" /></dd>
    <dt>Tên</dt><dd><c:out value="${sessionScope.user.firstName}" /></dd>
</dl>
<p>Ngày đăng ký: <c:out value="${requestScope.currentDate}" /></p>
<p>Email đầu tiên: <c:out value="${sessionScope.users[0].email}" /><br>
   Email thứ hai: <c:out value="${sessionScope.users[1].email}" /></p>
<p>Hỗ trợ khách hàng: <c:out value="${initParam.custServEmail}" /></p>
<form action="emailList" method="post">
    <input type="hidden" name="action" value="join">
    <input type="submit" value="Quay lại">
</form>

<%@ include file="includes/footer.html" %>
