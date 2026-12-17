<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>JPQL Gateway</title>
    <link rel="stylesheet" href="<c:url value='/gateway-query.css' />">
</head>
<body>
<main class="query-gateway">
    <h1>JPQL Gateway</h1>
    <p>Thử truy vấn JPQL trên dữ liệu subscriber mẫu. Gateway chỉ nhận SELECT giới hạn.</p>

    <form class="query-form" action="<c:url value='/database-gateway' />" method="post">
        <label for="statement">JPQL:</label>
        <textarea id="statement" name="statement" maxlength="1000" required><c:out value="${statement}" /></textarea>
        <button type="submit">Chạy truy vấn</button>
    </form>

    <c:if test="${not empty message}">
        <p role="alert"><c:out value="${message}" /></p>
    </c:if>
    <c:if test="${querySucceeded}">
        <p role="status">Truy vấn thành công.</p>
        <c:choose>
            <c:when test="${empty rows}">
                <p>Không có subscriber khớp truy vấn.</p>
            </c:when>
            <c:otherwise>
                <div class="table-scroll">
                <table class="query-results">
                    <thead><tr><th>Email</th><th>Họ</th><th>Tên</th></tr></thead>
                    <tbody>
                    <c:forEach var="subscriber" items="${rows}">
                        <tr>
                            <td><c:out value="${subscriber.email}" /></td>
                            <td><c:out value="${subscriber.firstName}" /></td>
                            <td><c:out value="${subscriber.lastName}" /></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
                </div>
            </c:otherwise>
        </c:choose>
    </c:if>

    <p>
        <a href="<c:url value='/' />">Về danh sách email</a>
        <c:if test="${authenticated}">
            <a href="<c:url value='/database-gateway/manage' />">Quản lý subscriber</a>
        </c:if>
    </p>
</main>
</body>
</html>
