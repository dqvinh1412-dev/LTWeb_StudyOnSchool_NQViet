<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Join our email list</title>
    <link rel="stylesheet" href="<c:url value='/email.css' />">
</head>
<body>
<main>
    <h1>Join our email list</h1>
    <p>To join our email list, enter your name and email address below.</p>

    <c:if test="${not empty message}">
        <p class="message" role="alert"><c:out value="${message}" /></p>
    </c:if>

    <form class="join-form" action="<c:url value='/join-email' />" method="post">
        <label for="email">Email:</label>
        <input type="email" name="email" id="email" autocomplete="email" maxlength="254"
               value="<c:out value='${subscription.email}' />" required>

        <label for="firstName">First Name:</label>
        <input type="text" name="firstName" id="firstName" autocomplete="given-name" maxlength="100"
               value="<c:out value='${subscription.firstName}' />" required>

        <label for="lastName">Last Name:</label>
        <input type="text" name="lastName" id="lastName" autocomplete="family-name" maxlength="100"
               value="<c:out value='${subscription.lastName}' />" required>

        <button type="submit">Join Now</button>
    </form>

    <p class="gateway-link"><a href="<c:url value='/database-gateway' />">Database Gateway</a></p>
    <p><a href="<c:url value='/survey-form.jsp' />">Take the survey</a></p>
    <p><a href="<c:url value='/sqlGateway' />">SQL Gateway</a></p>
</main>
</body>
</html>
