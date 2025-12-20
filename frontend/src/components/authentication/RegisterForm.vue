<script setup>
import { ref } from "vue"
import apiClient from "@/services/api.js"

const props = defineProps({
  activeTab: { type: String, required: true }
})

const registerName = ref("")
const registerUsername = ref("")
const registerPassword = ref("")
const registerPasswordConfirm = ref("")
const registerAddress = ref("")
const registerMessage = ref("")

const endpoints = {
  Employee: "/employees/public",
  Organization: "/organizations/public"
}

const register = async () => {
  try {
    if (registerPassword.value !== registerPasswordConfirm.value) {
      registerMessage.value = "Passwords must be the same"
      return
    }

    const request =
      props.activeTab === "Employee"
        ? { name: registerName.value, username: registerUsername.value, password: registerPassword.value }
        : { name: registerName.value, password: registerPassword.value, address: registerAddress.value }

    await apiClient.post(endpoints[props.activeTab], request)
    registerMessage.value = `${props.activeTab} registration successful`
    globalThis.location.reload()
  } catch (err) {
    registerMessage.value = err.response?.data?.message || "Registration failed"
  }
}
</script>

<template>
  <div class="auth-wrapper">
    <form @submit.prevent="register" class="auth-form">
      <template v-if="activeTab === 'Employee'">
        <input type="text" v-model="registerName" placeholder="Full name" required />
        <input type="text" v-model="registerUsername" placeholder="Username" required />
      </template>

      <template v-else>
        <input type="text" v-model="registerName" placeholder="Organization name" required />
        <input type="text" v-model="registerAddress" placeholder="Address" required />
      </template>

      <input type="password" v-model="registerPassword" placeholder="Password" required />
      <input type="password" v-model="registerPasswordConfirm" placeholder="Retype password" required />

      <button type="submit">Register</button>

      <p class="message">{{ registerMessage }}</p>
    </form>
  </div>
</template>

<style scoped>
.auth-wrapper {
  background-color: var(--color-bg-dark);
  display: flex;
  justify-content: center;
}

.auth-form {
  background-color: var(--color-bg-dark);
  color: var(--color-primary);
  padding: 2rem;
  width: 350px;
  border-radius: 10px;
  box-shadow: 0 0 20px rgba(0,0,0,0.5);
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.auth-form input {
  padding: 0.5rem;
  background-color: var(--color-bg-hover);
  color: var(--color-primary);
  border: none;
  border-radius: 5px;
}

.auth-form input:focus {
  outline: 2px solid var(--color-primary);
}

.auth-form button {
  padding: 0.5rem;
  background-color: var(--color-bg-hover);
  color: var(--color-primary);
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color .2s ease;
}

.auth-form button:hover {
  background-color: var(--color-button-hover);
}

.message {
  text-align: center;
  color: var(--color-primary);
  font-weight: bold;
}
</style>
