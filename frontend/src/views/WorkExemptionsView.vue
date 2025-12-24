<script setup>
import {ref, onMounted} from 'vue'
import { useRoute} from "vue-router";
import apiClient from '@/services/api';
import CustomTable from '@/components/CustomTable.vue';
import { formatDateTime } from '@/utils/formatters';

const workExemptions = ref([])
const employee = ref(null)

const route = useRoute()
const employeeId = route.params.id

const fetchExemptions = async () => {
    const response = await apiClient.get(`/employees/${employeeId}/work-exemptions`)
    workExemptions.value = response.data
}

const fetchEmployee = async () => {
  const response = await apiClient.get(`/employees/${employeeId}`)
  employee.value = response.data
}

const deleteWorkExemption = async (id) => {
  if (!confirm('Are you sure?')) return

  await apiClient.delete(`/work-exemptions/${id}`)
  fetchExemptions()
}

onMounted(() => {
    fetchExemptions()
    fetchEmployee()
})

const columns = [
  { key: 'startTime', label: 'Start', format: formatDateTime },
  { key: 'endTime', label: 'End', format: formatDateTime },
  { key: 'exemptionReason', label: 'Description' },
  { 
    key: 'delete', 
    label: '', 
    action: (row) => deleteWorkExemption(row.id),
    actionLabel: 'Delete'
  }
]
</script>

<template>
    <div class="employee-name">{{ employee?.name }} Exemptions</div>
    <CustomTable
        :columns=columns
        :rows="workExemptions">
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