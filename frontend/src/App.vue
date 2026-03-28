<template>
  <router-view />
  <div class="toast-container">
    <div v-for="t in toasts" :key="t.id" :class="['toast', t.type]">{{ t.msg }}</div>
  </div>
</template>

<script setup>
import { ref, provide } from 'vue'

const toasts = ref([])

function showToast(msg, type = 'default') {
  const id = Date.now()
  toasts.value.push({ id, msg, type })
  setTimeout(() => { toasts.value = toasts.value.filter(t => t.id !== id) }, 3000)
}

provide('showToast', showToast)
</script>
