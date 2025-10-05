<script setup>
import {ref, onMounted} from 'vue'
import apiClient from '@/services/api';

const employees = ref([])

const fetchEmployees = async () => {
    const response = await apiClient.get("/getEmployees")
    employees.value = response.data
}

onMounted(() => {
    fetchEmployees()
}) 

</script>

<template>
  <table>
    <thead>
        <th>ID</th>
        <th>Name</th>
        <th>OrganizationId</th>
        <th>Username</th>
        <th>Password</th>
    </thead>
  </table>
  <tbody>
    <tr v-for="employee in employees" :key="employee.id">
        <td>{{ employee.id }}</td>
        <td>{{ employee.name }}</td>
        <td>{{ employee.organizationId }}</td>
        <td>{{ employee.username }}</td>
        <td>{{ employee.password }}</td>
    </tr>
  </tbody>
</template>

<style scoped>
</style>
