<script setup>
import AddShiftForm from "@/components/AddShiftForm.vue";
import { getRole } from "@/services/auth.js";

const role = getRole()
</script>

<template>
  <div>
    <AddShiftForm :variant="role" />
  </div>
</template>