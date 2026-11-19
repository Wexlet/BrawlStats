<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${not empty player ? player.name : 'Игрок'}"/> — BrawlStats</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.7/dist/chart.umd.min.js"></script>
</head>
<body>

<div class="topbar">
    <a href="${pageContext.request.contextPath}/index">Brawl<span>Stats</span></a>
</div>

<main class="container">
    <a class="back" href="${pageContext.request.contextPath}/index">← На главную</a>

    <c:if test="${not empty error}"><div class="alert">${error}</div></c:if>

    <c:if test="${not empty player}">
        <div class="card" style="display:flex;gap:16px;align-items:center;">
            <img class="avatar"
                 src="https://cdn.brawlify.com/profile-icons/regular/${player.iconId}.png"
                 alt="${player.name}">
            <div style="flex:1;">
                <h1 style="margin:0;">${player.name}</h1>
                <div class="muted">#${player.tag} · ${player.clubName != null ? player.clubName : 'без клуба'}</div>
            </div>
            <div style="display:flex; gap: 8px;">
                <form action="${pageContext.request.contextPath}/player/refresh" method="post" style="margin:0;">
                    <input type="hidden" name="tag" value="${player.tag}">
                    <button class="btn btn-ghost" title="Запросить свежие данные из Brawl API">Обновить</button>
                </form>
                <a class="btn" href="${pageContext.request.contextPath}/winrate?tag=${player.tag}">Винрейт</a>
            </div>
        </div>

        <section class="grid" style="grid-template-columns: repeat(2,1fr);">
            <div class="card stat"><span>Трофеи</span><b>${player.trophies}</b></div>
            <div class="card stat"><span>Рекорд</span><b>${player.highestTrophies}</b></div>
        </section>

        <section class="grid" style="grid-template-columns: 1fr 1fr;">
            <div class="card">
                <h2>Тренд трофеев</h2>
                <canvas id="trophy-chart" height="220"></canvas>
            </div>
            <div class="card">
                <h2>По дням</h2>
                <canvas id="daily-chart" height="220"></canvas>
            </div>
        </section>

        <section>
            <h2>История боёв</h2>
            <div class="card" style="padding:0;">
                <table class="table">
                    <thead><tr><th>Время</th><th>Режим</th><th>Карта</th><th>Итог</th><th>Трофеи</th><th>Боец</th></tr></thead>
                    <tbody id="battles-body"><tr><td colspan="6" class="muted">Загрузка…</td></tr></tbody>
                </table>
            </div>
        </section>

        <script>
            window.PLAYER_TAG = '${player.tag}';
            window.PLAYER_TROPHIES = ${player.trophies};
        </script>
        <script src="${pageContext.request.contextPath}/js/player-charts.js"></script>
    </c:if>
</main>

</body>
</html>