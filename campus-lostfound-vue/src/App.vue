<template>
  <div id="app">
    <NavBar v-if="isFrontRoute" />
    <router-view />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import NavBar from '@/components/NavBar.vue'

const route = useRoute()
const isFrontRoute = computed(() => {
  return route.path.startsWith('/admin') === false
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  background-color: #f5f7fa;
  color: #333;
}
html, body, #app {
  height: 100%;
}
</style>
