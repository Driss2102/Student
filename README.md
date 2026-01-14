# Internship Management System

A full-stack application for managing internships at an engineering school.

## Features

- **Multi-role Authentication**: Admin, Teacher, and Student roles with JWT authentication
- **Internship Management**: Full CRUD operations with workflow states (Draft → Pending → Validated/Refused)
- **File Upload**: PDF report upload and download functionality
- **Dashboard**: Role-based dashboard with statistics and charts
- **Department Management**: Manage departments/filieres
- **User Management**: Admin can manage all users

## Tech Stack

### Backend
- Spring Boot 3.x
- Spring Security with JWT
- Google Cloud Firestore
- Swagger/OpenAPI documentation

### Frontend
- React 18
- Vite (build tool)
- Tailwind CSS
- React Router v6
- Chart.js
- Axios

## Prerequisites

- Java 17 or higher
- Node.js 18 or higher
- npm or yarn
- Google Cloud Project with Firestore enabled
- Firebase Service Account credentials

## Setup

### Backend Setup

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Set up environment variables (or modify application.properties):
   ```bash
   export GCP_PROJECT_ID=your-project-id
   export JWT_SECRET=your-super-secret-jwt-key
   export GOOGLE_APPLICATION_CREDENTIALS=/path/to/service-account.json
   ```

3. Build and run:
   ```bash
   ./mvnw spring-boot:run
   ```

The backend will start on `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start development server:
   ```bash
   npm run dev
   ```

The frontend will start on `http://localhost:5173`

## API Documentation

Access Swagger UI at: `http://localhost:8080/swagger-ui.html`

## Project Structure

```
├── backend/
│   ├── src/main/java/com/efm/internship/
│   │   ├── config/           # Configuration classes
│   │   ├── controller/       # REST controllers
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── entity/           # Domain entities
│   │   ├── exception/        # Exception handling
│   │   ├── repository/       # Firestore repositories
│   │   ├── security/         # JWT & Spring Security
│   │   └── service/          # Business logic
│   └── src/main/resources/
│       └── application.properties
│
├── frontend/
│   ├── src/
│   │   ├── components/       # Reusable UI components
│   │   ├── context/          # React Context (Auth)
│   │   ├── pages/            # Page components
│   │   ├── services/         # API services
│   │   ├── App.jsx           # Main App with routing
│   │   └── main.jsx          # Entry point
│   └── package.json
│
└── README.md
```

## User Roles

### Admin
- Full access to all features
- Manage users and departments
- View all internships
- Validate or refuse internships

### Teacher
- View internships of assigned departments
- Validate or refuse pending internships
- View statistics for assigned departments

### Student
- Create and manage own internships
- Upload PDF reports
- View own internship status and history

## Internship Workflow

1. **DRAFT** - Student creates internship (can edit/delete)
2. **PENDING** - Student submits for validation
3. **VALIDATED** - Teacher/Admin approves
4. **REFUSED** - Teacher/Admin rejects (with comment)

## License

MIT
