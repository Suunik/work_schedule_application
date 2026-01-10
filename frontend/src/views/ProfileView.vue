<script setup>
import ProfileForm from '../components/profile/ProfileForm.vue';
import router from "@/router/index.js";
import { getRole, getToken } from "@/services/auth.js";

const token = getToken()
if (!token) {
  router.push("/login");
}

const role = getRole()

const orgFields = [
  { key: "name", label: "Organization Name", type: "text" },
  { key: "address", label: "Address", type: "text" },
  { key: "password", label: "Password", type: "password" },
];

const empFields = [
  { key: "name", label: "Name", type: "text" },
  { key: "username", label: "Username", type: "text" },
  { key: "organizationId", label: "Organization ID", type: "text", disabled: true },
  { key: "password", label: "Password", type: "password" },
];
</script>

<template>
  <ProfileForm
    v-if="role === 'organization'"
    api-base="organizations"
    id-field="organizationId"
    :fields="orgFields"
  />
  <ProfileForm
    v-if="role === 'employee'"
    api-base="employees"
    id-field="userId"
    :fields="empFields"
  />
</template>
