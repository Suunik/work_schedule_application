<script setup>
import {ref, onMounted} from 'vue'
import apiClient from '@/services/api';
import CustomCustomTable from '@/components/CustomTable.vue';
import { getOrganizationId } from "@/services/auth.js";

const employees = ref([])
const organizationId = getOrganizationId()

const fetchEmployees = async () => {
    const response = await apiClient.get("/employees", {
      params: {
        organizationId
      }
    })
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
    link: (row) => `/shifts/${row.id}`,
    linkLabel: 'View Shifts'
  },
  { 
    key: 'exemptions',
    label: 'Exemptions', 
    link: (row) => `/work-exemptions/${row.id}`,
    linkLabel: 'View Exemptions'
  }
]
</script>

<template>
    <CustomCustomTable
      :columns=columns
      :rows="employees">
  </CustomCustomTable>
</template>
