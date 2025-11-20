<script setup>
import ProfileForm from '../components/profile/ProfileForm.vue';
import { jwtDecode } from "jwt-decode";
import router from "@/router/index.js";

const token = localStorage.getItem("user-token");
if (!token) {
  router.push("/login");
}

const decoded = jwtDecode(token);
const role = decoded["role"];

const orgFields = [
  { key: "name", label: "Organization Name", type: "text" },
  { key: "address", label: "Address", type: "text" },
  { key: "password", label: "Password", type: "password" },
];

const empFields = [
  { key: "name", label: "Name", type: "text" },
  { key: "username", label: "Username", type: "text" },
  { key: "organizationId", label: "Organization ID", type: "text" },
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
