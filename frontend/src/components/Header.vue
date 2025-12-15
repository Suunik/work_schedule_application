<script setup>
import '../assets/layout.css'
</script>

<template>
  <header class="layout-header">
    <div class="header-logo">
      <slot name="logo">
        <a href="/" class="default-logo">CrewCalendar</a>
      </slot>
    </div>
  </header>
</template>

<style scoped>
.header-logo a {
  color: var(--color-primary);
  text-decoration: none;
  font-size: 1.5rem;
  font-weight: bold;
}

.header-logo a:hover {
  text-decoration: underline;
}
</style>