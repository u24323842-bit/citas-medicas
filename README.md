# Sistema Web de Gestion de Citas Medicas - Clinica Vitalis

Proyecto academico de la carrera de Ingenieria de Sistemas e Informatica.

El sistema reemplaza el aplicativo heredado del ano 2014 de la Clinica Vitalis,
incorporando un portal de autoservicio para que el paciente reserve su cita en
linea y un panel para el personal de recepcion.

## Arquitectura

Arquitectura cliente-servidor:

- **Backend**: Spring Boot 3 (Java 17), expone servicios REST en `/api`.
- **Frontend**: Angular 18, consume los servicios REST.
- **Base de datos**: PostgreSQL. Para desarrollo y pruebas existe el perfil `dev`
  con una base H2 en memoria, que no requiere instalar nada.

## Estructura del repositorio

    citas-medicas/
      backend/    API REST en Spring Boot (Maven Wrapper incluido)
      frontend/   Aplicacion Angular
      docs/       Documentacion: procesos BPMN, modelo de base de datos, flujo CI
      .github/    Plantilla de incidentes y flujo de integracion continua
      docker-compose.yml, .env.example   Sistema completo en contenedores

## Ejecutar en local

Requisitos: Java 17 y Node 20. No hace falta instalar Maven ni Angular CLI.

Backend (puerto 8080, base H2 en memoria con datos de ejemplo: 12 especialidades y 26 medicos con sus horarios):

    cd backend
    ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

En Windows usar `mvnw.cmd` en lugar de `./mvnw`.

Frontend (puerto 4200):

    cd frontend
    npm install
    npm start

Abrir http://localhost:4200 e iniciar sesion con alguna de las cuentas iniciales:

| Usuario | Contrasena | Rol | Pantalla |
|---|---|---|---|
| `12345678` | `paciente123` | Paciente de prueba (Juan Perez Gomez) | Reservar cita, Mis citas |
| `recepcion`, `recepcion2`, `recepcion3` | `recepcion123` | Recepcionista (tres cuentas de ventanilla) | Panel de inicio, Agenda del dia, Ventanilla, Notificaciones, Reportes |
| `admin` | `admin123` (variable `ADMIN_PASSWORD`) | Administrador TI | Todo lo anterior mas Especialidades, Medicos y Cuentas |
| DNI del medico, p. ej. `40123456` | `medico123` | Medico (26 de ejemplo) | Mi agenda |

Cualquier otro DNI de 8 digitos permite crear una cuenta de paciente desde "Registrese aqui".

Pruebas automatizadas del backend (26 pruebas sobre H2):

    cd backend
    ./mvnw test

### Ejecutar con Docker (sistema completo con PostgreSQL)

Requisito: Docker con Compose. Levanta tres contenedores: `db` (PostgreSQL 16, datos en el
volumen `datos_db`), `api` (Spring Boot) y `web` (Angular servido por nginx, que reenvia `/api`
a la API para que todo viva en el mismo origen).

    cp .env.example .env        # ajustar contrasenas si se desea
    docker compose up -d --build

Abrir http://localhost:8081 (portal) con las cuentas iniciales; la API queda ademas en
http://localhost:8080. Para apagar: `docker compose down` (con `-v` borra tambien los datos).

Las imagenes se construyen en dos etapas (`backend/Dockerfile`: Maven -> JRE 17 Alpine;
`frontend/Dockerfile`: Node -> nginx). El flujo de CI las construye, levanta el Compose completo
y ejecuta una prueba de humo sobre PostgreSQL; en cada push a `main` las publica en GitHub
Container Registry (`ghcr.io/u24323842-bit/citas-medicas-api` y `...-web`).

### Conectar a PostgreSQL

Sin el perfil `dev`, la API lee la conexion de variables de entorno:

| Variable | Uso | Valor por defecto |
|---|---|---|
| `DB_URL` | URL JDBC | `jdbc:postgresql://localhost:5432/citas_medicas` |
| `DB_USER` | usuario | `postgres` |
| `DB_PASSWORD` | contrasena | `postgres` |
| `CORS_ORIGENES` | origenes permitidos, separados por coma | `http://localhost:4200` |
| `PORT` | puerto HTTP | `8080` |
| `JWT_SECRETO` | clave de firma de los tokens (minimo 32 caracteres) | clave de desarrollo |
| `JWT_HORAS` | vigencia del token en horas | `8` |
| `ADMIN_PASSWORD` | contrasena inicial del usuario `admin` | `admin123` |
| `ANTICIPACION_HORAS` | horas minimas para que el paciente cancele o reprograme | `4` |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` | servidor SMTP para enviar los correos; sin `SPRING_MAIL_HOST` los correos solo se registran | (vacio) |
| `MAIL_FROM` | remitente de los correos | `citas@clinicavitalis.pe` |
| `RECORDATORIOS_HORAS_ANTES` | con cuantas horas de anticipacion se emite el recordatorio | `24` |

Las tablas las crea Hibernate al arrancar y los datos iniciales se cargan desde
`backend/src/main/resources/data.sql`. El esquema documentado esta en `docs/bd/schema.sql`.

### Cargar datos de demostracion

Para presentar el sistema con una agenda y unos reportes poblados, `scripts/datos-demo.py` registra
30 pacientes ficticios y reserva 120 citas usando la propia API (los mismos endpoints del portal, por
lo que respeta horarios y disponibilidad). Como la API no permite reservar en el pasado, las citas
historicas se reservan a futuro y el script escribe un archivo SQL que las traslada hasta seis
semanas atras y fija su estado (atendida o cancelada); el archivo puede ejecutarse en el mismo paso
con `--psql`. Solo necesita Python 3, sin dependencias.

    python scripts/datos-demo.py --seco                 # muestra el plan sin grabar nada
    python scripts/datos-demo.py --psql "docker compose exec -T db psql -U citas -d citas_medicas"

Con `--url` apunta a otra instancia (por ejemplo la publicada en la nube). Los pacientes creados
tienen DNI `7xxxxxxx`, correo `@ejemplo.com` y clave `demo123`; el reporte del periodo muestra
entonces citas por especialidad, medico y dia, tasa de cancelacion y pacientes nuevos.
## Funcionalidad

### Panel de inicio y sistema de diseno

Al iniciar sesion cada rol llega a su panel de inicio (`/panel`): el paciente ve su proxima cita y
sus contadores; medico, recepcion y administracion ven la agenda de hoy en cifras (programadas, por
confirmar, confirmadas, atendidas) y las siguientes citas; administracion suma el tamano del catalogo
y las cuentas activas. Debajo, accesos directos a cada modulo. El portal usa un sistema de diseno
propio (`frontend/src/styles.css`): tokens de color, tipografia Inter, espaciado, radios y sombras;
iconos vectoriales (`app-icono`), cuadros de confirmacion propios (`DialogoService`), avisos
flotantes que se cierran solos (`AvisosService`), estados vacios (`app-vacio`), titulo de pestana
por pantalla y diseno adaptable a movil.

### Acceso y roles

- **Iniciar sesion** (`/login`) y **registro de pacientes** (`/registro`). La API emite un token JWT
  que el portal envia en cada peticion; cada rol ve solo sus pantallas y la API rechaza con 401 las
  peticiones sin token y con 403 las que no corresponden al rol.
- Roles: `PACIENTE` (portal de autoservicio), `RECEPCIONISTA` (agenda y ventanilla), `MEDICO`
  (sus turnos) y `ADMIN` (catalogo de medicos, especialidades y horarios).

### Portal del paciente

- **Reservar cita** (`/reserva`): elige especialidad, medico y fecha; el sistema muestra los dias
  en que atiende el medico y los turnos libres de 30 minutos dentro de su horario, y reserva el elegido.
- **Mis citas** (`/mis-citas`): lista las citas del paciente y permite reprogramarlas (otro turno libre
  del mismo medico) o cancelarlas, siempre con al menos 4 horas de anticipacion; los casos especiales
  los atiende recepcion.
- **Comprobante** (`/citas/{id}`): comprobante digital de la cita, imprimible o guardable en PDF.

### Panel de recepcion (roles RECEPCIONISTA y ADMIN)

- **Agenda del dia** (`/recepcion`): citas de toda la clinica por fecha, filtrables por medico y
  estado; recepcion confirma la llegada del paciente, marca la cita como atendida, la reprograma o
  la cancela (sin la restriccion de 4 horas) y abre el comprobante.
- **Ventanilla** (`/recepcion/ventanilla`): busca al paciente por DNI, registra su ficha si es nuevo
  y reserva la cita a su nombre. Ese paciente puede crear luego su cuenta sobre la misma ficha.

### Notificaciones (CU-07)

- El sistema emite un correo al paciente al reservar, reprogramar y cancelar, y un recordatorio
  automatico 24 horas antes de la cita (revisa cada 15 minutos; una vez por cita).
- Cada correo queda registrado en la tabla `notificacion`. Si hay servidor SMTP configurado se envia;
  si no, queda como REGISTRADA (util para la demostracion sin cuenta de correo).
- **Notificaciones** (`/notificaciones`, recepcion y administracion): registro de correos, detalle de cada
  uno y boton para emitir los recordatorios a mano. El comprobante muestra los correos de su cita.

### Reportes (roles RECEPCIONISTA y ADMIN)

- **Reportes** (`/reportes`): citas del periodo por estado, especialidad, medico y dia; tasa de
  cancelacion, tasa de atencion y pacientes nuevos; descarga del detalle en CSV.

### Agenda del medico (rol MEDICO)

- **Mi agenda** (`/recepcion`): sus citas del dia o de la semana, con el motivo de consulta;
  confirma la llegada y marca la cita como atendida. Solo ve y atiende sus propias citas.

### Administracion (rol ADMIN)

- **Especialidades** (`/admin/especialidades`): alta, edicion y baja (no se elimina si tiene medicos).
- **Medicos** (`/admin/medicos`): alta, edicion y baja; al crearlo se genera su cuenta con el DNI como
  usuario y contrasena inicial `medico123` (o la que indique el administrador).
- **Horario de atencion** (`/admin/medicos/{id}/horarios`): bloques por dia de la semana y rango de
  horas; la disponibilidad solo ofrece turnos dentro de ellos.
- **Cuentas** (`/admin/usuarios`): crea cuentas de recepcion y administracion, activa o desactiva
  cualquier cuenta y restablece contrasenas.

### Regla de negocio central

Un medico no puede tener dos citas en el mismo horario. Se valida en `CitaService` y
la tabla `cita` lo garantiza con la restriccion unica `(medico_id, fecha_hora)`.
Cuando una cita se cancela o se reprograma, el turno vuelve a quedar disponible.
Los turnos duran 30 minutos y solo existen dentro de los bloques de atencion del medico.

## API REST

| Metodo | Ruta | Descripcion |
|--------|------|-------------|
| POST | /api/auth/login | Inicia sesion: devuelve el token y el rol (401 si las credenciales fallan) |
| POST | /api/auth/registro | Crea la cuenta de un paciente y la inicia (409 si el DNI ya existe) |
| GET | /api/auth/yo | Sesion vigente |
| GET | /api/especialidades | Catalogo de especialidades (publico) |
| POST, PUT, DELETE | /api/especialidades[/{id}] | Mantenimiento de especialidades (ADMIN) |
| GET | /api/medicos?especialidadId= | Medicos de una especialidad (publico) |
| GET | /api/medicos/{id} | Datos de un medico |
| POST, PUT, DELETE | /api/medicos[/{id}] | Mantenimiento de medicos y su cuenta (ADMIN) |
| GET | /api/medicos/{id}/horarios | Bloques de atencion del medico |
| PUT | /api/medicos/{id}/horarios | Reemplaza los bloques de atencion (ADMIN) |
| GET, POST | /api/usuarios | Cuentas de acceso: listar y crear personal (ADMIN) |
| PUT | /api/usuarios/{id} | Nombre, estado activo y contrasena de una cuenta (ADMIN) |
| GET | /api/pacientes/{dni} | Busca un paciente por DNI (404 si no existe) |
| POST | /api/pacientes | Recepcion registra un paciente en ventanilla (409 si el DNI ya existe) |
| GET | /api/citas?dni= | Citas de un paciente |
| GET | /api/citas?fecha=AAAA-MM-DD&hasta=&medicoId=&estado= | Agenda del dia o del rango (max. 31 dias), filtrable por medico y estado; el medico solo recibe la suya |
| GET | /api/citas/{id} | Comprobante de una cita (el paciente solo las suyas) |
| GET | /api/citas/disponibilidad?medicoId=&fecha= | Turnos libres de un medico en una fecha (segun el horario del medico) |
| POST | /api/citas | Reserva una cita (409 si el turno esta ocupado) |
| PUT | /api/citas/{id}?fechaHora= | Reprograma una cita (paciente: minimo 4 h de anticipacion) |
| PUT | /api/citas/{id}/estado?valor= | Recepcion o medico (solo sus citas): CONFIRMADA o ATENDIDA |
| DELETE | /api/citas/{id} | Cancela una cita (paciente: minimo 4 h de anticipacion) |
| GET | /api/notificaciones?desde=&hasta= | Registro de correos emitidos (personal) |
| GET | /api/notificaciones/cita/{id} | Correos de una cita (el paciente solo de las suyas) |
| POST | /api/notificaciones/recordatorios | Emite ahora los recordatorios pendientes (personal) |
| GET | /api/reportes?desde=&hasta= | Resumen del periodo: por estado, especialidad, medico y dia (personal) |
| GET | /api/reportes/citas.csv?desde=&hasta= | Detalle de las citas del periodo en CSV (personal) |
| GET | /actuator/health | Estado del servicio |

Salvo las rutas publicas, todas exigen la cabecera `Authorization: Bearer <token>`.
Los errores se devuelven como JSON con el campo `mensaje`.

## Integracion continua

El flujo `.github/workflows/ci.yml` se ejecuta en cada push o pull request a `main`
y `develop` con cuatro trabajos: compila el backend y corre sus pruebas; compila el frontend
en modo produccion; construye las imagenes Docker, levanta PostgreSQL + API + portal con
Docker Compose y ejecuta una prueba de humo; y, solo en `main`, publica las imagenes en
GitHub Container Registry.

## Autor

u24323842-bit - codigo U24323842
