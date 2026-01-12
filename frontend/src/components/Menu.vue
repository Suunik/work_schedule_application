<script setup>
import { Home, Users, Calendar, Info, LogIn, User, UserPlus, LogOut, Mail, PlusCircle, Clock, ClipboardList, List } from "lucide-vue-next";
import { logOut, getToken, getRole } from "@/services/auth.js";

const token = getToken()
const role = getRole()
</script>

<template>
  <aside class="menu">
    <ul>

      <li>
        <a href="/">
          <Home class="icon"/>
          <span class="label">Home</span>
        </a>
      </li>

      <li v-if="!token">
        <a href="/login">
          <LogIn class="icon" />
          <span class="label">Log in</span>
        </a>
      </li>

      <li v-if="token">
        <a href="/calendar">
          <Calendar class="icon" />
          <span class="label">Calendar</span>
        </a>
      </li>

      <li v-if="token && role === 'organization'">
        <a href="/employees">
          <Users class="icon" />
          <span class="label">Employees</span>
        </a>
      </li>

      <li v-if="token && role === 'organization'">
        <a href="/schedules">
          <List class="icon" />
          <span class="label">Schedules</span>
        </a>
      </li>

      <li v-if="token && role === 'organization'">
        <a href="/add-shift">
          <Clock class="icon" />
          <span class="label">Add Shift</span>
        </a>
      </li>

      <li v-if="token && role === 'organization'">
        <a href="/add-schedule">
          <ClipboardList class="icon" />
          <span class="label">Add Schedule</span>
        </a>
      </li>

      <li v-if="token">
        <a href="/add-work-exemption">
          <PlusCircle class="icon" />
          <span class="label">Add exemption</span>
        </a>
      </li>

      <li v-if="token && role === 'organization'">
        <a href="/add-employee">
          <UserPlus class="icon" />
          <span class="label">Add Employee</span>
        </a>
      </li>

      <li v-if="token">
        <a href="/profile">
          <User class="icon" />
          <span class="label">Profile</span>
        </a>
      </li>

      <li v-if="token && role === 'employee'">
        <a href="/organization-requests">
          <Mail class="icon" />
          <span class="label">Requests</span>
        </a>
      </li>

      <li>
        <a href="/about">
           <Info class="icon" />
          <span class="label">About</span>
        </a>
      </li>

      <li v-if="token">
        <a href="#" @click.prevent="logOut">
          <LogOut class="icon" />
          <span class="label">Logout</span>
        </a>
      </li>

    </ul>
  </aside>
</template>

<style scoped>
.menu {
  width: 60px;
  background-color: var(--color-bg-dark);
  overflow: hidden;
  transition: width 0.2s ease;
}

.menu:hover {
  width: 200px;
}

.menu:not(:hover) .icon {
    size: 100%;
}

ul {
  list-style: none;
  margin: 0;
  padding: 0;
}

a {
  display: flex;
  align-items: center;
  padding: 1rem;
  gap: 1rem;
  color: var(--color-primary);
  text-decoration: none;
  transition: background-color 0.2s;
  white-space: nowrap;
}

a:hover {
  background-color: var(--color-bg-hover);
}

.icon {
  font-size: 2rem;
  min-width: 2.2rem;
  text-align: center;
}

.menu .label {
  opacity: 0;
  width: 0;
  overflow: hidden;
  transition: opacity 0.15s ease, width 0.15s ease;
}

.menu:hover .label {
  opacity: 1;
  width: auto;
}
</style>
