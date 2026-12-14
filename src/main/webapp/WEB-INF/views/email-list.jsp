<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <c:url var="stylesUrl" value="/styles/main.css" />
    <c:url var="emailListUrl" value="/emailList" />
    <c:url var="homeUrl" value="/index.jsp" />
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng ký nhận email</title>
    <link rel="stylesheet" href="${stylesUrl}">
</head>
<body>
    <h1>Đăng ký nhận email</h1>
    <p>Nhập thông tin để tham gia danh sách email.</p>

    <c:if test="${not empty message}">
        <p role="alert"><c:out value="${message}"/></p>
    </c:if>

    <form action="${emailListUrl}" method="post">
        <div class="form-row">
            <label for="email">Email</label>
            <input type="email" id="email" name="email"
                   value="<c:out value='${user.email}'/>" required>
        </div>
        <div class="form-row">
            <label for="firstName">Họ</label>
            <input type="text" id="firstName" name="firstName"
                   value="<c:out value='${user.firstName}'/>" required>
        </div>
        <div class="form-row">
            <label for="lastName">Tên</label>
            <input type="text" id="lastName" name="lastName"
                   value="<c:out value='${user.lastName}'/>" required>
        </div>
        <div class="submit-row">
            <button type="submit">Đăng ký</button>
        </div>
    </form>

    <p><a href="${homeUrl}">Quay lại trang khảo sát</a></p>
</body>
</html>
