<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SQL Gateway</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
    <style>
        textarea { display: block; width: min(100%, 52rem); min-height: 10rem; }
        .sql-results { border-collapse: collapse; margin-top: 1rem; }
        .sql-results th, .sql-results td { border: 1px solid #888; padding: 0.4rem; }
        .sql-results th { background: #eee; }
    </style>
</head>
<body>
    <h1>SQL Gateway</h1>
    <p>Chỉ dùng với database học tập riêng. Câu lệnh có thể thay đổi dữ liệu.</p>

    <c:if test="${gatewayAvailable}">
        <form action="${pageContext.request.contextPath}/sqlGateway" method="post">
            <label for="gatewayToken">Token truy cập</label>
            <input type="password" id="gatewayToken" name="gatewayToken"
                   autocomplete="off" required>
            <label for="sqlStatement">Câu SQL:</label>
            <textarea id="sqlStatement" name="sqlStatement" required><c:out value="${sqlStatement}"/></textarea>
            <button type="submit">Chạy câu SQL</button>
        </form>
    </c:if>

    <c:if test="${not empty message}">
        <p role="status"><c:out value="${message}"/></p>
    </c:if>
    <c:if test="${not empty resultTable}">
        <c:out value="${resultTable}" escapeXml="false"/>
    </c:if>

    <p><a href="${pageContext.request.contextPath}/index.jsp">Quay lại trang khảo sát</a></p>
</body>
</html>
