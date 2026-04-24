# MindLoop Campus - Backend Spring Boot

Backend REST para MindLoop Campus usando Java 21, Spring Boot, Spring Security + JWT, Spring Data JPA y H2.

## Requisitos

- JDK 21
- Maven 3.9 o superior
- IntelliJ IDEA o VS Code
- Postman

## Ejecutar

```bash
mvn spring-boot:run
```

La API queda en:

```text
http://localhost:8080
```

Consola H2:

```text
http://localhost:8080/h2-console
```

Datos H2:

```text
JDBC URL: jdbc:h2:mem:mindloopdb
User: sa
Password: dejar vacío
```

## Usuarios demo

```text
ADMIN
email: admin@mindloop.edu
password: admin123

STUDENT
email: estudiante@mindloop.edu
password: student123

PROFESSIONAL
email: profesional@mindloop.edu
password: pro12345
```

## Flujo rápido para Postman

1. Login estudiante:

```http
POST /api/auth/login
```

```json
{
  "email": "estudiante@mindloop.edu",
  "password": "student123"
}
```

2. Copiar el token de respuesta.

3. En los demás endpoints usar:

```text
Authorization: Bearer TU_TOKEN
```

4. Crear chequeo diario:

```http
POST /api/daily-checks
```

```json
{
  "moodScore": 2,
  "stressLevel": 5,
  "sleepQuality": 2,
  "energyLevel": 2,
  "isolationLevel": 4,
  "academicPressure": 5,
  "freeText": "Estoy agotado y tengo miedo de perder el semestre"
}
```

5. Login profesional y generar resumen semanal:

```http
POST /api/weekly-summaries/generate/1
```

6. Ver alertas:

```http
GET /api/alerts
```

## Endpoints principales

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`

### Estudiantes

- `GET /api/students`
- `GET /api/students/{id}`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`

### Chequeos diarios

- `POST /api/daily-checks`
- `GET /api/daily-checks/me`
- `GET /api/daily-checks/student/{studentId}`
- `GET /api/daily-checks/week/{studentId}`

### Resúmenes semanales

- `POST /api/weekly-summaries/generate/{studentId}`
- `GET /api/weekly-summaries/me`
- `GET /api/weekly-summaries/{id}`
- `GET /api/weekly-summaries/risk/high`

### Alertas

- `GET /api/alerts`
- `GET /api/alerts/{id}`
- `PATCH /api/alerts/{id}/assign/{professionalId}`
- `PATCH /api/alerts/{id}/status`
- `DELETE /api/alerts/{id}`

### Intervenciones

- `POST /api/interventions`
- `GET /api/interventions/alert/{alertId}`
- `PUT /api/interventions/{id}`

### Recursos de apoyo

- `POST /api/resources`
- `GET /api/resources`
- `GET /api/resources/risk/{riskLevel}`
- `PUT /api/resources/{id}`
- `DELETE /api/resources/{id}`

### AI

- `POST /api/ai/analyze-daily-check`
- `POST /api/ai/generate-weekly-plan/{studentId}`
- `GET /api/ai/risk-patterns/{studentId}`

## Valores enum útiles

```text
Roles: ADMIN, STUDENT, PROFESSIONAL
RiskLevel: BAJO, MEDIO, ALTO, CRITICO
AlertStatus: PENDIENTE, EN_PROCESO, CERRADA
ResourceType: VIDEO, GUIA, CONTACTO, ACTIVIDAD
AcademicStatus: ACTIVO, EN_SEGUIMIENTO, RETIRADO
```
