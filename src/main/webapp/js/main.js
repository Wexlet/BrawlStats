const RECENT_KEY = 'brawlstats.recentTags';
const RECENT_LIMIT = 12;

const searchForm = document.getElementById('search-form');
const tagInput = document.getElementById('tag-input');
const searchError = document.getElementById('search-error');
const recentList = document.getElementById('recent-list');

function normalizeTag(raw) {
    if (!raw) return '';
    let t = raw.trim().toUpperCase().replace(/^#/, '');
    return t;
}

function readRecent() {
    try {
        const parsed = JSON.parse(localStorage.getItem(RECENT_KEY));
        return Array.isArray(parsed) ? parsed : [];
    } catch (e) {
        return [];
    }
}

function writeRecent(players) {
    localStorage.setItem(RECENT_KEY, JSON.stringify(players));
}

function rememberPlayer(player) {
    const list = readRecent().filter(p => p.tag !== player.tag);
    list.unshift({
        tag: player.tag,
        name: player.name,
        iconId: player.iconId
    });
    writeRecent(list.slice(0, RECENT_LIMIT));
}

function renderRecent() {
    const players = readRecent();
    if (players.length === 0) {
        recentList.innerHTML = '<p class="muted">Пока пусто.</p>';
        return;
    }

    recentList.innerHTML = players.map(p => `
        <a class="card player-card" href="player.html?tag=${p.tag}" style="text-decoration: none; color: inherit; display: flex; align-items: center; gap: 16px; padding: 12px;">
            <img class="avatar"
                 src="https://cdn.brawlify.com/profile-icons/regular/${p.iconId}.png"
            <div style="display: flex; flex-direction: column; gap: 4px;">
                <b style="color: var(--text); font-size: 1.1em;">${p.name || 'Игрок'}</b>
                <div class="muted" style="font-size: 0.9em;">#${p.tag}</div>
            </div>
        </a>
    `).join('');
}

async function openPlayer(tag) {
    searchError.hidden = true;
    try {
        const res = await fetch('api/player?tag=' + encodeURIComponent(tag));
        if (!res.ok) {
            const body = await res.json().catch(() => null);
            throw new Error(body?.error?.message || 'Игрок не найден');
        }
        const player = await res.json();
        rememberPlayer(player);
        window.location.href = 'player.html?tag=' + encodeURIComponent(tag);
    } catch (e) {
        searchError.textContent = e.message || 'Не удалось открыть игрока';
        searchError.hidden = false;
    }
}

searchForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const tag = normalizeTag(tagInput.value);
    if (!tag) return;
    openPlayer(tag);
});

document.addEventListener('DOMContentLoaded', renderRecent);