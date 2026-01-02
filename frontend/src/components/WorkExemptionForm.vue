<script setup>
import { ref, onMounted } from 'vue';
import apiClient from '@/services/api';
import { getDecodedToken } from "@/services/auth.js";
import "@/assets/formGroup.css"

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

const decoded = getDecodedToken()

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

/* Message below form */
.message {
  margin-top: 1rem;
  color: var(--color-primary);
  font-weight: bold;
  text-align: center;
}
</style>
