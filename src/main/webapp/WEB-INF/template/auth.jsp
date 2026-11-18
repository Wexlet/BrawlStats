<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String mode = (String) request.getAttribute("mode");
    if (mode == null) mode = "login";
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="ru">
<head><meta charset="UTF-8"><title>Вход</title>
    <link href="https://fonts.googleapis.com/css2?family=Lilita+One&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/style.css"></head>
<body>
<header class="topbar"><a class="logo" href="index">Brawl<span>Stats</span></a></header>
<main class="container">
    <div class="card auth-box">
        <div class="tabs">
            <a class="chip <%= "login".equals(mode)?"active":"" %>" href="auth?mode=login">Вход</a>
            <a class="chip <%= "register".equals(mode)?"active":"" %>" href="auth?mode=register">Регистрация</a>
        </div>
        <form action="api/auth/<%= mode %>" method="post" id="auth-form">
            <label>Логин <input name="username" required minlength="3" maxlength="20"></label>
            <label>Пароль <input name="password" type="password" required minlength="6"></label>
            <% if (error != null) { %><div class="alert"><%= error %></div><% } %>
            <button class="btn" type="submit"><%= "login".equals(mode)?"Войти":"Создать аккаунт" %></button>
        </form>
    </div>
</main>
<script src="js/auth-page.js"></script>
</body>
</html>