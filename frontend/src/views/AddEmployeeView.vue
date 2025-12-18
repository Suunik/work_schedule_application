<script setup>
import { ref } from "vue";
import apiClient from "@/services/api";
import { jwtDecode } from "jwt-decode";

const token = localStorage.getItem("user-token");
if (!token) {
  globalThis.location.href = "/login";
}

const username = ref("");
const message = ref("");
const loading = ref(false);

const submitForm = async () => {
  loading.value = true;
  message.value = "";

  const decoded = jwtDecode(token);
  const idField = "organizationId";
  const organizationId = decoded[idField];

  const dto = {
    organizationId,
    employeeUsername: username.value
  };

  try {
    await apiClient.post("/employee-organization-request", dto);
    message.value = "Employee request sent!";
    username.value = "";
  } catch (error) {
      console.error("Error creating employee request.", error)
      message.value = "Error creating employee request.";
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div class="profile-wrapper">
    <form @submit.prevent="submitForm" class="profile-form">
      <div class="form-group">
        <label for="username">Username:</label>
        <input
          v-model="username"
          type="text"
          id="username"
          placeholder="Enter employee username"
        />
      </div>

      <div class="form-actions">
        <button type="submit" :disabled="loading">
          {{ loading ? "Submitting..." : "Add Employee" }}
        </button>
      </div>

      <p v-if="message" class="message">{{ message }}</p>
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

.profile-form {
  background-color: var(--color-bg-dark);
  color: var(--color-primary);
  padding: 2rem;
  border-radius: 10px;
  width: 350px;
  box-shadow: 0 0 20px rgba(0,0,0,0.5);
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group label {
  margin-bottom: 0.5rem;
}

.form-group input {
  padding: 0.5rem;
  border-radius: 5px;
  border: none;
  background-color: var(--color-bg-hover);
  color: var(--color-primary);
}

.form-group input:focus {
  outline: 2px solid var(--color-primary);
}

.form-actions {
  display: flex;
  justify-content: space-between;
}

.form-actions button {
  flex: 1;
  padding: 0.5rem;
  border-radius: 5px;
  border: none;
  background-color: var(--color-bg-hover);
  color: var(--color-primary);
  cursor: pointer;
  transition: background-color 0.2s ease;
  font-size: 0.9rem;
}

.form-actions button:hover {
  background-color: var(--color-button-hover);
}

.message {
  margin-top: 1rem;
  color: var(--color-primary);
  font-weight: bold;
  text-align: center;
}
</style>
