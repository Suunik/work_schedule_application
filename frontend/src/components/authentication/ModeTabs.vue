<script setup>
const mode = defineModel() // "Login" / "Register"
</script>

<template>
  <div class="tabs">
    <button
      :class="{ active: mode === 'Login' }"
      @click="mode = 'Login'"
    >
      Login
    </button>

    <button
      :class="{ active: mode === 'Register' }"
      @click="mode = 'Register'"
    >
      Register
    </button>
  </div>
</template>

<style scoped>
.tabs {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

button {
  flex: 1;
  padding: 0.7rem;
  background: #333;
  border: none;
  border-radius: 8px;
  color: #ffcc00;
  cursor: pointer;
  transition: 0.2s ease;
  font-size: 1rem;
  font-weight: 600;
}

button:hover {
  background: #444;
}

button.active {
  background: #ffcc00;
  color: #1a1a1a;
  font-weight: 700;
}
</style>
