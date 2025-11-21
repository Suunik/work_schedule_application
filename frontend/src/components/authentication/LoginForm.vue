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
    window.location.reload()
  } catch (err) {
    loginMessage.value = err.response?.data?.message || "Login failed"
  }
}
</script>

<template>
  <form @submit.prevent="login">
    <template v-if="activeTab === 'Employee'">
      <input type="text" v-model="loginUsername" placeholder="Username" required />
    </template>

    <template v-else>
      <input type="text" v-model="loginName" placeholder="Organization name" required />
    </template>

    <input type="password" v-model="loginPassword" placeholder="Password" required />
    <button type="submit">Login</button>
    <p class="message">{{ loginMessage }}</p>
  </form>
</template>
