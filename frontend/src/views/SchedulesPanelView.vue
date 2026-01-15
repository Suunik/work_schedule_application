<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '@/services/api'
import { getOrganizationId } from '@/services/auth'
import { formatDateTime } from '@/utils/formatters'

const router = useRouter()
const schedules = ref([])
const message = ref('')

const openSchedule = (scheduleId) => {
  router.push(`/calendar/${scheduleId}`)
}

const fetchSchedules = async () => {
  try {
    const orgId = getOrganizationId()
    const res = await apiClient.get(`/organizations/${orgId}/schedules`)

    const now = new Date()

    schedules.value = res.data.filter(schedule => {
      const start = new Date(schedule.startTime)
      const end = new Date(schedule.endTime)

      return start >= now || (start <= now && now <= end)
    })
      .sort((a, b) => new Date(a.startTime) - new Date(b.startTime))

  } catch (err) {
    console.error(err)
    message.value = 'Failed to load schedules'
  }
}

onMounted(fetchSchedules)
</script>

<template>
  <div class="schedule-panels">
    <div v-if="message">{{ message }}</div>

    <div v-else class="panel-container">
      <div
        v-for="schedule in schedules"
        :key="schedule.id"
        class="schedule-panel"
        @click="openSchedule(schedule.id)"
      >
        <h3>{{ schedule.name }}</h3>
        <!-- format dates here -->
        <p>{{ formatDateTime(schedule.startTime) }} -</p>
        <p>{{ formatDateTime(schedule.endTime) }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.schedule-panels {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  padding: 1rem;
}

.panel-container {
  display: flex;
  overflow-x: auto;
  gap: 1rem;
  padding-bottom: 1rem;
  scroll-behavior: smooth;
}

.panel-container::-webkit-scrollbar {
  height: 8px;
}

.panel-container::-webkit-scrollbar-thumb {
  background-color: var(--color-primary);
  border-radius: 4px;
}

.schedule-panel {
  background-color: var(--color-bg-dark);
  color: var(--color-primary);
  border-radius: 10px;
  width: 200px;
  height: 120px;
  padding: 1rem;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, background-color 0.2s ease;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.schedule-panel h3 {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 600;
}

.schedule-panel p {
  margin: 0;
  font-size: 0.9rem;
  color: var(--color-primary);
}

.schedule-panel:hover {
  transform: scale(1.05);
  box-shadow: 0 5px 15px rgba(0,0,0,0.3);
  background-color: var(--color-bg-hover);
}

.schedule-panel::after {
  content: attr(data-description);
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0,0,0,0.6);
  color: #fff;
  padding: 0.5rem;
  font-size: 0.8rem;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.schedule-panel:hover::after {
  opacity: 1;
}
</style>

