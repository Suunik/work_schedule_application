<script setup>
import FullCalendar from '@fullcalendar/vue3'
import timeGridPlugin from '@fullcalendar/timegrid'
import dayGridPlugin from '@fullcalendar/daygrid'
import '@fullcalendar/core/locales-all.js'
import "@/assets/formGroup.css"

import { fetchCalendarEvents } from '@/services/calendarService'
import {getDecodedToken, getOrganizationId} from "@/services/auth.js";
import {onMounted, ref, watch} from "vue";
import apiClient from "@/services/api.js";

const employeeId = getDecodedToken()["userId"]
const calendarRef = ref(null)
const user = getDecodedToken()
const isOrganizationView = user["role"] === "organization"

const form = ref({
  employeeId: ""
})
const employees = ref([])
const selectedEmployeeIds = ref([])

onMounted(async () => {
  if (isOrganizationView) {
    const organizationId = getOrganizationId()
    const res = await apiClient.get("/employees", {
      params: {
        organizationId
      }
    })
    employees.value = res.data
    selectedEmployeeIds.value = employees.value.map(e => e.id)
  } else {
    selectedEmployeeIds.value = [user["userId"]]
  }
})

watch(() => form.value.employeeId, async (newVal) => {
  if (!calendarRef.value) return

  if (newVal) {
    selectedEmployeeIds.value = [newVal]
  } else {
    selectedEmployeeIds.value = employees.value.map(e => e.id)
  }
  const employeesMap = {}
  employees.value.forEach(e => {
    employeesMap[e.id] = e.name;
  });

  const events = await fetchCalendarEvents(selectedEmployeeIds.value, employeesMap)
  const calendarApi = calendarRef.value.getApi()
  calendarApi.removeAllEvents()
  calendarApi.addEventSource(events)
})

async function loadEvents(info, success, failure) {
  try {
    const employeesMap = {};
    employees.value.forEach(e => {
      employeesMap[e.id] = e.name;
    });

    let ids;

    if (isOrganizationView) {
      if (form.value.employeeId) {
        ids = [form.value.employeeId];
      } else {
        ids = employees.value.map(e => e.id);
      }
    } else {
      ids = [employeeId];
    }

    const events = await fetchCalendarEvents(ids, employeesMap);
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
    <select id="employee" v-model="form.employeeId" class="form-control">
      <option value="">All Employees</option>
      <option v-for="employee in employees" :key="employeeId" :value="employee.id">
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