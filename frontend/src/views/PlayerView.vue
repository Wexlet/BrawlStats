<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { apiRequest, formatDateTime, normalizeTag } from '../utils/api'
import ChartPanel from '../components/ChartPanel.vue'

const route = useRoute()
const tag = computed(() => normalizeTag(route.params.tag))
const player = ref(null)
const battles = ref([])
const error = ref('')
const loading = ref(false)
const trophyLabels = computed(() => trophyPoints.value.map(point => formatDateTime(point.time)))
const trophyValues = computed(() => trophyPoints.value.map(point => point.value))
const trophyPoints = computed(() => {
  if (!player.value) return []
  let current = player.value.trophies
  const points = []
  for (const battle of battles.value) {
    if (battle.trophyChange == null) continue
    points.push({ time: battle.battleTime, value: current })
    current -= battle.trophyChange
  }
  return points.reverse()
})
const dailyStats = computed(() => {
  const days = []
  for (let i = 13; i >= 0; i--) {
    const date = new Date()
    date.setHours(0, 0, 0, 0)
    date.setDate(date.getDate() - i)
    days.push(date)
  }
  const key = date => `${date.getFullYear()}-${date.getMonth()}-${date.getDate()}`
  const totals = new Map(days.map(date => [key(date), 0]))
  for (const battle of battles.value) {
    if (battle.trophyChange == null) continue
    const dateKey = key(new Date(battle.battleTime))
    if (totals.has(dateKey)) totals.set(dateKey, totals.get(dateKey) + battle.trophyChange)
  }
  return {
    labels: days.map(date => date.toLocaleDateString('ru-RU', { day: '2-digit', month: '2-digit' })),
    values: days.map(date => totals.get(key(date)))
  }
})
const dailyColors = computed(() => dailyStats.value.values.map(value => value >= 0 ? '#ddff33' : '#F5276C'))

async function refreshAll() {
  if (!tag.value || loading.value) return
  loading.value = true
  error.value = ''
  try {
    player.value = await apiRequest(`player?tag=${encodeURIComponent(tag.value)}`)
    try {
      const data = await apiRequest(`battles?tag=${encodeURIComponent(tag.value)}&limit=100`)
      battles.value = data.battles || []
    } catch {
      battles.value = []
    }
  } catch (err) {
    player.value = null
    error.value = err.message || 'Не удалось загрузить игрока'
  } finally {
    loading.value = false
  }
}

onMounted(refreshAll)
</script>

<template>
  <RouterLink class="back" to="/">← На главную</RouterLink>
  <div v-if="error" class="alert">{{ error }}</div>
  <p v-else-if="loading && !player" class="muted">Загрузка…</p>

  <template v-if="player">
    <div class="card player-header">
      <img class="avatar" :src="`https://cdn.brawlify.com/profile-icons/regular/${player.iconId}.png`" :alt="player.name" />
      <div class="player-header-info">
        <h1 class="player-title">{{ player.name }}</h1>
        <div class="muted">#{{ player.tag }} · {{ player.clubName || 'без клуба' }}</div>
      </div>
      <div class="player-actions">
        <button class="btn btn-ghost" :disabled="loading" @click="refreshAll">Обновить</button>
        <RouterLink class="btn" :to="`/winrate/${encodeURIComponent(tag)}`">Винрейт</RouterLink>
      </div>
    </div>

    <section class="grid" style="grid-template-columns: repeat(2, 1fr)">
      <div class="card stat"><span>Трофеи</span><b>{{ player.trophies }}</b></div>
      <div class="card stat"><span>Рекорд</span><b>{{ player.highestTrophies }}</b></div>
    </section>

    <section class="grid" style="grid-template-columns: repeat(2, minmax(0, 1fr))">
      <div class="card">
        <h2>Тренд трофеев</h2>
        <ChartPanel type="line" :labels="trophyLabels" :values="trophyValues" />
      </div>
      <div class="card">
        <h2>По дням</h2>
        <ChartPanel type="bar" :labels="dailyStats.labels" :values="dailyStats.values" :colors="dailyColors" />
      </div>
    </section>

    <section>
      <h2>История боёв</h2>
      <div class="card" style="padding: 0; overflow-x: auto">
        <table class="table">
          <thead><tr><th>Время</th><th>Режим</th><th>Карта</th><th>Итог</th><th>Трофеи</th><th>Боец</th></tr></thead>
          <tbody>
            <tr v-for="(battle, index) in battles.slice(0, 30)" :key="`${battle.battleTime}-${index}`">
              <td>{{ formatDateTime(battle.battleTime) }}</td>
              <td>{{ battle.mode || '—' }}</td><td>{{ battle.map || '—' }}</td>
              <td>{{ battle.result || '—' }}</td><td>{{ battle.trophyChange ?? '—' }}</td>
              <td>{{ battle.brawlerName || '—' }}</td>
            </tr>
            <tr v-if="battles.length === 0"><td colspan="6" class="muted">Боёв нет</td></tr>
          </tbody>
        </table>
      </div>
    </section>
  </template>
</template>
