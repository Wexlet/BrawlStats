<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiRequest, normalizeTag } from '../utils/api'
import PlayerCard from '../components/PlayerCard.vue'

const router = useRouter()
const RECENT_KEY = 'brawlstats.recentTags'
const tagInput = ref('')
const error = ref('')
const loading = ref(false)
const recentPlayers = ref(readRecent())
const hasRecentPlayers = computed(() => recentPlayers.value.length > 0)

function readRecent() {
  try {
    const saved = JSON.parse(localStorage.getItem(RECENT_KEY))
    return Array.isArray(saved) ? saved : []
  } catch {
    return []
  }
}

function rememberPlayer(player) {
  const players = recentPlayers.value.filter(item => item.tag !== player.tag)
  players.unshift({ tag: player.tag, name: player.name, iconId: player.iconId })
  recentPlayers.value = players.slice(0, 12)
  localStorage.setItem(RECENT_KEY, JSON.stringify(recentPlayers.value))
}

async function searchPlayer() {
  const tag = normalizeTag(tagInput.value)
  if (!tag || loading.value) return

  loading.value = true
  error.value = ''
  try {
    const player = await apiRequest(`player?tag=${encodeURIComponent(tag)}`)
    rememberPlayer(player)
    router.push(`/player/${encodeURIComponent(tag)}`)
  } catch (err) {
    error.value = err.message || 'Не удалось открыть игрока'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section>
    <h1>Поиск игрока по тегу</h1>
    <form @submit.prevent="searchPlayer">
      <div class="grid grid-search">
        <input v-model="tagInput" class="input" name="tag" placeholder="#ТЕГ" required />
        <button class="btn" type="submit" :disabled="loading">
          {{ loading ? 'Поиск…' : 'Найти' }}
        </button>
      </div>
    </form>
    <div v-if="error" class="alert">{{ error }}</div>
  </section>

  <section>
    <h2>Недавно просмотренные</h2>
    <div v-if="hasRecentPlayers" class="grid">
      <PlayerCard v-for="player in recentPlayers" :key="player.tag" :player="player" />
    </div>
    <p v-else class="muted">Пока пусто.</p>
  </section>
</template>
