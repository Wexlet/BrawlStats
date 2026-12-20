const playerTag = normalizeTag(new URLSearchParams(location.search).get('tag'));
const state = { types: new Set(), modes: new Set() };

function normalizeTag(raw) {
    if (!raw) return '';
    return raw.trim().toUpperCase().replace(/^#/, '');
}

async function loadOptions() {
    const res = await fetch('api/winrate/options?tag=' + encodeURIComponent(playerTag));
    if (!res.ok) return { types: [], modes: [] };
    return res.json();
}

function fillChips(containerId, rows, set) {
    const container = document.getElementById(containerId);
    if (!container) return;
    if (!rows.length) {
        container.innerHTML = '<span class="muted">Нет данных</span>';
        return;
    }
    container.innerHTML = rows.map(r =>
        `<button type="button" class="chip ${set.has(r.v) ? 'active' : ''}" data-v="${r.v}">${r.v} <small>${r.c}</small></button>`
    ).join('');
    container.addEventListener('click', (event) => {
        const btn = event.target.closest('.chip');
        if (!btn) return;
        const v = btn.dataset.v;
        if (set.has(v)) set.delete(v); else set.add(v);
        btn.classList.toggle('active', set.has(v));
    });
}

async function calc() {
    const btn = document.getElementById('calc-btn');
    const resultBox = document.getElementById('result');
    btn.disabled = true;
    const q = new URLSearchParams({ tag: playerTag, days: document.getElementById('days').value });
    if (state.types.size) q.set('types', [...state.types].join(','));
    if (state.modes.size) q.set('modes', [...state.modes].join(','));

    try {
        const res = await fetch('api/winrate?' + q.toString());
        const data = await res.json();
        renderResult(data);
    } catch (e) {
        resultBox.innerHTML = '<div class="alert">Ошибка запроса</div>';
    } finally {
        btn.disabled = false;
    }
}

function renderResult(r) {
    const box = document.getElementById('result');
    if (!r || r.total === 0) {
        box.innerHTML = '<div class="card"><p class="muted">Нет боёв под эти условия.</p></div>';
        return;
    }
    const rows = (list) => (list || []).map(x =>
        `<tr><td>${x.name}</td><td>${x.games}</td><td>${x.wins}</td><td>${x.winrate}%</td></tr>`
    ).join('');

    box.innerHTML = `
        <div class="card">
            <h2>${r.winrate}% винрейт</h2>
            <p class="muted">Боёв: ${r.total} · побед: <span class="up">${r.wins}</span> · поражений: <span class="down">${r.losses}</span></p>
        </div>
        <div class="card">
            <h2>По режимам</h2>
            <table class="table">
                <thead><tr><th>Режим</th><th>Боёв</th><th>Побед</th><th>Винрейт</th></tr></thead>
                <tbody>${rows(r.byMode) || '<tr><td colspan="4" class="muted">Нет данных</td></tr>'}</tbody>
            </table>
        </div>
        <div class="card">
            <h2>По бойцам</h2>
            <table class="table">
                <thead><tr><th>Боец</th><th>Боёв</th><th>Побед</th><th>Винрейт</th></tr></thead>
                <tbody>${rows(r.byBrawler) || '<tr><td colspan="4" class="muted">Нет данных</td></tr>'}</tbody>
            </table>
        </div>`;
}

async function init() {
    const errorBox = document.getElementById('page-error');
    if (!playerTag) {
        errorBox.textContent = 'Тег не указан';
        errorBox.hidden = false;
        return;
    }

    document.getElementById('back-link').href = 'player.html?tag=' + encodeURIComponent(playerTag);

    try {
        const opts = await loadOptions();
        fillChips('types-chips', opts.types || [], state.types);
        fillChips('modes-chips', opts.modes || [], state.modes);
    } catch (e) {
    }

    document.getElementById('calc-btn').addEventListener('click', calc);

    calc();
}

document.addEventListener('DOMContentLoaded', init);