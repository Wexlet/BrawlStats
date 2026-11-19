<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="mode" value="${not empty param.mode ? param.mode : (not empty requestScope.mode ? requestScope.mode : 'login')}"/>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Вход</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="topbar">
    <a class="logo" href="${pageContext.request.contextPath}/index">Brawl<span>Stats</span></a>
</header>
<main class="container">
    <div class="card auth-box">
        <div class="tabs">
            <a class="chip ${mode == 'login' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/auth?mode=login">Вход</a>
            <a class="chip ${mode == 'register' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/auth?mode=register">Регистрация</a>
        </div>
        <form action="${pageContext.request.contextPath}/auth" method="post">
            <input type="hidden" name="mode" value="${mode}">
            <label>Логин <input name="username" required minlength="3" maxlength="20"></label>
            <label>Пароль <input name="password" type="password" required minlength="3" maxlength="20"></label>
            <c:if test="${not empty error}">
                <div class="alert">${error}</div>
            </c:if>
            <button class="btn" type="submit">${mode == 'login' ? 'Войти' : 'Создать аккаунт'}</button>
        </form>
    </div>
</main>
</body>
</html>