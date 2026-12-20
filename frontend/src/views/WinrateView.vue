<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { apiRequest, normalizeTag } from '../utils/api'

const route = useRoute()
const tag = computed(() => normalizeTag(route.params.tag))
const types = ref([])
const modes = ref([])
const selectedTypes = ref([])
const selectedModes = ref([])
const days = ref('0')
const result = ref(null)
const error = ref('')
const loading = ref(false)

async function loadOptions() {
  const options = await apiRequest(`winrate/options?tag=${encodeURIComponent(tag.value)}`)
  types.value = options.types || []
  modes.value = options.modes || []
}

function toggleValue(list, value) {
  if (list.includes(value)) return list.filter(item => item !== value)
  return [...list, value]
}

async function calculate() {
  if (!tag.value || loading.value) return
  loading.value = true
  error.value = ''
  const query = new URLSearchParams({ tag: tag.value, days: days.value })
  if (selectedTypes.value.length) query.set('types', selectedTypes.value.join(','))
  if (selectedModes.value.length) query.set('modes', selectedModes.value.join(','))

  try {
    result.value = await apiRequest(`winrate?${query.toString()}`)
  } catch (err) {
    error.value = err.message || 'Ошибка запроса'
    result.value = null
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (!tag.value) {
    error.value = 'Тег не указан'
    return
  }
  try {
    await loadOptions()
  } catch {
    // Если фильтры недоступны, расчёт всё равно можно выполнить без них.
  }
  calculate()
})
</script>

<template>
  <RouterLink class="back" :to="`/player/${encodeURIComponent(tag)}`">← К игроку</RouterLink>
  <h1>Винрейт</h1>
  <div v-if="error" class="alert">{{ error }}</div>

  <div class="card">
    <p class="muted">Тип боя</p>
    <div class="grid" style="grid-template-columns: repeat(auto-fill, minmax(120px, 1fr))">
      <button
        v-for="item in types"
        :key="item.v"
        type="button"
        class="chip"
        :class="{ active: selectedTypes.includes(item.v) }"
        @click="selectedTypes = toggleValue(selectedTypes, item.v)"
      >{{ item.v }} <small>{{ item.c }}</small></button>
      <span v-if="types.length === 0" class="muted">Нет данных</span>
    </div>

    <p class="muted" style="margin-top: 12px">Режим</p>
    <div class="grid" style="grid-template-columns: repeat(auto-fill, minmax(120px, 1fr))">
      <button
        v-for="item in modes"
        :key="item.v"
        type="button"
        class="chip"
        :class="{ active: selectedModes.includes(item.v) }"
        @click="selectedModes = toggleValue(selectedModes, item.v)"
      >{{ item.v }} <small>{{ item.c }}</small></button>
      <span v-if="modes.length === 0" class="muted">Нет данных</span>
    </div>

    <p class="muted" style="margin-top: 12px">Период</p>
    <select v-model="days" class="input">
      <option value="0">Всё время</option>
      <option value="1">24 часа</option>
      <option value="7">7 дней</option>
      <option value="30">30 дней</option>
    </select>
    <button class="btn" style="margin-top: 12px" :disabled="loading" @click="calculate">
      {{ loading ? 'Считаем…' : 'Посчитать' }}
    </button>
  </div>

  <template v-if="result">
    <div v-if="result.total === 0" class="card"><p class="muted">Нет боёв под эти условия.</p></div>
    <template v-else>
      <div class="card">
        <h2>{{ result.winrate }}% винрейт</h2>
        <p class="muted">Боёв: {{ result.total }} · побед: <span class="up">{{ result.wins }}</span> · поражений: <span class="down">{{ result.losses }}</span></p>
      </div>
      <div class="card">
        <h2>По режимам</h2>
        <table class="table">
          <thead><tr><th>Режим</th><th>Боёв</th><th>Побед</th><th>Винрейт</th></tr></thead>
          <tbody>
            <tr v-for="row in result.byMode || []" :key="row.name">
              <td>{{ row.name }}</td><td>{{ row.games }}</td><td>{{ row.wins }}</td><td>{{ row.winrate }}%</td>
            </tr>
            <tr v-if="!result.byMode?.length"><td colspan="4" class="muted">Нет данных</td></tr>
          </tbody>
        </table>
      </div>
      <div class="card">
        <h2>По бойцам</h2>
        <table class="table">
          <thead><tr><th>Боец</th><th>Боёв</th><th>Побед</th><th>Винрейт</th></tr></thead>
          <tbody>
            <tr v-for="row in result.byBrawler || []" :key="row.name">
              <td>{{ row.name }}</td><td>{{ row.games }}</td><td>{{ row.wins }}</td><td>{{ row.winrate }}%</td>
            </tr>
            <tr v-if="!result.byBrawler?.length"><td colspan="4" class="muted">Нет данных</td></tr>
          </tbody>
        </table>
      </div>
    </template>
  </template>
</template>
