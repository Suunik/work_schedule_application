<script setup>
import {ref, onMounted} from 'vue'
import apiClient from '@/services/api';

const employees = ref([])

const fetchEmployees = async () => {
    const response = await apiClient.get("/employees")
    employees.value = response.data
}

onMounted(() => {
    fetchEmployees()
}) 

</script>

<template>
  <div class="table-wrapper">
    <table class="table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Shifts</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="employee in employees" :key="employee.id">
          <td>{{ employee.id }}</td>
          <td>{{ employee.name }}</td>
          <td>
            <router-link 
              :to="`/profile/${employee.id}`" 
              class="profile-link">
              View Shifts
            </router-link>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.table-wrapper {
  display: flex;
  justify-content: center;
  padding: 2rem;
}

.table {
  border-collapse: collapse;
  width: 80%;
  background-color: #1a1a1a;
  color: #fff;
  font-family: sans-serif;
  text-align: left;
  box-shadow: 0 0 10px rgba(0,0,0,0.3);
}

.table th, .table td {
  padding: 0.75rem 1rem;
  border-bottom: 1px solid #333;
}

.table th {
  background-color: #222;
  font-weight: bold;
}

.table tr:hover {
  background-color: #2a2a2a;
}

.profile-link {
  color: #ffcc00;
  text-decoration: none;
  transition: 0.3s;
  align-items: center;
}

.profile-link:hover {
  text-decoration: underline;
}
</style>
