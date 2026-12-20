const playerTag = normalizeTag(new URLSearchParams(location.search).get('tag'));

const rootStyles = getComputedStyle(document.documentElement);
const chartColors = {
    accent: rootStyles.getPropertyValue('--accent').trim(),
    grid: 'rgba(255,255,255,.08)',
    text: rootStyles.getPropertyValue('--text').trim()
};

let battles = [];
let playerTrophies = 0;
let trophyChart = null;
let dailyChart = null;

function normalizeTag(raw) {
    if (!raw) return '';
    return raw.trim().toUpperCase().replace(/^#/, '');
}

function fmtDateTime(time) {
    return new Date(time).toLocaleString('ru-RU', {
        day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit'
    });
}

async function loadPlayer() {
    const res = await fetch('api/player?tag=' + encodeURIComponent(playerTag));
    if (!res.ok) {
        const body = await res.json().catch(() => null);
        throw new Error(body?.error?.message || 'Игрок не найден');
    }
    return res.json();
}

async function loadBattles() {
    try {
        const res = await fetch('api/battles?tag=' + encodeURIComponent(playerTag) + '&limit=100');
        const data = await res.json();
        battles = data.battles || [];
    } catch (e) {
        battles = [];
    }
}

function renderPlayer(player) {
    document.getElementById('player-avatar').src =
        `https://cdn.brawlify.com/profile-icons/regular/${player.iconId}.png`;
    document.getElementById('player-avatar').alt = player.name;
    document.getElementById('player-name').textContent = player.name;
    document.getElementById('player-meta').textContent =
        `#${player.tag} · ${player.clubName || 'без клуба'}`;
    document.getElementById('player-trophies').textContent = player.trophies;
    document.getElementById('player-highest').textContent = player.highestTrophies;
    document.getElementById('winrate-link').href =
        'winrate.html?tag=' + encodeURIComponent(playerTag);
}

function trophySeries() {
    const dots = [];
    let current = playerTrophies;
    for (const b of battles) {
        if (b.trophyChange == null) continue;
        dots.push({ t: b.battleTime, v: current });
        current -= b.trophyChange;
    }
    return dots.reverse();
}

function renderCharts() {
    const trophyEl = document.getElementById('trophy-chart');
    const dailyEl = document.getElementById('daily-chart');

    if (trophyEl) {
        const pts = trophySeries();
        if (trophyChart) trophyChart.destroy();
        trophyChart = new Chart(trophyEl, {
            type: 'line',
            data: {
                labels: pts.map(p => fmtDateTime(p.t)),
                datasets: [{
                    data: pts.map(p => p.v),
                    borderColor: chartColors.accent,
                    fill: true,
                    tension: .25,
                    borderWidth: 3,
                    pointRadius: 0,
                    pointHoverRadius: 5,
                }]
            },
            options: {
                responsive: true, maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    x: { ticks: { color: chartColors.text } },
                    y: { ticks: { color: chartColors.text }, grid: { color: chartColors.grid } }
                }
            }
        });
    }

    if (dailyEl) {
        const days = [];
        for (let i = 13; i >= 0; i--) {
            const d = new Date();
            d.setHours(0, 0, 0, 0);
            d.setDate(d.getDate() - i);
            days.push(d);
        }
        const key = d => d.getFullYear() + '-' + d.getMonth() + '-' + d.getDate();
        const sums = new Map(days.map(d => [key(d), 0]));
        for (const b of battles) {
            if (b.trophyChange == null) continue;
            const k = key(new Date(b.battleTime));
            if (sums.has(k)) sums.set(k, sums.get(k) + b.trophyChange);
        }
        const values = days.map(d => sums.get(key(d)));
        if (dailyChart) dailyChart.destroy();
        dailyChart = new Chart(dailyEl, {
            type: 'bar',
            data: {
                labels: days.map(d => d.toLocaleDateString('ru-RU', { day: '2-digit', month: '2-digit' })),
                datasets: [{ data: values, backgroundColor: values.map(v => v >= 0 ? chartColors.accent : '#F5276C') }]
            },
            options: {
                responsive: true, maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    x: { ticks: { color: chartColors.text, maxTicksLimit: 7 }, grid: { display: false } },
                    y: { ticks: { color: chartColors.text }, grid: { color: chartColors.grid } }
                }
            }
        });
    }
}

function renderTable() {
    const body = document.getElementById('battles-body');
    if (!body) return;
    if (battles.length === 0) {
        body.innerHTML = '<tr><td colspan="6" class="muted">Боёв нет</td></tr>';
        return;
    }
    body.innerHTML = battles.slice(0, 30).map(b => `
        <tr>
            <td>${fmtDateTime(b.battleTime)}</td>
            <td>${b.mode || '—'}</td>
            <td>${b.map || '—'}</td>
            <td>${b.result || '—'}</td>
            <td>${b.trophyChange ?? '—'}</td>
            <td>${b.brawlerName || '—'}</td>
        </tr>`).join('');
}

async function refreshAll() {
    const errorBox = document.getElementById('page-error');
    const content = document.getElementById('player-content');
    errorBox.hidden = true;
    content.hidden = true;

    if (!playerTag) {
        errorBox.textContent = 'Тег не указан';
        errorBox.hidden = false;
        return;
    }

    try {
        const player = await loadPlayer();
        playerTrophies = player.trophies;
        renderPlayer(player);
        content.hidden = false;

        await loadBattles();
        renderTable();
        renderCharts();
    } catch (e) {
        errorBox.textContent = e.message || 'Не удалось загрузить игрока';
        errorBox.hidden = false;
    }
}

document.getElementById('refresh-btn').addEventListener('click', refreshAll);
document.addEventListener('DOMContentLoaded', refreshAll);