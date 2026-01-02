<script setup>
import FullCalendar from '@fullcalendar/vue3'
import timeGridPlugin from '@fullcalendar/timegrid'
import dayGridPlugin from '@fullcalendar/daygrid'
import '@fullcalendar/core/locales-all.js'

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

  height: 700,
  expandRows: true,

  scrollTime: '08:00:00',
  nowIndicator: true,
  events: loadEvents,
  firstDay: 1
}
</script>

<template>
  <FullCalendar :options="calendarOptions" />
</template>