# YouCare — Marketplace de cuidado de personas mayores

## Descripción

**YouCare** es nuestro Proyecto de Fin de Grado de **DAM**. La idea es sencilla: muchas familias necesitan a alguien que cuide de una persona mayor y no saben a quién acudir. Con YouCare pueden buscar cuidadores verificados (autónomos o de una empresa), compararlos, reservar, pagar y valorar, todo desde la app. Empezamos con un piloto en Granada.

### Flujo

**APP MÓVIL / PANEL ADMIN** --> **CONTROLLER** --> **SERVICE** --> **REPOSITORY** --> **POSTGRESQL + POSTGIS**

---

## Cómo vamos (30/11/2026)

Ahora mismo tenemos montada la base: las entidades y las migraciones (V1 a V14). Hay tests de cuidador, empresa, documentos, franjas, chat y tokens. A mí me faltan los de `Reserva`, `Pago` y `Resenia`.

Todavía no hemos empezado los repositorios, servicios, controladores ni la seguridad, y tampoco la app móvil, el panel de admin ni la web.

### Cómo arrancar el backend

Necesitas el JDK 25 y Docker Desktop abierto. Después:

```bash
docker compose up -d          # desde la raíz
cd backend
./mvnw spring-boot:run
```

### Migraciones

| Migración     | Contenido                            |
| ------------- | ------------------------------------ |
| V1            | Extensiones `postgis` y `btree_gist` |
| V2, V3        | `usuario` y sus ajustes              |
| V4            | `cliente` y `admin`                  |
| V5            | `empresa`                            |
| V6            | `cuidador`                           |
| V7            | `persona_cuidada`                    |
| V8, V9        | `chat` y `mensaje`                   |
| V10, V11      | `refresh_token` y `email_token`      |
| V12, V13, V14 | `reserva`, `pago` y `resenia`        |

La siguiente que creemos será la **V15**.

---

## Estructura del repositorio

Así es como queremos que quede. De momento solo tenemos `backend/` (con `config`, `entity`, `exception` y `util`), `docker-compose.yml` y la documentación.

```
youcare/
├── README.md
├── .gitignore
├── docker-compose.yml            # PostgreSQL + PostGIS y Mailpit para desarrollo local
├── pnpm-workspace.yaml           # Workspace de los proyectos JS (mobile y admin)
├── docs/                         # Modelo de dominio, arquitectura, capturas para la memoria
├── imgsReadme/                   # Imágenes del README
│
├── backend/                      # API REST — Java 25 + Spring Boot 4
│   ├── pom.xml
│   ├── Dockerfile
│   ├── .env.example
│   ├── http/                     # Colección de Bruno para probar endpoints
│   └── src/
│       ├── main/
│       │   ├── java/com/youcare/
│       │   │   ├── BackendApplication.java
│       │   │   ├── config/       # Seguridad, CORS, Swagger, almacenamiento
│       │   │   ├── controller/   # Endpoints REST (/api/v1/...)
│       │   │   ├── service/      # Lógica de negocio
│       │   │   │   └── payment/  # PaymentGateway + implementación mock
│       │   │   ├── repository/   # Acceso a datos (Spring Data JPA)
│       │   │   ├── entity/       # User, Admin, Client, Caregiver, Company,
│       │   │   │   │             # CareRecipient, Booking, Payment, Review, Message
│       │   │   │   └── enums/    # Role, BookingStatus, ServiceType...
│       │   │   ├── dto/
│       │   │   │   ├── request/  # Datos que llegan a la API
│       │   │   │   └── response/ # Datos que devuelve la API
│       │   │   ├── mapper/       # Conversión entity <-> DTO
│       │   │   ├── security/     # JWT, filtro de autenticación
│       │   │   └── exception/    # GlobalExceptionHandler y excepciones propias
│       │   └── resources/
│       │       ├── application.properties
│       │       ├── application-dev.properties
│       │       ├── application-prod.properties
│       │       ├── templates/    # Plantillas de email (Thymeleaf)
│       │       └── db/migration/ # Migraciones Flyway (V1__extensions.sql, V2__init.sql...)
│       └── test/java/com/youcare/
│
├── mobile/                       # App de clientes y cuidadores — React Native + Expo
│   ├── app.json
│   ├── package.json
│   ├── .env.example              # EXPO_PUBLIC_API_URL
│   ├── assets/
│   ├── app/                      # Rutas (Expo Router)
│   │   ├── (auth)/               # Login y registro
│   │   ├── (client)/             # Pantallas del cliente
│   │   └── (caregiver)/          # Pantallas del cuidador
│   └── src/
│       ├── api/                  # axiosClient + ApiError
│       ├── services/             # Llamadas a la API por módulo
│       ├── hooks/                # Hooks propios (useCaregivers, useBookings...)
│       ├── components/           # Componentes reutilizables + estilos
│       ├── screens/              # Pantallas
│       ├── context/              # Estado global (sesión)
│       ├── theme/                # Colores y espaciados
│       └── utils/                # Textos centralizados, formateadores
│
├── admin/                        # Panel de administración — React + Vite
│   ├── index.html
│   ├── vite.config.js
│   ├── .env.example              # VITE_API_URL
│   └── src/
│       ├── api/
│       ├── services/
│       ├── hooks/
│       ├── components/
│       ├── pages/                # Verificación, reseñas, usuarios
│       └── context/
│
└── web/                          # Web corporativa — HTML, CSS y JS
    ├── index.html
    ├── privacidad.html
    ├── aviso-legal.html
    ├── css/
    ├── js/
    └── img/
```

---

## Ramas (GitFlow)

```
main ─────●──────────────────────●────────────●──────   producción
          │                      ▲            ▲
          │                      │ release    │ hotfix
develop ──●────●────●────●───────●────────────●──────   integración
               ▲    ▲    ▲
               │    │    │
         feature/... (una por tarea)
```

| Rama                           | Sale de   | Se fusiona en      | Para qué se usa                                                                                                      |
| ------------------------------ | --------- | ------------------ | -------------------------------------------------------------------------------------------------------------------- |
| `main`                         | —         | —                  | Código en producción. Cada merge despliega automáticamente (Render, Netlify). **Nunca se trabaja directamente aquí** |
| `develop`                      | `main`    | —                  | Integración. Aquí se juntan todas las funcionalidades terminadas. Siempre tiene que compilar y arrancar              |
| `feature/<area>-<descripcion>` | `develop` | `develop`          | Una rama por tarea de Trello. Se borra al fusionarla                                                                 |
| `release/v<versión>`           | `develop` | `main` y `develop` | Se crea al cerrar cada fase: últimos ajustes, versión y etiqueta                                                     |
| `hotfix/<descripcion>`         | `main`    | `main` y `develop` | Corrección urgente de un error en producción                                                                         |

### Nombres de las ramas `feature`

El prefijo indica la parte del proyecto:

| Área      | Ejemplo                                |
| --------- | -------------------------------------- |
| `backend` | `feature/backend-auth-jwt`             |
| `mobile`  | `feature/mobile-search-screen`         |
| `admin`   | `feature/admin-caregiver-verification` |
| `web`     | `feature/web-legal-pages`              |
| `db`      | `feature/db-init-schema`               |
| `infra`   | `feature/infra-docker-render`          |
| `docs`    | `feature/docs-domain-model`            |

### Normas

1. **Nadie hace push directo a `main` ni a `develop`.** Todo entra por Pull Request.
2. Cada PR la **revisa y aprueba otra persona** del equipo antes de fusionarla.
3. Las features se fusionan con **Merge commit** (sin _squash_), para conservar los commits de cada persona.
4. Antes de abrir la PR: `develop` actualizado en tu rama, todo compila y los tests pasan.
5. Nunca se suben credenciales. Las variables reales van en `.env` (ignorado por Git); en el repo solo está `.env.example`.

## Flyway: cómo trabajar con la base de datos

### Qué es

Flyway crea y modifica la BD con scripts SQL numerados (`V1__...sql`, `V2__...sql`…) que están en
`backend/src/main/resources/db/migration/`.
Al arrancar la app, Flyway ejecuta los que faltan, en orden, una sola vez.
En la tabla `flyway_schema_history` guarda cuáles ha aplicado.
Hibernate NO crea tablas (`ddl-auto=validate`): solo comprueba que las entidades coinciden con la BD.
Si no coinciden, la app no arranca.

### Reglas

1. **Nunca editar un `V` que ya esté en el repo.** Flyway guarda su checksum.
   Si cambia el archivo, la app falla con `checksum mismatch`.
2. **Cualquier cambio va en una migración nueva** con el siguiente número:
   `V5__descripcion.sql`, `V6__...`
3. **Una migración por propósito:** `V5__crear_cuidador.sql`, no `V5__cosas.sql`.
4. **Avisad antes de crear una `V`**, para no tener dos `V5` en ramas distintas.
5. **Formato del nombre:** `V` + número + **dos** guiones bajos + descripción.
   Con un solo guion bajo, Flyway no lo detecta.

### Si añades un campo a una entidad

1. Añade el atributo en Java, con su `@Column`.
2. Crea `V<n>__....sql` con el `ALTER TABLE` o el `CREATE TABLE`.
3. Arranca la app. Si sale `missing column`, el campo de Java y el SQL no coinciden.
4. Haz commit del Java y del SQL **juntos**.

### Después de hacer `pull`

Arranca normal: Flyway aplica solo las migraciones nuevas.

### Si falla con `checksum mismatch` o quieres la BD limpia

Desde la raíz del repo:
docker compose down -v
docker compose up -d
Esto borra la BD local; al arrancar, Flyway la reconstruye desde V1.

### Comprobar qué se ha aplicado

    docker compose exec db psql -U youcare -d youcare -c "SELECT version, description, success FROM flyway_schema_history"

### Mensajes de commit

Formato [Conventional Commits](https://www.conventionalcommits.org/es/):

| Prefijo     | Uso                                         | Ejemplo                                                  |
| ----------- | ------------------------------------------- | -------------------------------------------------------- |
| `feat:`     | Nueva funcionalidad                         | `feat: registro de cuidadores con verificación de email` |
| `fix:`      | Corrección de error                         | `fix: solape de reservas en el mismo horario`            |
| `docs:`     | Documentación                               | `docs: actualizar modelo de dominio`                     |
| `refactor:` | Cambio de código sin cambiar comportamiento | `refactor: extraer mapper de Booking`                    |
| `test:`     | Tests                                       | `test: casos de cancelación con reembolso`               |
| `chore:`    | Configuración, dependencias                 | `chore: añadir Flyway al backend`                        |

### Versiones

Una versión por fase de la hoja de ruta:

| Versión  | Fase                                      |
| -------- | ----------------------------------------- |
| `v0.1.0` | Fase 1 — Análisis y diseño                |
| `v0.2.0` | Fase 2 — Autenticación y usuarios         |
| `v0.3.0` | Fase 3 — Búsqueda y geolocalización       |
| `v0.4.0` | Fase 4 — Reservas y pagos                 |
| `v0.5.0` | Fase 5 — Valoraciones, chat y panel admin |
| `v1.0.0` | Fase 6 — Entrega del TFG                  |

# Diario de desarrollo — YouCare

- **22/11:** BBDD funcionando y creacion del usuario.
- **23/11:** Admin y validaciones.
- **24/11:** Cuidadores, Empresa y PersonaCuidada.
- **25/11:** Fix errores, primeras pruebas.
- **26/11:** Chat y lo necesario para las sesiones y los correos.
- **29/11:** Reservas, los pagos y las reseñas.
- **30/11:** Pull Request a `develop` y ordenación de las migraciones.
- **22/12:** Se actualiza readme, se añade migración para pago único, se crean los repository.
- **26/12:** Se agrego test de entidades restante y de repositorys.
