<script setup>
import { ref, onMounted } from 'vue';
import apiClient from '@/services/api';
import { jwtDecode } from 'jwt-decode';

const props = defineProps({
  variant: { type: String, required: true }
});

const isOrganizationView = props.variant === 'organization';

const form = ref({
  employeeId: '',
  reason: '',
  startDate: '',
  endDate: ''
});

const employees = ref([]);
const message = ref('');

const token = localStorage.getItem('user-token');
const decoded = jwtDecode(token);

onMounted(async () => {
  if (isOrganizationView) {
    const organizationId = decoded['organizationId'];
    try {
      const response = await apiClient.get(`/employees?organizationId=${organizationId}`);
      employees.value = response.data;
    } catch (err) {
        console.error('Failed to load employees', err);
        message.value = 'Failed to load employees.';
    }
  } else {
    form.value.employeeId = decoded['userId'];
  }
});

const submitForm = async () => {
  try {
    const payload = {
      employeeId: form.value.employeeId,
      exemptionReason: form.value.reason,
      startTime: form.value.startTime,
      endTime: form.value.endTime
    };

    await apiClient.post('/work-exemptions', payload);
    message.value = 'Exemption saved successfully!';

    form.value.reason = '';
    form.value.startTime = '';
    form.value.endTime = '';
    if (isOrganizationView) form.value.employeeId = '';
  } catch (err) {
    console.error('Failed to save exemption', err);
    message.value = 'Failed to save exemption.';
  }
};
</script>

<template>
  <div class="profile-wrapper">
    <form class="profile-form" @submit.prevent="submitForm">
      <h2>Add work exemption</h2>

      <div v-if="isOrganizationView" class="form-group">
        <label for="employee">Select Employee</label>
        <select id="employee" v-model="form.employeeId" required>
          <option disabled value="">Select an employee</option>
          <option v-for="employee in employees" :key="employee.id" :value="employee.id">
            {{ employee.name }}
          </option>
        </select>
      </div>

      <div class="form-group">
        <label for="reason">Reason</label>
        <input type="text" id="reason" v-model="form.reason" placeholder="Enter reason" required />
      </div>

    <div class="form-group">
        <label for="startTime">Start Time</label>
        <input type="datetime-local" id="startTime" v-model="form.startTime" required />
    </div>

    <div class="form-group">
        <label for="endTime">End Time</label>
        <input type="datetime-local" id="endTime" v-model="form.endTime" required />
    </div>


      <div class="form-actions">
        <button type="submit">Save</button>
      </div>

      <div v-if="message" class="message">{{ message }}</div>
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

/* Form container */
.profile-form {
  background-color: var(--color-bg-dark);
  color: var(--color-primary);
  padding: 2rem;
  border-radius: 10px;
  width: 350px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.5);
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
  font-size: 0.9rem;
}

.form-group input:focus {
  outline: 2px solid var(--color-primary);
}

.form-group select {
  padding: 0.5rem;
  border-radius: 5px;
  border: none;
  background-color: var(--color-bg-hover);
  color: var(--color-primary);
  font-size: 0.9rem;
  line-height: 1.2;
  -webkit-appearance: none;
  -moz-appearance: none;
  appearance: none;
  padding-right: 1.5rem; /* space for arrow */
  background-repeat: no-repeat;
  background-position: right 0.5rem center;
  background-size: 0.65rem auto;
  transition: outline 0.2s ease, background-color 0.2s ease;
}

.form-group select:focus {
  outline: 2px solid var(--color-primary);
  background-color: var(--color-bg-hover);
}

.form-group select:hover {
  cursor: pointer;
}

.form-group option {
  background-color: var(--color-bg-dark);
  color: var(--color-primary);
  padding: 0.5rem;
}

/* Form buttons */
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

/* Message below form */
.message {
  margin-top: 1rem;
  color: var(--color-primary);
  font-weight: bold;
  text-align: center;
}
</style>
