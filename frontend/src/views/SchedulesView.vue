<script setup>
import { ref, onMounted} from "vue"
import apiClient from "@/services/api";
import CustomTable from "@/components/CustomTable.vue";
import { formatDateTime } from '@/utils/formatters';
import { getOrganizationId } from "@/services/auth";
import { useRouter } from 'vue-router'

const organizationId = getOrganizationId()
const schedules = ref([])
const message = ref('')
const loading = ref(true)

const router = useRouter()

const deleteSchedule = async (schedule) => {
  if (!confirm('Deleting this schedule will also delete all its shifts. Are you sure you want to continue?')) return

  try {
    await apiClient.delete(`/schedules/${schedule.id}`)
    schedules.value = schedules.value.filter(s => s.id !== schedule.id)
  } catch (err) {
    console.error(err)
    message.value = 'Failed to delete schedule'
  }
}

const editSchedule = (schedule) => {
  router.push({
    name: 'schedule-edit',
    params: { id: schedule.id }
  })
}

const fetchData = async () => {
  try {
    const schedulesRes = await apiClient.get(`/organizations/${organizationId}/schedules`)
    schedules.value = schedulesRes.data.sort((a, b) => {
      return new Date(a.startTime) - new Date(b.startTime)
    })
  } catch (error) {
    console.error("Failed to fetch data:", error)
    message.value = "Error fetching data."
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})

const scheduleColumns = [
  { key: 'name', label: 'Name' },
  { key: 'startTime', label: 'Start Time', format: formatDateTime },
  { key: 'endTime', label: 'End Time', format: formatDateTime },
  {
    key: 'edit',
    label: 'Edit',
    button: editSchedule,
    buttonLabel: 'Edit'
  },
  {
    key: 'delete',
    label: 'Delete',
    button: deleteSchedule,
    buttonLabel: 'Delete'
  },
]
</script>

<template>
    <div class="title">Schedules</div>
    <CustomTable
      :columns="scheduleColumns"
      :rows="schedules">
    </CustomTable>
</template>

<style scoped>
.title {
    color: var(--color-primary);
    text-decoration: none;
    font-size: 1.5rem;
    font-weight: bold;
    text-align: center;
    margin-bottom: 1rem;
}
</style>