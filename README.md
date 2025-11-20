# Calendar App

## Project Introduction / Purpose

This application allows organizations to manage employee schedules, assign shifts, and visualize work hours on a calendar. It streamlines shift management and provides employees and managers with a clear overview of schedules.

---

## Technology Stack

### Frontend
- **Vue 3** (Composition API, `<script setup>`)
- **Vite** (development & build tool)
- **CSS** (custom styling)
- **lucide-vue-next** (icons)
- **Axios** (HTTP client)
- **npm** (dependency and script management)

### Backend
- **Java 21**
- **Spring Boot**
- **Spring Security + JWT** (authentication)
- **Spring Data JPA** (database repository)
- **REST API**
- **Gradle** (build system and dependencies)

### Database
- **PostgreSQL**
- **Docker** (database container)

### DevOps / Deployment
- **Docker** (backend and database containers)
- **GitLab repository**
- **GitLab CI/CD Pipeline** (automated deployment)
- Backend runs on a server inside a **Docker container**

---

## Prerequisites / Requirements

### Backend
- Java 21
- Docker + Docker Compose
- Gradle (optional, wrapper included)

### Frontend
- Node.js (v18+ recommended)
- npm

### Common
- Git
- Internet connection for fetching dependencies

---

## How to Run the Application

### Backend

Navigate to backend folder and type `docker compose up`

### Frontend

Use `npm install` in the frontend folder to download dependencies

To run the application use `npm run dev` in the frontend folder
