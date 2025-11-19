<script setup>
import { ref } from "vue"
import apiClient from "@/services/api.js";
import router from "@/router/index.js";

const activeTab = ref("Employee")

// Registration form
const registerUsername = ref("")
const registerName = ref("")
const registerPassword = ref("")
const registerPasswordConfirm = ref("")
const registerMessage = ref("")
const registerAddress = ref("")

// Login form
const loginUsername = ref("")
const loginName = ref("")
const loginPassword = ref("")
const loginMessage = ref("")

const endpoints = {
  Employee: {
    register: "/employees/public",
    login: "/employees/public/login"
  },
  Organization: {
    register: "/organizations/public",
    login: "/organizations/public/login"
  }
}

const register = async () => {
  try {
    if (registerPassword.value !== registerPasswordConfirm.value) {
      registerMessage.value = "Passwords must be the same"
      return
    }
    const request = activeTab.value === "Employee"
        ? { name: registerName.value, username: registerUsername.value, password: registerPassword.value }
        : { name: registerName.value, password: registerPassword.value, address: registerAddress.value }

    await apiClient.post(endpoints[activeTab.value].register, request)
    registerMessage.value = `${activeTab.value} registration successful`
    window.location.reload()
  } catch (err) {
    console.log(err.response)
    registerMessage.value = err.response.data.message.replace(/^\w+:\s*/i, "") || "Registration failed"
  }
}

const login = async () => {
  try {
    const request = activeTab.value === 'Employee'
        ? { username: loginUsername.value, password: loginPassword.value }
        : { name: loginName.value, password: loginPassword.value }

    const res = await apiClient.post(endpoints[activeTab.value].login, request)
    loginMessage.value = `${activeTab.value} login successful!`

    const token = res.data.token
    localStorage.setItem("user-token", token)

    await router.push("/")
    window.location.reload()
  } catch (err) {
    loginMessage.value = err.response.data.message.replace(/^\w+:\s*/i, "") || 'Login failed'
  }
}

</script>

<template>
  <div class="auth-container">
    <div class="tabs">
      <button :class="{active: activeTab==='Employee'}" @click="activeTab='Employee'">Employee</button>
      <button :class="{active: activeTab==='Organization'}" @click="activeTab='Organization'">Organization</button>
    </div>

    <h2>{{ activeTab }} Registration</h2>
    <form @submit.prevent="register">
      <template v-if="activeTab==='Employee'">
        <input type="text" v-model="registerName" placeholder="Full name" required/>
        <input type="text" v-model="registerUsername" placeholder="Username" required />
      </template>
      <template v-else>
        <input type="text" v-model="registerName" placeholder="Name" required/>
        <input type="text" v-model="registerAddress" placeholder="Address" required/>
      </template>
      <input type="password" v-model="registerPassword" placeholder="Password" required/>
      <input type="password" v-model="registerPasswordConfirm" placeholder="Retype password" required />
      <button type="submit">Register</button>
      <p class="message">{{ registerMessage }}</p>
    </form>

    <h2>{{ activeTab }} Login</h2>
    <form @submit.prevent="login">
      <template v-if="activeTab==='Employee'">
        <input type="text" v-model="loginUsername" placeholder="Username" required/>
      </template>
      <template v-else>
        <input type="text" v-model="loginName" placeholder="Organization name" required/>
      </template>
      <input type="password" v-model="loginPassword" placeholder="Password" required/>
      <button type="submit">Login</button>
      <p class="message">{{ loginMessage }}</p>

    </form>
  </div>
</template>

<style scoped>
.auth-container {
  max-width: 400px;
  margin: 50px auto;
  padding: 2rem;
  border: 1px solid;
  border-radius: 8px;
  background: #fafafa;
}

.tabs {
  display: flex;
  margin-bottom: 1rem;
}

.tabs button {
  flex: 1;
  padding: 0.5rem;
  border: 1px solid;
  background: #aaaaaa;
  cursor: pointer;
}

.tabs button.active {
  background: #2f80ed;
  color: white;
  border-color: #2f80ed;
}

form {
  display: flex;
  flex-direction: column;
  margin-bottom: 2rem;
}

h2 {
  color: #181818;
}

input {
  margin-bottom: 1rem;
  padding: 0.5rem;
  border: 1px solid;
  border-radius: 4px;
}

button[type="submit"] {
  padding: 0.5rem;
  border: none;
  border-radius: 4px;
  background-color: #2f80ed;
  color: white;
  cursor: pointer;
}

button[type="submit"]:hover {
  background-color: #1366d6;
}

.message {
  margin-top: 0.5rem;
  color: red;
}
</style>