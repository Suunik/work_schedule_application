<script setup>
import { ref, onMounted } from "vue"
import apiClient from "@/services/api";
import { jwtDecode } from "jwt-decode";

const form = ref({
  name: '',
  username: '',
  password: '',
  organizationId: ''
})

const original = ref({})
const loading = ref(true)
const message = ref('')

const token = localStorage.getItem("user-token")
const decoded = jwtDecode(token)
const id = decoded["userId"]

const fetchProfile = async () => {
  try {
    const response = await apiClient.get(`/employees/me`)
    form.value = { ...response.data }
    original.value = { ...response.data }
  } catch (error) {
    message.value = "Error fetching employee data."
  } finally {
    loading.value = false
  }
}

const updateProfile = async () => {
  try {
    await apiClient.patch(`/employees/${id}`, form.value)
    message.value = "Profile updated successfully!"
    original.value = { ...form.value }
  } catch (error) {
    message.value = "Error updating profile."
  }
}

const resetForm = () => {
  form.value = { ...original.value }
  message.value = ''
}

const logOut = () => {
  localStorage.removeItem("user-token")
  sessionStorage.clear()
  window.location.href = "/login"
}

onMounted(() => {
  fetchProfile()
})
</script>


<template>
  <form v-if="!loading" @submit.prevent="updateProfile">
    <div>
      <label>Name:
        <input v-model="form.name" type="text" />
      </label>
    </div>

    <div>
      <label>Username:
        <input v-model="form.username" type="text" />
      </label>
    </div>

    <div>
      <label>Password:
        <input type="password" v-model="form.password" />
      </label>
    </div>

    <div>
      <label>Organization ID:
        <input v-model="form.organizationId" type="text" />
      </label>
    </div>

    <div>
      <button type="button" @click="resetForm">Reset</button>
      <button type="submit">Save changes</button>
      <button type="button" @click="logOut">Log out</button>
    </div>

    <p v-if="message">{{ message }}</p>
  </form>
  <div v-else>Loading profile...</div>
</template>