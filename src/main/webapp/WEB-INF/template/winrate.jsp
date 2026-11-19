<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Винрейт — BrawlStats</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="topbar">
    <a href="${pageContext.request.contextPath}/index">Brawl<span>Stats</span></a>
</div>

<main class="container">
    <a class="back" href="${pageContext.request.contextPath}/player?tag=${tag}">← К игроку</a>
    <h1>Винрейт: ${playerName}</h1>

    <c:if test="${not empty error}"><div class="alert">${error}</div></c:if>

    <div class="card">
        <p class="muted">Тип боя</p>
        <div class="grid" id="types-chips" style="grid-template-columns: repeat(auto-fill, minmax(120px,1fr));"></div>

        <p class="muted" style="margin-top:12px;">Режим</p>
        <div class="grid" id="modes-chips" style="grid-template-columns: repeat(auto-fill, minmax(120px,1fr));"></div>

        <p class="muted" style="margin-top:12px;">Период</p>
        <select class="input" id="days">
            <option value="0">Всё время</option>
            <option value="1">24 часа</option>
            <option value="7">7 дней</option>
            <option value="30">30 дней</option>
        </select>

        <button class="btn" id="calc-btn" style="margin-top:12px;">Посчитать</button>
    </div>

    <div id="result"></div>
</main>

<script>window.PLAYER_TAG = '${tag}';</script>
<script src="${pageContext.request.contextPath}/js/winrate-page.js"></script>

</body>
</html>