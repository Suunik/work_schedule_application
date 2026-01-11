<script setup>
import { ref, onMounted} from "vue"
import { useRoute} from "vue-router";
import apiClient from "@/services/api";
import CustomTable from "@/components/CustomTable.vue";
import { formatDateTime } from '@/utils/formatters';

const route = useRoute()
const employeeId = route.params.id

const employee = ref({
  name: '',
})

const shifts = ref([])

const loading = ref(true)
const message = ref('')

const deleteShift = async (shift) => {
  if (!confirm('Delete this shift?')) return

  try {
    await apiClient.delete(`/shifts/${shift.id}`)
    shifts.value = shifts.value.filter(s => s.id !== shift.id)
  } catch (err) {
    console.error(err)
    message.value = 'Failed to delete shift'
  }
}

const fetchData = async () => {
  try {
    const [employeeRes, shiftsRes] = await Promise.all([
      apiClient.get(`/employees/${employeeId}`),
      apiClient.get(`/shifts/employees/${employeeId}`)
    ])
    employee.value = { ...employeeRes.data }
    shifts.value = [...shiftsRes.data]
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

const shiftColumns = [
  { key: 'scheduleId', label: 'Schedule' },
  { key: 'startTime', label: 'Start Time', format: formatDateTime },
  { key: 'endTime', label: 'End Time', format: formatDateTime },
  {
    key: 'delete',
    label: 'Actions',
    button: deleteShift,
    buttonLabel: 'Delete'
  }
]
</script>

<template>
    <div class="employee-name">{{ employee.name }} Shifts</div>
    <CustomTable
      :columns=shiftColumns
      :rows=shifts>
    </CustomTable>
</template>

<style scoped>
.employee-name {
    color: var(--color-primary);
    text-decoration: none;
    font-size: 1.5rem;
    font-weight: bold;
    text-align: center;
    margin-bottom: 1rem;
}
</style>