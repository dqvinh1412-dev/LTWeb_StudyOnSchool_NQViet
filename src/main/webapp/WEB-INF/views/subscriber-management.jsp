<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý subscriber</title>
    <link rel="stylesheet" href="<c:url value='/email.css' />">
</head>
<body>
<main class="gateway">
    <h1>Quản lý subscriber</h1>
    <c:if test="${not empty message}">
        <p role="alert"><c:out value="${message}" /></p>
    </c:if>

    <c:choose>
        <c:when test="${not managementEnabled}">
            <p>Chức năng quản lý đang tắt. Hãy cấu hình biến môi trường GATEWAY_PASSWORD.</p>
        </c:when>
        <c:when test="${not sessionScope.gatewayAuthenticated}">
            <form action="<c:url value='/database-gateway/manage' />" method="post">
                <input type="hidden" name="action" value="login">
                <label for="password">Mật khẩu quản lý</label>
                <input type="password" id="password" name="password"
                       autocomplete="current-password" required>
                <button type="submit">Đăng nhập</button>
            </form>
        </c:when>
        <c:otherwise>
            <c:choose>
                <c:when test="${not empty subscribers}">
                    <div class="table-scroll">
                        <table class="management-table">
                            <thead>
                            <tr><th>Email</th><th>Họ</th><th>Tên</th><th>Thao tác</th></tr>
                            </thead>
                            <tbody>
                            <c:forEach var="subscriber" items="${subscribers}" varStatus="loop">
                                <c:set var="updateForm" value="subscriber-${subscriber.userId}" />
                                <tr>
                                    <td>
                                        <form id="${updateForm}" action="<c:url value='/database-gateway/manage' />" method="post">
                                            <input type="hidden" name="token" value="${sessionScope.gatewayToken}">
                                            <input type="hidden" name="userId" value="${subscriber.userId}">
                                        </form>
                                        <input form="${updateForm}" type="email" name="email" maxlength="254"
                                               aria-label="Subscriber ${subscriber.userId} email"
                                               value="<c:out value='${subscriber.email}' />" required></td>
                                    <td><input form="${updateForm}" type="text" name="firstName" maxlength="100"
                                               aria-label="Subscriber ${subscriber.userId} first name"
                                               value="<c:out value='${subscriber.firstName}' />" required></td>
                                    <td><input form="${updateForm}" type="text" name="lastName" maxlength="100"
                                               aria-label="Subscriber ${subscriber.userId} last name"
                                               value="<c:out value='${subscriber.lastName}' />" required></td>
                                    <td class="actions">
                                        <button form="${updateForm}" type="submit" name="action" value="update">Lưu</button>
                                        <button form="${updateForm}" type="submit" name="action" value="delete"
                                                formnovalidate>Xóa</button>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:when>
                <c:when test="${empty message}">
                    <p>Chưa có subscriber nào.</p>
                </c:when>
            </c:choose>
            <form action="<c:url value='/database-gateway/manage' />" method="post">
                <input type="hidden" name="token" value="${sessionScope.gatewayToken}">
                <button type="submit" name="action" value="logout">Đăng xuất</button>
            </form>
        </c:otherwise>
    </c:choose>

    <p><a href="<c:url value='/database-gateway' />">Về JPQL Gateway</a></p>
</main>
</body>
</html>
