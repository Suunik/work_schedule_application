<script setup>
import '../assets/layout.css'
</script>

<template>
  <footer class="layout-footer">
    <div class="footer-content">
      <p>© 2026 Calendar Company Ltd</p>
      <slot>
        <a href="#">Privacy Policy</a> | <a href="#">Terms</a>
      </slot>
    </div>
  </footer>
</template>

<style>
.footer-content a { color: var(--color-primary); margin: 0 0.5rem; text-decoration: none; } 
.footer-content a:hover { text-decoration: underline; }
</style>
