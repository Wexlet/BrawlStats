const tag = window.PLAYER_TAG;
const state = { types: new Set(), modes: new Set() };

async function init() {
    try {
        const res = await fetch('api/winrate/options?tag=' + encodeURIComponent(tag));
        const opts = await res.json();
        fillChips('types-chips', opts.types || [], state.types);
        fillChips('modes-chips', opts.modes || [], state.modes);
    } catch (e) {  }

    document.getElementById('calc-btn').addEventListener('click', calc);
    calc();
}

function fillChips(containerId, rows, set) {
    const box = document.getElementById(containerId);
    if (!box) return;
    if (!rows.length) { box.innerHTML = '<span class="muted">Нет данных</span>'; return; }
    box.innerHTML = rows.map(r =>
        `<button type="button" class="chip" data-v="${r.v}">${r.v} <small>${r.c}</small></button>`).join('');
    box.addEventListener('click', e => {
        const btn = e.target.closest('.chip');
        if (!btn) return;
        const v = btn.dataset.v;
        if (set.has(v)) set.delete(v); else set.add(v);
        btn.classList.toggle('active', set.has(v));
    });
}

async function calc() {
    const btn = document.getElementById('calc-btn');
    btn.disabled = true;
    const q = new URLSearchParams({ tag, days: document.getElementById('days').value });
    if (state.types.size) q.set('types', [...state.types].join(','));
    if (state.modes.size) q.set('modes', [...state.modes].join(','));
    try {
        const res = await fetch('api/winrate?' + q.toString());
        const data = await res.json();
        renderResult(data);
    } catch (e) {
        document.getElementById('result').innerHTML = '<div class="alert">Ошибка запроса</div>';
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
        `<tr><td>${x.name}</td><td>${x.games}</td><td>${x.wins}</td><td>${x.winrate}%</td></tr>`).join('');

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

init();