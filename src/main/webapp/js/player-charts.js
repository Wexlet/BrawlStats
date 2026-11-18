const tag = window.PLAYER_TAG;
const playerTrophies = window.PLAYER_TROPHIES;
let battles = [];
let trophyChart = null, dailyChart = null;
const chartColors = { grid: 'rgba(255,255,255,.08)', tick: '#a9a2d6' };

async function loadBattles() {
    try {
        const res = await fetch('api/battles?tag=' + encodeURIComponent(tag) + '&limit=1000');
        const data = await res.json();
        battles = data.battles || [];
    } catch (e) {
        battles = [];
    }
    renderTable();
    renderCharts();
}

function trophySeries() {
    const pts = [];
    let current = playerTrophies;
    for (const b of battles) {
        if (b.trophyChange == null) continue;
        pts.push({ t: new Date(b.battleTime), v: current });
        current -= b.trophyChange;
    }
    return pts.reverse();
}

function fmtDateTime(iso) {
    return new Date(iso).toLocaleString('ru-RU', { day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' });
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
                datasets: [{ data: pts.map(p => p.v), borderColor: '#ffc933', fill: true, tension: .25, borderWidth: 3 }]
            },
            options: {
                responsive: true, maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    x: { ticks: { color: chartColors.tick } },
                    y: { ticks: { color: chartColors.tick }, grid: { color: chartColors.grid } }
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
                datasets: [{ data: values, backgroundColor: values.map(v => v >= 0 ? '#6b8e6b' : '#c27878') }]
            },
            options: {
                responsive: true, maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    x: { ticks: { color: chartColors.tick, maxTicksLimit: 7 }, grid: { display: false } },
                    y: { ticks: { color: chartColors.tick }, grid: { color: chartColors.grid } }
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

loadBattles();