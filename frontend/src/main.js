import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import apiClient from "@/services/api.js";

const app = createApp(App)

app.use(router)

app.mount('#app')

const token = localStorage.getItem("user-token")
if (token) {
    apiClient.defaults.headers.common['Authorization'] = `Bearer ${token}`
}

