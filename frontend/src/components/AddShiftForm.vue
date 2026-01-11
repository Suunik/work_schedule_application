<script setup>
import { ref, onMounted } from 'vue'
import apiClient from '@/services/api'
import { getDecodedToken } from '@/services/auth.js'
import "@/assets/formGroup.css"

const decoded = getDecodedToken()
const organizationId = decoded.organizationId

const form = ref({
  employeeId: '',
  scheduleId: '',
  startTime: '',
  endTime: ''
})

const employees = ref([])
const schedules = ref([])
const message = ref('')

onMounted(async () => {
  try {
    const empRes = await apiClient.get(`/employees?organizationId=${organizationId}`)
    employees.value = empRes.data

    const schRes = await apiClient.get(`/schedules/${organizationId}`)
    schedules.value = schRes.data
  } catch (err) {
    console.error(err)
    message.value = 'Failed to load data'
  }
})


const submitForm = async () => {
  try {
    await apiClient.post('/shifts', {
      employeeId: form.value.employeeId,
      scheduleId: form.value.scheduleId,
      startTime: form.value.startTime,
      endTime: form.value.endTime
    })

    message.value = 'Shift created successfully'

    form.value.employeeId = ''
    form.value.scheduleId = ''
    form.value.startTime = ''
    form.value.endTime = ''
  } catch (err) {
    console.error(err)
    message.value = err.response?.data?.message || 'Failed to create shift';
  }
}
</script>

<template>
  <div class="profile-wrapper">
    <form class="profile-form" @submit.prevent="submitForm">
      <h2>Add Shift</h2>

      <!-- Employee -->
      <div class="form-group">
        <label for="employee">Employee</label>
        <select
            id="employee"
            v-model="form.employeeId"
            required
        >
          <option disabled value="">Select employee</option>
          <option v-for="e in employees" :key="e.id" :value="e.id">
            {{ e.name }}
          </option>
        </select>
      </div>

      <!-- Schedule -->
      <div class="form-group">
        <label for="schedule">Schedule</label>
        <select
            id="schedule"
            v-model="form.scheduleId"
            required
        >
          <option disabled value="">Select schedule</option>
          <option v-for="s in schedules" :key="s.id" :value="s.id">
            {{ s.name }}
          </option>
        </select>
      </div>

      <!-- Start -->
      <div class="form-group">
        <label for="startTime">Start time</label>
        <input
            id="startTime"
            type="datetime-local"
            v-model="form.startTime"
            required
        />
      </div>

      <!-- End -->
      <div class="form-group">
        <label for="endTime">End time</label>
        <input
            id="endTime"
            type="datetime-local"
            v-model="form.endTime"
            required
        />
      </div>

      <div class="form-actions">
        <button type="submit">Save</button>
      </div>

      <div v-if="message" class="message">{{ message }}</div>
    </form>
  </div>
</template>

<style scoped>
.profile-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
  background-color: var(--color-bg-dark);
  padding: 2rem;
}

/* Form container */
.profile-form {
  background-color: var(--color-bg-dark);
  color: var(--color-primary);
  padding: 2rem;
  border-radius: 10px;
  width: 350px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

/* Message below form */
.message {
  margin-top: 1rem;
  color: var(--color-primary);
  font-weight: bold;
  text-align: center;
}
</style>
