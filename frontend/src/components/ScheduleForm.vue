<script setup>
import { ref, onMounted, computed } from 'vue'
import apiClient from '@/services/api'
import "@/assets/formGroup.css"
import { getOrganizationId } from '@/services/auth'

const organizationId = getOrganizationId()

const form = ref({
  name: '',
  startTime: '',
  endTime: ''
})

const schedules = ref([])
const message = ref('')

const uniqueScheduleNames = computed(() => {
  const seen = new Set()
  return schedules.value.filter(s => {
    if (seen.has(s.name)) return false
    seen.add(s.name)
    return true
  })
})

onMounted(async () => {
  try {
    const res = await apiClient.get(`/schedules/${organizationId}`)
    schedules.value = res.data
  } catch (err) {
    console.error('Failed to load schedules', err)
  }
})

const submitForm = async () => {
  try {
    await apiClient.post('/schedules', {
      name: form.value.name,
      startTime: form.value.startTime,
      endTime: form.value.endTime,
      organizationId
    })

    message.value = 'Schedule created successfully'

    form.value.name = ''
    form.value.startTime = ''
    form.value.endTime = ''
  } catch (err) {
    console.error(err)
    message.value = err.response?.data?.message || 'Failed to create schedule'
  }
}
</script>

<template>
  <div class="profile-wrapper">
    <form class="profile-form" @submit.prevent="submitForm">
      <h2>Add Schedule</h2>

      <!-- Schedule name -->
      <div class="form-group">
        <label for="schedule-name">Schedule name</label>
        <input
          type="text"
          v-model="form.name"
          placeholder="e.g. Weekday schedule"
          required
        />
      </div>

      <!-- Optional: reuse existing name -->
      <div class="form-group" v-if="schedules.length">
        <label for="previously-used-names">Previously used names</label>
        <select @change="form.name = $event.target.value">
          <option disabled selected value="">Select name</option>
            <option
              v-for="s in uniqueScheduleNames"
              :key="s.name"
              :value="s.name"
              >
              {{ s.name }}
            </option>
        </select>
      </div>

      <!-- Start time -->
      <div class="form-group">
        <label for="start-time">Start time</label>
        <input type="datetime-local" v-model="form.startTime" required />
      </div>

      <!-- End time -->
      <div class="form-group">
        <label for="end-time">End time</label>
        <input type="datetime-local" v-model="form.endTime" required />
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
