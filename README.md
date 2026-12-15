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
├── database/script_bd.sql           script de la base de datos MySQL
├── docs/capturas/                   capturas de la aplicación, la API y MySQL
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

Abre y ejecuta en MySQL Workbench el script [`database/script_bd.sql`](database/script_bd.sql).
Crea la base, el usuario de la aplicación, las tablas y los estudiantes de ejemplo. Su parte principal es:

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

### Inicio de sesión
![Login](docs/capturas/01-login.png)

### Tabla de estudiantes (datos leídos desde MySQL)
![Tabla de estudiantes](docs/capturas/17-app-tabla-mysql.png)

### Registrar un estudiante
![Formulario de registro](docs/capturas/18-app-registro-estudiante.png)

![Estudiante registrado](docs/capturas/19-app-estudiante-registrado.png)

### Validaciones y duplicados
![Validaciones del formulario](docs/capturas/07-formulario-validacion.png)

![DNI duplicado](docs/capturas/10-dni-duplicado.png)

### Editar y eliminar
![Editar estudiante](docs/capturas/11-editar-estudiante.png)

![Confirmar eliminación](docs/capturas/13-confirmar-eliminacion.png)

### Sesión expirada (token inválido)
![Sesión expirada](docs/capturas/15-sesion-expirada.png)

### Diseño responsivo
<img src="docs/capturas/16-responsive-celular.png" alt="Vista en celular" width="300">

### MySQL: tabla estudiantes en Workbench
![MySQL Workbench](docs/capturas/20-mysql-workbench-estudiantes.png)

### MySQL: contraseñas cifradas con BCrypt y estructura de la tabla
![Usuarios con BCrypt](docs/capturas/23-mysql-usuarios-bcrypt.png)

### API: login con JWT y acceso a /students
![Login con JWT](docs/capturas/22-api-login-token.png)

### API: acceso sin token (401)
![Acceso sin token](docs/capturas/21-api-sin-token-401.png)

### Pruebas automáticas del backend
![Pruebas](docs/capturas/24-pruebas-backend.png)

Todas las capturas están en [`docs/capturas`](docs/capturas).
