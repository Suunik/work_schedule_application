<script setup>
import FullCalendar from '@fullcalendar/vue3'
import timeGridPlugin from '@fullcalendar/timegrid'
import dayGridPlugin from '@fullcalendar/daygrid'

import { fetchCalendarEvents } from '@/services/calendarService'
import { getDecodedToken } from "@/services/auth.js";

const employeeId = getDecodedToken()["userId"]

async function loadEvents(info, success, failure) {
  try {
    const events = await fetchCalendarEvents(employeeId, info)
    success(events)
  } catch (e) {
    failure(e)
  }
}

const calendarOptions = {
  plugins: [timeGridPlugin, dayGridPlugin],
  initialView: 'timeGridWeek',
  headerToolbar: {
    left: 'today',
    center: 'title',
    right: 'prev,next',
  },

  height: 700,
  expandRows: true,

  scrollTime: '08:00:00',
  nowIndicator: true,
  events: loadEvents
}
</script>

<template>
  <FullCalendar :options="calendarOptions" />
</template>