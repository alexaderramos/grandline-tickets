# Grand Line - Sistema de Gestión de Tickets

Sistema fullstack para gestión de tickets de soporte técnico desarrollado para Grand Line SAC.

## 🛠️ Stack Tecnológico

### Backend
- **Java 17** + **Spring Boot 3.2**
- Spring Security + JWT
- Spring Data JPA
- MySQL 8.0
- Flyway (migraciones)

### Frontend
- **Vue 3** (Composition API)
- Pinia (state management)
- Vue Router
- TailwindCSS
- Lucide Icons

## 📁 Estructura del Proyecto

```
grandline-tickets/
├── backend/
│   ├── src/main/java/com/grandline/tickets/
│   │   ├── config/         # Security, CORS
│   │   ├── controller/     # REST endpoints
│   │   ├── dto/            # Request/Response objects
│   │   ├── model/          # Entidades JPA
│   │   ├── repository/     # Data access
│   │   ├── security/       # JWT handling
│   │   └── service/        # Business logic
│   └── src/main/resources/
│       ├── db/migration/   # SQL scripts (Flyway)
│       └── application.yml
│
├── frontend/
│   ├── src/
│   │   ├── layouts/        # MainLayout
│   │   ├── views/          # Pages
│   │   ├── stores/         # Pinia stores
│   │   ├── services/       # API client
│   │   └── router/
│   └── tailwind.config.js
│
└── README.md
```

## 🚀 Inicio Rápido

### Prerrequisitos
- Java 17+
- Node.js 18+
- MySQL 8.0

### 1. Base de Datos

```sql
CREATE DATABASE grandline_tickets;
```

### 2. Backend

```bash
cd backend

# Configurar credenciales en application.yml si es necesario
# Por defecto: root/secret en localhost:3306

# Ejecutar
./mvnw spring-boot:run
```

El servidor inicia en `http://localhost:8080`

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

La aplicación inicia en `http://localhost:5173`

## 👥 Usuarios de Prueba

| Rol | Email | Contraseña |
|-----|-------|------------|
| Admin/PM | admin@grandline.pe | password123 |
| Developer | dev1@grandline.pe | password123 |
| Cliente | cliente1@empresa.com | password123 |

## 📡 API Endpoints

### Autenticación
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login (retorna JWT) |

### Tickets
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/tickets` | Listar tickets del usuario |
| GET | `/api/tickets/{id}` | Detalle de ticket |
| POST | `/api/tickets` | Crear ticket (Cliente) |
| PUT | `/api/tickets/{id}/status` | Cambiar estado |
| PUT | `/api/tickets/{id}/assign` | Asignar dev (Admin) |
| POST | `/api/tickets/{id}/quote` | Cotizar feature (Admin) |
| POST | `/api/tickets/{id}/approve` | Aprobar presupuesto (Cliente) |

### Proyectos
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/projects` | Listar proyectos |

## 🔄 Flujo de Estados

```
NEW → [Bug] → IN_PROGRESS → QA → RESOLVED → CLOSED
         ↓
    [Feature] → PENDING_APPROVAL → APPROVED → IN_PROGRESS → QA → RESOLVED → CLOSED
                      ↓
                  REJECTED
                  
QA → QA_RETURNED → IN_PROGRESS (ciclo de correcciones)
```

## ⏱️ SLAs Automáticos

| Prioridad | Tiempo |
|-----------|--------|
| Crítico | 4 horas |
| Alto | 1 día hábil |
| Normal | 3 días hábiles |
| Bajo | 5 días hábiles |

## 🎨 Paleta de Colores

- **Fondo principal**: `#0f172a` (dark-900)
- **Acento primario**: `#06b6d4` (cyan-500)
- **Estados**:
  - Nuevo: Azul
  - En progreso: Púrpura
  - QA: Cyan
  - Retornado: Rojo
  - Resuelto: Verde

## 📝 Licencia

Proyecto desarrollado para Grand Line SAC - Piura, Perú 2025
