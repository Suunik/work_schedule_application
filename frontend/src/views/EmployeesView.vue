<script setup>
import {ref, onMounted} from 'vue'
import apiClient from '@/services/api';
import Table from '@/components/Table.vue';

const employees = ref([])

const fetchEmployees = async () => {
    const response = await apiClient.get("/employees")
    employees.value = response.data
}

onMounted(() => {
    fetchEmployees()
})

const columns = [
  { key: 'id', label: 'ID' },
  { key: 'name', label: 'Name' },
  { key: 'organizationId', label: 'Organization' },
  { 
    key: 'profile', 
    label: 'Shifts', 
    link: (row) => `/profile/${row.id}`,
    linkLabel: 'View Shifts'
  }
]
</script>

<template>
  <Table
  :columns=columns
  :rows="employees">
  </Table>
</template>
