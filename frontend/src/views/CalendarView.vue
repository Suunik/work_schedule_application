<script setup>
import FullCalendar from '@fullcalendar/vue3'
import timeGridPlugin from '@fullcalendar/timegrid'
import dayGridPlugin from '@fullcalendar/daygrid'
import '@fullcalendar/core/locales-all.js'
import "@/assets/formGroup.css"

import { fetchCalendarEvents } from '@/services/calendarService'
import {getDecodedToken, getOrganizationId} from "@/services/auth.js";
import {onMounted, ref} from "vue";
import apiClient from "@/services/api.js";

const employeeId = getDecodedToken()["userId"]
const calendarRef = ref(null)
const user = getDecodedToken()
const isOrganizationView = user["role"] === "organization"

const form = ref({
  employeeId: ""
})
const employees = ref([])

const props = defineProps({
  scheduleId: {
    type: [Number, String],
    required: false
  }
})

onMounted(async () => {
  if (isOrganizationView) {
    const res = await apiClient.get("/employees", {
      params: {
        organizationId: getOrganizationId()
      }
    })
    employees.value = res.data
    calendarRef.value?.getApi().refetchEvents() // Force calendar to reload events
  }
})

async function loadEvents(info, success, failure) {
  try {
    const employeesMap = {};
    employees.value.forEach(e => {
      employeesMap[e.id] = e.name;
    });

    let ids;

    if (isOrganizationView) {
      ids = form.value.employeeId 
        ? [form.value.employeeId] 
        : employees.value.map(e => e.id)
    } else {
      ids = [employeeId]
    }

    const events = await fetchCalendarEvents(ids, employeesMap, props.scheduleId);
    success(events);
  } catch (e) {
    failure(e);
  }
}


const calendarOptions = {
  plugins: [timeGridPlugin, dayGridPlugin],
  initialView: 'timeGridWeek',
  locale: "en-GB",
  headerToolbar: {
    right: 'timeGridWeek,dayGridMonth today,prev,next',
  },

  slotLabelFormat: {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  },

  eventTimeFormat: {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  },
  displayEventEnd: true,

  height: 700,
  expandRows: true,

  scrollTime: '08:00:00',
  nowIndicator: true,
  events: loadEvents,
  firstDay: 1
}
</script>

<template>
  <div v-if="isOrganizationView" class="form-group">
    <label for="employee">Select Employee</label>
    <select id="employee" v-model="form.employeeId" class="form-control" @change="calendarRef?.getApi().refetchEvents()">
      <option value="">All Employees</option>
      <option v-for="employee in employees" :key="employee.id" :value="employee.id">
        {{ employee.name }}
      </option>
    </select>
  </div>
  <FullCalendar ref="calendarRef" :options="calendarOptions" />
</template>

<style scoped>
  .form-group {
    margin-bottom: 2rem;
  }
</style>