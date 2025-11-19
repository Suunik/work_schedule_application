<script setup>
import EmployeeProfileForm from '@/components/profile/EmployeeProfileForm.vue'
import OrganizationProfileForm from '@/components/profile/OrganizationProfileForm.vue'
import { jwtDecode } from "jwt-decode";
import router from "@/router/index.js";

const token = localStorage.getItem("user-token")

if (!token) {
  router.push("/login")
}

const decoded = jwtDecode(token)
const role = decoded["role"]
</script>

<template>
  <div>
    <h2>Profile</h2>
    <EmployeeProfileForm v-if="role === 'employee'" />
    <OrganizationProfileForm v-else-if="role === 'organization'" />
  </div>
</template>