<script setup>
const mode = defineModel() // Login / Register
</script>

<template>
  <div class="tabs">
    <button :class="{active: mode === 'Login'}" @click="mode = 'Login'">Login</button>
    <button :class="{active: mode === 'Register'}" @click="mode = 'Register'">Register</button>
  </div>
</template>

<style scoped>
.tabs {
  display: flex;
  margin-bottom: 1rem;
}
button {
  flex: 1;
  padding: 0.5rem;
  background: #aaa;
  border: 1px solid;
  cursor: pointer;
}
button.active {
  background: #2f80ed;
  color: white;
  border-color: #2f80ed;
}
</style>
