<script setup>
import { ref, onMounted } from "vue"
import apiClient from "@/services/api";
import { jwtDecode } from "jwt-decode";

const form = ref({
  name: '',
  password: '',
  address: '',
})

const original = ref({})
const loading = ref(true)
const message = ref('')

const token = localStorage.getItem("user-token")
const decoded = jwtDecode(token)
const id = decoded["organizationId"]

const fetchProfile = async () => {
  try {
    const response = await apiClient.get(`/organizations/me`)
    form.value = { ...response.data }
    original.value = { ...response.data }
  } catch (error) {
    message.value = "Error fetching organization data."
  } finally {
    loading.value = false
  }
}

const updateProfile = async () => {
  try {
    await apiClient.patch(`/organizations/${id}`, form.value)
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
      <label>Organization Name:
        <input v-model="form.name" type="text" />
      </label>
    </div>

    <div>
      <label>Address:
        <input v-model="form.address" type="text" />
      </label>
    </div>

    <div>
      <label>Password:
        <input type="password" v-model="form.password" />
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
