<script setup>
import { ref, onMounted } from "vue";
import apiClient from "@/services/api";
import { getDecodedToken, getToken, logOut } from "@/services/auth.js";

// Destructure props for easier access
const props = defineProps({
  apiBase: { type: String, required: true },
  idField: { type: String, required: true },
  fields: { type: Array, required: true }
});

const { apiBase, idField, fields } = props;

const form = ref({});
const original = ref({});
const loading = ref(true);
const message = ref('');
const passwordConfirm = ref("")

const token = getToken()
if (!token) {
  globalThis.location.href = "/login";
}

const decoded = getDecodedToken()
const id = decoded[idField];

fields.forEach(f => {
  form.value[f.key] = "";
});

const fetchProfile = async () => {
  try {
    const response = await apiClient.get(`/${apiBase}/me`);
    form.value = { ...form.value, ...response.data }; // merge to preserve keys
    Object.assign(form.value, {
      ...response,
      password: ""
    });

    original.value = { ...form.value };
  } catch (error) {
    console.error("Failed to fetch data:", error)
    message.value = `Error fetching ${apiBase.slice(0, -1)} data.`;
  } finally {
    loading.value = false;
  }
};

const updateProfile = async () => {
  try {
    const payload = { ...form.value }
    if (!payload.password) delete payload.password;
    if (payload.password !== passwordConfirm.value && payload.password) {
      message.value = "Passwords must be the same"
      return
    }
    await apiClient.patch(`/${apiBase}/${id}`, payload);
    message.value = "Profile updated successfully!";
    original.value = { ...form.value };
    globalThis.location.reload()
  } catch (error) {
    console.error("Failed to update profile:", error)
    message.value = error.response?.data?.message ||
        `Failed to update ${apiBase.slice(0, -1)}.`;
  }
};

const resetForm = () => {
  form.value = { ...original.value };
  message.value = '';
};

onMounted(fetchProfile);
</script>

<template>
  <div class="profile-wrapper">
    <form v-if="!loading" @submit.prevent="updateProfile" class="profile-form">
      <div v-for="field in fields" :key="field.key" class="form-group">
        <label :for="field.key">{{ field.label }}:</label>
        <input
          v-model="form[field.key]"
          :type="field.type || 'text'"
          :id="field.key"
          :disabled="field.disabled || false"
        />
      </div>
      <div class="form-group" v-if="form.password">
        <label :for="'passwordConfirm'">Retype password:</label>
        <input
            type="password"
            id="passwordConfirm"
            v-model="passwordConfirm"
            required
        />
      </div>

      <div class="form-actions">
        <button type="button" @click="resetForm">Reset</button>
        <button type="submit">Save changes</button>
        <button type="button" @click="logOut">Log out</button>
      </div>

      <p v-if="message" class="message">{{ message }}</p>
    </form>

    <div v-else>Loading profile...</div>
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
  background-color: #1a1a1a;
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
  gap: 0.5rem;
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
