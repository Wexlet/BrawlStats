<script setup>
defineProps({ player: { type: Object, required: true } })
</script>

<template>
  <RouterLink class="card player-card" :to="`/player/${encodeURIComponent(player.tag)}`">
    <img
      class="avatar"
      :src="`https://cdn.brawlify.com/profile-icons/regular/${player.iconId}.png`"
      :alt="player.name || 'Игрок'"
    />
    <div class="player-card-info">
      <b class="player-card-name">{{ player.name || 'Игрок' }}</b>
      <span class="muted player-card-tag">#{{ player.tag }}</span>
    </div>
  </RouterLink>
</template>
