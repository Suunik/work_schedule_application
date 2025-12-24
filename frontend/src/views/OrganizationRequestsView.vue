<script setup>
import { ref, onMounted } from "vue";
import apiClient from "@/services/api";
import { jwtDecode } from "jwt-decode";

const token = localStorage.getItem("user-token");
if (!token) {
  globalThis.location.href = "/login";
}

const decoded = jwtDecode(token);
const employeeId = decoded["userId"];

const loading = ref(true);
const requests = ref([]);
const message = ref("");

const fetchRequests = async () => {
  loading.value = true;
  message.value = "";
  try {
    const response = await apiClient.get(`/employee-organization-request/employees/${employeeId}`);
    const pendingRequests = response.data.filter(r => r.status === "pending");

    requests.value = await Promise.all(
      pendingRequests.map(async r => {
        const org = await apiClient.get(`/organizations/${r.organizationId}`);
        return {
          ...r,
          organizationName: org.data.name
        };
      })
    );
  } catch (error) {
    console.error(error);
    message.value = "Error fetching requests.";
  } finally {
    loading.value = false;
  }
};

const updateRequestStatus = async (requestId, newStatus, organizationId) => {
  try {
    const dto = { id: requestId, newStatus };
    await apiClient.patch(`/employee-organization-request/status`, dto);

    if (newStatus === "active") { // update the employee data
      const employeeResponse = await apiClient.get("/employees/me");
      
      const updatedEmployee = {
        ...employeeResponse.data,
        organizationId
      };

      await apiClient.patch(`/employees/${employeeResponse.data.id}`, updatedEmployee);
    }

  } catch (error) {
    console.error(error);
    message.value = "Error updating request.";
  }
  
  requests.value = requests.value.filter(r => r.id !== requestId);
};

onMounted(fetchRequests);
</script>

<template>
  <div class="profile-wrapper">
    <h2>Pending Organization Requests</h2>
    <div v-if="loading">Loading requests...</div>
    <div v-else>
      <p v-if="!requests.length">No pending requests.</p>

      <table v-if="requests.length" class="requests-table">
        <thead>
          <tr>
            <th>Organization Name</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="request in requests" :key="request.id">
            <td>{{ request.organizationName }}</td>
            <td>
              <div class="button-row">
                <button @click="updateRequestStatus(request.id, 'active', request.organizationId)">Accept</button>
                <button @click="updateRequestStatus(request.id, 'rejected', request.organizationId)">Reject</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <p v-if="message" class="message">{{ message }}</p>
    </div>
  </div>
</template>

<style scoped>
.profile-wrapper {
  background-color: var(--color-bg-dark);
  padding: 2rem;
  border-radius: 10px;
  min-height: 60vh;
}

.requests-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 1rem;
}

.requests-table th,
.requests-table td {
  padding: 0.5rem 1rem;
  border: 1px solid #333;
  text-align: left;
}

.requests-table th {
  background-color: #222;
  color: var(--color-primary);
}

.requests-table td {
  background-color: #1a1a1a;
  color: var(--color-primary);
}

.requests-table button {
  padding: 0.4rem 0.8rem;
  border: none;
  border-radius: 5px;
  background-color: var(--color-bg-hover);
  color: var(--color-primary);
  cursor: pointer;
  transition: background-color 0.2s ease;
  margin-right: 0.5rem;
}

.button-row {
  display: flex;
  gap: 0.5rem;
}

.requests-table button:hover {
  background-color: var(--color-button-hover);
}

.message {
  margin-top: 1rem;
  color: var(--color-primary);
  font-weight: bold;
}
</style>
