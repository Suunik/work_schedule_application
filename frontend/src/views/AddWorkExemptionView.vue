<script setup>
import WorkExemptionForm from '@/components/WorkExemptionForm.vue';
import { jwtDecode } from 'jwt-decode';

const token = localStorage.getItem('user-token');
const decoded = jwtDecode(token);
const role = decoded['role'];
</script>

<template>
  <div>
    <WorkExemptionForm :variant="role" />
  </div>
</template>
