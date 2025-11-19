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
const registerMessage = ref("")
const registerAddress = ref("")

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
    window.location.reload()
  } catch (err) {
    registerMessage.value = err.response?.data?.message || "Registration failed"
  }
}
</script>

<template>
  <form @submit.prevent="register">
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
</template>