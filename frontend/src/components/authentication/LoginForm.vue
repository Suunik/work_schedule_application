<script setup>
import { ref } from "vue"
import apiClient from "@/services/api.js"
import router from "@/router/index.js"

const props = defineProps({
  activeTab: { type: String, required: true }
})

const loginUsername = ref("")
const loginName = ref("")
const loginPassword = ref("")
const showPassword = ref(false)
const loginMessage = ref("")

const endpoints = {
  Employee: "/employees/public/login",
  Organization: "/organizations/public/login"
}

const login = async () => {
  try {
    const request =
      props.activeTab === "Employee"
        ? { username: loginUsername.value, password: loginPassword.value }
        : { name: loginName.value, password: loginPassword.value }

    const res = await apiClient.post(endpoints[props.activeTab], request)

    const token = res.data.token
    localStorage.setItem("user-token", token)

    loginMessage.value = `${props.activeTab} login successful`
    await router.push("/")
    globalThis.location.reload()
  } catch (err) {
    loginMessage.value = err.response?.data?.message || "Login failed"
  }
}
</script>

<template>
  <div class="auth-wrapper">
    <form @submit.prevent="login" class="auth-form">
      <template v-if="activeTab === 'Employee'">
        <input type="text" v-model="loginUsername" placeholder="Username" required />
      </template>

      <template v-else>
        <input type="text" v-model="loginName" placeholder="Organization name" required />
      </template>
      <div class="password-field">
        <input :type="showPassword ? 'text' : 'password'" v-model="loginPassword" placeholder="Password" required />
        <button type="button" @click="showPassword = !showPassword">
          {{ showPassword ? "Hide" : "Show"}}
        </button>
      </div>

      <button type="submit">Login</button>

      <p class="message">{{ loginMessage }}</p>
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

.password-field {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.password-field button {
  margin-top: -0.4rem;
}
</style>
