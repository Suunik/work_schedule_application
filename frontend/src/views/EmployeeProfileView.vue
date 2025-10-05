<script setup>
import { ref, onMounted} from "vue"
import { useRoute} from "vue-router";
import apiClient from "@/services/api";

const route = useRoute()
const employeeId = route.params.id

const form = ref({
  name: '',
  username: '',
  password: '',
  organizationId: ''
})

const original = ref({})
const loading = ref(true)
const message = ref('')

const fetchEmployee = async () => {
  try {
    const response = await apiClient.get(`/getEmployee/${employeeId}`)
    form.value = { ...response.data }
    original.value = { ...response.data }
  } catch (error) {
    message.value = "Error fetching employee data."
  } finally {
    loading.value = false
  }
}

const updateEmployee = async () => {
  try {
    await apiClient.patch(`/updateEmployee/${employeeId}`, form.value)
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

onMounted(() => {
  fetchEmployee()
})
</script>

<template>
  <div>
    <h2>Profile</h2>

    <div v-if="loading">Loading profile...</div>

    <form v-else @submit.prevent="updateEmployee">
      <div>
        <label>Name:</label>
        <input v-model="form.name" type="text" />
      </div>

      <div>
        <label>Username</label>
        <input v-model="form.username" type="text" />
      </div>

      <div>
        <label>Password</label>
        <input v-model="form.password" type="text" />
      </div>

      <div>
        <label>Organization ID</label>
        <input v-model="form.organizationId" type="text" />
      </div>

      <div>
        <button type="button" @click="resetForm">Reset</button>
        <button type="submit">Save changes</button>
      </div>

      <p v-if="message">{{ message }}</p>
    </form>
  </div>
</template>

<style scoped>

</style>