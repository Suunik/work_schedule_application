<script setup>
import { ref } from "vue"
import AuthTabs from "@/components/authentication/AuthTabs.vue"        // Employee / Organization
import ModeTabs from "@/components/authentication/ModeTabs.vue"        // Login / Register
import RegisterForm from "@/components/authentication/RegisterForm.vue"
import LoginForm from "@/components/authentication/LoginForm.vue"

const activeType = ref("Employee") // Employee or Organization
const mode = ref("Login")          // Login or Register
</script>

<template>
  <div class="auth-container">

    <ModeTabs v-model="mode" />

    <AuthTabs v-model="activeType" />

    <h2>{{ activeType }} {{ mode }}</h2>

    <RegisterForm
        v-if="mode === 'Register'"
        :activeTab="activeType"
    />

    <LoginForm
        v-else
        :activeTab="activeType"
    />

  </div>
</template>
<style>
.auth-container {
  width: 420px;
  margin: 4rem auto;
  padding: 2rem;
  background: var;
  border-radius: 12px;
  box-shadow: 0px 8px 20px rgba(0,0,0,0.4);
  font-family: "Inter", sans-serif;
}

/* Inputs */
input {
  width: 100%;
  padding: 0.7rem;
  margin-bottom: 1rem;
  border-radius: 6px;
  font-size: 0.95rem;
}

/* Button */
button {
  padding: 0.7rem;
  margin-bottom: 0.5rem;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  transition: 0.2s ease;
  width: 50%;
}

/* Section titles */
h2 {
  margin-top: 0.5rem;
  margin-bottom: 1rem;
  font-size: 1rem;
  font-weight: 600;
  color: var(--color-primary);
}
</style>