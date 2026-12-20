<script setup>
import { onMounted, onUnmounted, ref, watch } from 'vue'
import Chart from 'chart.js/auto'

const props = defineProps({
  type: { type: String, required: true },
  labels: { type: Array, default: () => [] },
  values: { type: Array, default: () => [] },
  colors: { type: Array, default: () => [] }
})

const canvas = ref(null)
let chart

function drawChart() {
  if (!canvas.value) return
  chart?.destroy()
  const styles = getComputedStyle(document.documentElement)
  const textColor = styles.getPropertyValue('--text').trim()
  const accent = styles.getPropertyValue('--accent').trim()
  const isBar = props.type === 'bar'

  chart = new Chart(canvas.value, {
    type: props.type,
    data: {
      labels: props.labels,
      datasets: [{
        data: props.values,
        borderColor: accent,
        backgroundColor: isBar ? (props.colors.length ? props.colors : accent) : 'rgba(221,255,51,.12)',
        fill: !isBar,
        tension: .25,
        borderWidth: 3,
        pointRadius: 0,
        pointHoverRadius: 5
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        x: { ticks: { color: textColor, maxTicksLimit: 7 }, grid: { display: false } },
        y: { ticks: { color: textColor }, grid: { color: 'rgba(255,255,255,.08)' } }
      }
    }
  })
}

onMounted(drawChart)
watch(() => [props.labels, props.values, props.colors], drawChart, { deep: true })
onUnmounted(() => chart?.destroy())
</script>

<template>
  <div style="height: 260px"><canvas ref="canvas"></canvas></div>
</template>
