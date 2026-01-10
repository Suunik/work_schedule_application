<script setup>
import WorkExemptionForm from '@/components/WorkExemptionForm.vue';
import { getRole } from "@/services/auth.js";

const role = getRole()
</script>

<template>
  <div>
    <WorkExemptionForm :variant="role" />
  </div>
</template>
