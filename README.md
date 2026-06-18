# Plataforma Educativa — Spring Boot REST API

API RESTful para gestión de cursos, lecciones, evaluaciones, progreso y certificados.

## Tech Stack

- Java 21
- Spring Boot 3.4.1 (Web, Security, Data JPA)
- JWT (jjwt 0.12.5) — autenticación stateless
- H2 (base de datos en memoria)
- Swagger / OpenAPI (springdoc 2.8.1)
- Google OAuth2 (google-api-client)
- Maven

## Requisitos

- Java 21+
- Maven 3.x

## Instalación y ejecución

```bash
mvn clean install
mvn spring-boot:run
```

La API se levanta en `http://localhost:8080`.

Swagger UI: `http://localhost:8080/swagger-ui.html`
Consola H2: `http://localhost:8080/h2-console`

## Autenticación

### JWT Stateless

Toda ruta `/api/**` (excepto `/api/auth/**` y `GET /api/courses/**`) requiere token JWT en header:

```
Authorization: Bearer <token>
```

### Endpoints de autenticación

| Método | Endpoint | Auth | Descripción |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | ❌ | Registro: `{ name, email, password, confirmPassword }` |
| POST | `/api/auth/login` | ❌ | Login: `{ email, password }` → JWT |
| POST | `/api/auth/google` | ❌ | Google login: `{ idToken }` → JWT |
| GET | `/api/auth/me` | ✅ | Usuario autenticado |

### Google OAuth2

1. Crea credenciales OAuth 2.0 en [Google Cloud Console](https://console.cloud.google.com)
2. Copia `.env.example` a `.env` y configura:
   ```
   GOOGLE_CLIENT_ID=tu-client-id
   GOOGLE_CLIENT_SECRET=tu-client-secret
   ```
3. El frontend obtiene un `idToken` de Google y lo envía a `POST /api/auth/google`
4. El backend valida el token con `GoogleIdTokenVerifier` y responde con un JWT propio

## Endpoints API

### Cursos (público)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/courses` | Listar todos los cursos |
| GET | `/api/courses/{id}` | Detalle de curso |
| GET | `/api/courses/{id}/lessons` | Lecciones de un curso |
| GET | `/api/courses/{id}/quizzes` | Evaluaciones de un curso |

### Dashboard (requiere JWT)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/dashboard/home` | Cursos inscritos + disponibles con progreso |
| GET | `/api/dashboard/progress` | Progreso detallado por curso |
| GET | `/api/dashboard/certificates` | Certificados del usuario |

### Carrito (requiere JWT)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/cart/checkout` | Procesar compra: `{ items: [{ courseId, title, price }] }` |

### Progreso (requiere JWT)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/progress/complete` | Marcar lección/quiz completado: `{ lessonId? | quizId? }` |
| GET | `/api/progress` | Todos los progresos |
| GET | `/api/progress/{id}` | Progreso por ID |

### CRUD Protegido (requiere JWT)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET/POST/PUT/DELETE | `/api/courses/**` | CRUD cursos |
| GET/POST/PUT/DELETE | `/api/lessons/**` | CRUD lecciones |
| GET/POST/PUT/DELETE | `/api/quizzes/**` | CRUD evaluaciones |
| GET/POST/PUT/DELETE | `/api/users/**` | CRUD usuarios |
| GET/POST/PUT/DELETE | `/api/certificates/**` | CRUD certificados |
| GET/POST/PUT/DELETE | `/api/progress/**` | CRUD progreso |

## Estructura del proyecto

```
src/main/java/com/edu/plataforma/
├── config/           → WebConfig (CORS), OpenApiConfig
├── controller/       → REST controllers
├── data/             → DataLoader (mock data inicial)
├── dto/              → Request/Response DTOs
├── filter/           → JwtAuthenticationFilter
├── handler/          → JwtAuthenticationEntryPoint
├── model/            → Entidades JPA
├── repository/       → JPA Repositories
├── security/         → SecurityConfig
├── service/          → Lógica de negocio
└── util/             → JwtUtil, JwtProperties
```

## Datos de prueba

Al iniciar, `DataLoader` crea automáticamente:

- **Admin**: admin@plataforma.com / admin123
- **Estudiante**: user@emai.com / user123
- **Cursos**: Java, Spring Boot, TypeScript (con lecciones y quizzes)
- **Progreso mock**: usuario con 1 lección completada

## Licencia

MIT
