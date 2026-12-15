# Gestión de Estudiantes — Evaluación Final DAW (Unidad II)

Aplicación web full stack con **autenticación JWT** y **CRUD de estudiantes**.

- **Backend:** Java 17 · Spring Boot 4 · Spring Security · Spring Data JPA · MySQL · jjwt
- **Frontend:** React 19 · Vite · Axios · CSS responsivo

**Curso:** Desarrollo de Aplicaciones Web — Universidad Nacional del Centro del Perú
**Docente:** Dr. Jaime Suasnábar Terrel
**Autor:** Juan Carlos Chahuayo Martinez

## Estructura

```
evaluacion-final-estudiantes/
├── backend/                         API REST Spring Boot
│   └── src/main/java/pe/edu/uncp/estudiantes/
│       ├── auth/          POST /register y POST /login
│       ├── security/      generación y validación del JWT, filtro, respuesta 401
│       ├── config/        Spring Security, CORS, BCrypt, datos de demostración
│       ├── estudiante/    entidad, repositorio, DTOs, servicio y controlador /students
│       ├── usuario/       entidad Usuario y repositorio
│       └── error/         manejo global de errores en JSON
└── frontend/                        SPA en React
    └── src/
        ├── api/           cliente Axios (JWT en LocalStorage) y servicios
        ├── context/       sesión del usuario
        ├── components/    tabla, formulario, modal, avisos, barra
        └── pages/         login/registro y estudiantes
```

## Requisitos

- Java 17 o superior (Maven viene incluido con `mvnw`)
- Node.js 20 o superior
- MySQL 8

## 1. Base de datos

En MySQL Workbench ejecuta:

```sql
CREATE DATABASE IF NOT EXISTS evaluacion_final_daw CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'daw_app'@'localhost' IDENTIFIED BY 'DawExamen2026!';
CREATE USER IF NOT EXISTS 'daw_app'@'127.0.0.1' IDENTIFIED BY 'DawExamen2026!';
GRANT ALL PRIVILEGES ON evaluacion_final_daw.* TO 'daw_app'@'localhost';
GRANT ALL PRIVILEGES ON evaluacion_final_daw.* TO 'daw_app'@'127.0.0.1';
FLUSH PRIVILEGES;
```

Las tablas `usuarios` y `estudiantes` las crea Hibernate al iniciar (`ddl-auto=update`).

## 2. Backend

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

La API queda en **http://localhost:8081**. Al primer inicio se crea el usuario de demostración
**admin / Admin2026** y 8 estudiantes de ejemplo.

Variables de entorno opcionales:

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/evaluacion_final_daw?...` |
| `DB_USERNAME` / `DB_PASSWORD` | `daw_app` / `DawExamen2026!` |
| `PORT` | `8081` |
| `JWT_SECRET` | clave de desarrollo (cámbiala en producción, mínimo 32 caracteres) |
| `JWT_EXPIRATION_MINUTES` | `120` |
| `CORS_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` |
| `SEED_DATA` | `true` |

Pruebas (usan H2 en memoria, no tocan MySQL):

```bash
./mvnw test
```

## 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Abre **http://localhost:5173**. Si el backend está en otra URL, crea `frontend/.env` a partir de `.env.example`.

## Endpoints

| Método | Ruta | Protegido | Descripción |
|---|---|---|---|
| POST | `/register` | No | Registra un usuario (contraseña con BCrypt) |
| POST | `/login` | No | Devuelve el token JWT |
| GET | `/students?q=` | JWT | Lista estudiantes (búsqueda opcional) |
| GET | `/students/{id}` | JWT | Obtiene un estudiante |
| POST | `/students` | JWT | Registra un estudiante |
| PUT | `/students/{id}` | JWT | Actualiza un estudiante |
| DELETE | `/students/{id}` | JWT | Elimina un estudiante |

Las rutas protegidas requieren la cabecera `Authorization: Bearer <token>`.
Errores en JSON: 400 (datos inválidos, con el detalle por campo), 401 (sin token o token vencido),
404 (no existe), 409 (código, DNI o correo duplicado).

## Funcionalidades del frontend

- Login y registro de usuarios; el JWT se guarda en LocalStorage y Axios lo envía en cada petición.
- Si el token vence, la sesión se cierra sola y se vuelve al login.
- Tabla de estudiantes con búsqueda por código, DNI, nombre o carrera.
- Formulario para registrar y editar, con validación en el navegador y en el servidor.
- Eliminación con confirmación y avisos del resultado.
- Diseño responsivo: en celular la tabla se muestra como tarjetas.

## Capturas

Ver la carpeta [`docs/capturas`](docs/capturas).
