<script setup>
import Header from './Header.vue'
import Footer from './Footer.vue'
import Menu from './Menu.vue'
</script>

<template>
  <div class="layout">
    <Header />

    <div class="layout-body">
      <Menu class ="menu" />
      <main class="content">
        <slot />
      </main>
    </div>

    <Footer />
  </div>
</template>

<style>
.layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.layout-body {
  flex: 1;
  display: flex;
  width: 100%;
}

.content {
  flex: 1;
  padding: 1rem;
}
</style>
