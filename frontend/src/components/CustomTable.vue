<script setup>
import { defineProps } from 'vue'

const props = defineProps({
  columns: { type: Array, required: true },
  rows: { type: Array, required: true }
})
</script>

<template>
  <div class="table-wrapper">
    <table class="table">
      <thead>
        <tr>
          <th v-for="col in columns" :key="col.key">{{ col.label }}</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in rows" :key="row.id">
          <td v-for="col in columns" :key="col.key">

            <!-- Link -->
            <span v-if="col.link">
              <router-link :to="col.link(row)" class="link">
                {{ col.linkLabel || 'View' }}
              </router-link>
            </span>

            <!-- Action -->
            <span v-else-if="col.action">
              <button class="link" @click="col.action(row)">
                {{ col.actionLabel || 'Action' }}
              </button>
            </span>

            <!-- Custom button (delete, etc.) -->
            <span v-else-if="col.button">
              <button class="danger" @click="col.button(row)">
                {{ col.buttonLabel || 'Button' }}
              </button>
            </span>

            <!-- Formatting -->
            <span v-else-if="col.format">
              {{ col.format(row[col.key]) }}
            </span>

            <span v-else>
              {{ row[col.key] }}
            </span>

          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.table-wrapper {
  display: flex;
  justify-content: center;
  padding: 2rem;
}

.table {
  border-collapse: collapse;
  width: 80%;
  background-color: var(--color-bg-dark);
  color: var(--color-primary);
  font-family: sans-serif;
  text-align: left;
  box-shadow: 0 0 10px rgba(0,0,0,0.3);
}

.table th, .table td {
  padding: 0.75rem 1rem;
  border-bottom: 1px solid #333;
}

.table th {
  background-color: #222;
  font-weight: bold;
}

.table tr:hover {
  background-color: var(--color-bg-secondary);
}

.link {
  color: var(--color-primary);
  text-decoration: none;
  transition: 0.3s;
  align-items: center;
}

.link:hover {
  text-decoration: underline;
}

button.link {
  background: none;
  border: none;
  padding: 0;
  font: inherit;
  color: var(--color-primary);
  cursor: pointer;
}

button.link:hover {
  color: var(--color-primary-dark);
  text-decoration: underline;
}

button.danger {
  background: none;
  border: none;
  padding: 0;
  font: inherit;
  cursor: pointer;

  color: var(--color-primary); 
  transition: color 0.2s ease;
}

button.danger:hover {
  color: var(--color-primary);
  text-decoration: underline;
}

button.danger:focus {
  outline: none;
  text-decoration: underline;
}

.table tr:hover button.danger {
  color: #ff5c5c;
}
</style>
