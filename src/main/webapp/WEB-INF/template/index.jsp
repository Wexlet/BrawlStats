<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>BrawlStats</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="topbar">
    <a href="${pageContext.request.contextPath}/index">Brawl<span>Stats</span></a>
    <nav>
        <c:choose>
            <c:when test="${loggedIn}">
                <span class="muted">${username}</span>
                <form action="${pageContext.request.contextPath}/logout" method="post">
                    <button class="btn btn-ghost">Выйти</button>
                </form>
            </c:when>
            <c:otherwise>
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/auth">Войти</a>
            </c:otherwise>
        </c:choose>
    </nav>
</div>

<main class="container">
    <section>
        <h1>Поиск игрока по тегу</h1>
        <form action="${pageContext.request.contextPath}/player" method="get">
            <div class="grid" style="grid-template-columns: 1fr auto;">
                <input class="input" name="tag" placeholder="#ТЕГ" required>
                <button class="btn">Найти</button>
            </div>
        </form>
    </section>

    <section>
        <h2>Недавно просмотренные</h2>
        <div class="grid">
            <c:choose>
                <c:when test="${empty recentPlayers}"><p class="muted">Пока пусто.</p></c:when>
                <c:otherwise>
                    <c:forEach items="${recentPlayers}" var="p">
                        <a class="card"
                           href="${pageContext.request.contextPath}/player?tag=${p.tag}"
                           style="display:flex;gap:12px;align-items:center;text-decoration:none;color:inherit;">
                            <img class="avatar"
                                 src="https://cdn.brawlify.com/profile-icons/regular/${p.iconId}.png"
                                 alt="${p.name}">
                            <div>
                                <div><b>${p.name}</b></div>
                                <div class="muted">#${p.tag}</div>
                                <c:if test="${not empty p.note}">
                                    <div class="muted" style="font-style:italic;">${p.note}</div>
                                </c:if>
                            </div>
                        </a>

                        <c:if test="${loggedIn}">
                            <form action="${pageContext.request.contextPath}/note" method="post">
                                <input type="hidden" name="tag" value="${p.tag}">
                                <input class="input" name="note"
                                       value="${p.note != null ? p.note : ''}"
                                       placeholder="Заметка" maxlength="200">
                                <button class="btn btn-ghost">Сохранить</button>
                            </form>
                            <form action="${pageContext.request.contextPath}/delete-player" method="post">
                                <input type="hidden" name="tag" value="${p.tag}">
                                <button class="btn" title="Удалить из отслеживаемых">Удалить</button>
                            </form>
                        </c:if>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</main>

</body>
</html>