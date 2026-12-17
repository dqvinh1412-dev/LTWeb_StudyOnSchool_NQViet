<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="welcomeEmailSent" value="${sessionScope.emailListEmailSent}" />
<c:set var="welcomeEmailWarning" value="${sessionScope.emailListEmailWarning}" />
<c:remove var="emailListEmailSent" scope="session" />
<c:remove var="emailListEmailWarning" scope="session" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thanks for joining</title>
    <link rel="stylesheet" href="<c:url value='/email.css' />">
</head>
<body>
<main>
    <h1>Thanks for joining our email list</h1>
    <p>Your subscription has been saved.</p>
    <c:if test="${welcomeEmailSent}">
        <p>A welcome email has been sent.</p>
    </c:if>
    <c:if test="${not empty welcomeEmailWarning}">
        <p class="message" role="alert"><c:out value="${welcomeEmailWarning}" /></p>
    </c:if>
    <p><a href="<c:url value='/' />">Return to the email list</a></p>
</main>
</body>
</html>
