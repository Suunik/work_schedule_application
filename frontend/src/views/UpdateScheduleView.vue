<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import apiClient from '@/services/api'

const route = useRoute()
const router = useRouter()
const scheduleId = route.params.id

const schedule = ref({
  name: '',
  startTime: '',
  endTime: '',
})

const original = ref({})
const message = ref('')
const loading = ref(true)

const fetchSchedule = async () => {
  try {
    const res = await apiClient.get(`/schedules/${scheduleId}`)
    schedule.value = res.data
    original.value = { ...res.data }
  } catch (err) {
    console.error(err)
    message.value = 'Failed to load schedule'
  } finally {
    loading.value = false
  }
}

const updateSchedule = async () => {
  try {
    await apiClient.patch(`/schedules/${scheduleId}`, schedule.value)
    message.value = 'Schedule updated successfully!'
    original.value = { ...schedule.value }
    router.push('/schedules')
  } catch (err) {
    console.error(err)
    message.value = err.response?.data?.message || 'Failed to update schedule'
  }
}

const resetForm = () => {
  schedule.value = { ...original.value }
  message.value = ''
}

onMounted(fetchSchedule)
</script>

<template>
  <div class="form-wrapper">
    <form v-if="!loading" @submit.prevent="updateSchedule" class="form-card">
      <h2>Edit Schedule</h2>

      <div class="form-group">
        <label for="name">Name</label>
        <input id="name" v-model="schedule.name" required />
      </div>

      <div class="form-group">
        <label for="start">Start Time</label>
        <input id="start" type="datetime-local" v-model="schedule.startTime" required />
      </div>

      <div class="form-group">
        <label for="end">End Time</label>
        <input id="end" type="datetime-local" v-model="schedule.endTime" required />
      </div>

      <div class="form-actions">
        <button type="button" @click="resetForm">Reset</button>
        <button type="submit">Save changes</button>
      </div>

      <p v-if="message" class="message">{{ message }}</p>
    </form>

    <div v-else>Loading schedule...</div>
  </div>
</template>

<style scoped>
.form-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
  background-color: var(--color-bg-dark);
  padding: 2rem;
}

.form-card {
  background-color: #1a1a1a;
  color: var(--color-primary);
  padding: 2rem;
  border-radius: 10px;
  width: 400px;
  box-shadow: 0 0 20px rgba(0,0,0,0.5);
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-card h2 {
  text-align: center;
  margin-bottom: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group label {
  margin-bottom: 0.5rem;
}

.form-group input {
  padding: 0.5rem;
  border-radius: 5px;
  border: none;
  background-color: var(--color-bg-hover);
  color: var(--color-primary);
}

.form-group input:focus {
  outline: 2px solid var(--color-primary);
}

.form-actions {
  display: flex;
  justify-content: space-between;
  gap: 0.5rem;
}

.form-actions button {
  flex: 1;
  padding: 0.5rem;
  border-radius: 5px;
  border: none;
  background-color: var(--color-bg-hover);
  color: var(--color-primary);
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.form-actions button:hover {
  background-color: var(--color-button-hover);
}

.message {
  margin-top: 1rem;
  color: var(--color-primary);
  font-weight: bold;
  text-align: center;
}
</style>
