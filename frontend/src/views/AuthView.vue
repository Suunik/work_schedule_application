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
  background: #1e1e1e;
  border-radius: 12px;
  box-shadow: 0px 8px 20px rgba(0,0,0,0.4);
  color: #f0f0f0;
  font-family: "Inter", sans-serif;
}

.tabs button {
  flex: 1;
  padding: 0.7rem;
  background: #3a3a3a;
  border: none;
  border-radius: 8px;
  color: #dcdcdc;
  cursor: pointer;
  font-size: 1rem;
  transition: 0.2s ease;
}

.tabs button:hover {
  background: #4a4a4a;
}

/* Inputs */
input {
  width: 100%;
  padding: 0.7rem;
  margin-bottom: 1rem;
  border-radius: 6px;
  border: 1px solid #333;
  background: #2b2b2b;
  color: white;
  font-size: 0.95rem;
}

/* Button */
button {
  padding: 0.7rem;
  margin-bottom: 0.5rem;
  background: #2f80ed;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  transition: 0.2s ease;
  width: 50%;
}

button:hover {
  background: #1d6cd6;
}

/* Section titles */
h2 {
  margin-top: 0.5rem;
  margin-bottom: 1rem;
  font-size: 1.3rem;
  font-weight: 600;
  color: white;
}
</style>