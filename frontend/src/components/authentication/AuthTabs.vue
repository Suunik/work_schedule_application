<script setup>
const active = defineModel() // v-model from parent
</script>

<template>
  <div class="tabs">
    <button :class="{active: active === 'Employee'}" @click="active = 'Employee'">Employee</button>
    <button :class="{active: active === 'Organization'}" @click="active = 'Organization'">Organization</button>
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