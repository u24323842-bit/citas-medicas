# Changelog — Sistema Web de Gestión de Citas Médicas (Clínica Vitalis)

Todos los cambios relevantes de este proyecto se documentan en este archivo siguiendo [Semantic Versioning](https://semver.org/lang/es/).

## [v1.3.0] - 2026-12-01 (Proyecto Final)

### Añadido (Added)
- **Datos de demostración (`scripts/datos-demo.py`):** registra 30 pacientes ficticios y reserva 120 citas
  por la propia API, respetando horarios y disponibilidad; confirma o cancela una parte y traslada las
  históricas hasta seis semanas atrás con un SQL generado (ejecutable con `--psql`). Modo `--seco` para
  revisar el plan sin grabar. Sirve para Docker y para la instancia en la nube (`--url`).
- Sección «Cargar datos de demostración» en el README.

### Cambiado (Changed)
- Versión de la API y del portal: 1.3.0.

## [v1.2.0] - 2026-12-01 (Proyecto Final)

### Añadido (Added)
- **Panel de inicio por rol (`/panel`):** primera pantalla tras iniciar sesión. Paciente: próxima cita con
  acciones, citas próximas, atenciones e historial. Médico: su agenda de hoy en cifras y las siguientes
  citas. Recepción: programadas, por confirmar, confirmadas, atendidas y médicos con agenda. Administración:
  lo mismo más especialidades, médicos del catálogo y cuentas activas. Accesos directos a cada módulo.
- **Sistema de diseño del portal:** tokens de color, tipografía (Inter), espaciado, radios y sombras en
  `styles.css`; cabecera clara con marca, avatar con iniciales y menú con iconos; iconos vectoriales propios
  (`app-icono`, sin librerías); cuadros de confirmación propios (`DialogoService` + `app-dialogo`) en lugar
  del `confirm()` del navegador; avisos flotantes que se cierran solos (`AvisosService` + `app-avisos`) para
  el resultado de cada acción; estados vacíos con icono y acción sugerida (`app-vacio`); portada para el
  inicio de sesión y el registro; favicon; título de pestaña por pantalla (`TitleStrategy`); fechas en
  español (`LOCALE_ID`); diseño adaptable a móvil en todas las pantallas.
- **Cuentas de ejemplo:** tres cuentas de recepción (`recepcion`, `recepcion2`, `recepcion3`).

### Cambiado (Changed)
- Tras iniciar sesión se llega al panel de inicio en lugar de la agenda o la reserva.
- Versión de la API y del portal: 1.2.0.

## [v1.1.0] - 2026-12-01 (Proyecto Final)

### Añadido (Added)
- **Autenticación y roles (CU-01):** tabla `usuario` con contraseña cifrada (BCrypt) y cuatro roles
  (PACIENTE, RECEPCIONISTA, MEDICO, ADMIN); inicio de sesión con token JWT (`POST /api/auth/login`),
  registro de pacientes desde el portal (`POST /api/auth/registro`) y sesión vigente (`GET /api/auth/yo`).
  Spring Security protege toda la API: el catálogo es público, lo demás exige token, y un paciente solo
  accede a sus propias citas y datos. En Angular: pantallas de login y registro, interceptor que envía
  el token, guardas de ruta por rol y menú según el rol. Cuentas iniciales creadas al arrancar.
- **Administración (CU-08):** mantenimiento de especialidades y médicos (alta, edición y baja; cada médico
  recibe su cuenta de acceso con el DNI), horarios de atención por médico (bloques por día de la semana,
  tabla `horario_atencion`) y cuentas del personal (crear recepción/administración, activar, desactivar y
  restablecer contraseñas). La disponibilidad del portal ahora respeta los bloques de atención de cada
  médico en lugar del rango fijo 08:00-20:00, y la reserva muestra los días en que atiende el médico elegido.
- **Reprogramación, cancelación y comprobante (CU-03/CU-04):** el paciente reprograma desde Mis citas
  eligiendo otro turno libre del mismo médico; cancelar y reprogramar exigen al menos 4 horas de
  anticipación (`ANTICIPACION_HORAS`, 409 en caso contrario), salvo para recepción, que atiende los
  casos especiales; comprobante digital de la cita (`GET /api/citas/{id}` y pantalla `/citas/{id}`
  imprimible), enlazado desde la reserva y desde Mis citas.
- **Panel de recepción completo (CU-01 a CU-05, Recepcionista):** ventanilla para buscar o registrar la
  ficha de un paciente por DNI y reservar a su nombre (con comprobante); agenda del día filtrable por
  médico y estado (`GET /api/citas?fecha=&medicoId=&estado=`), con confirmar, atender, reprogramar y
  cancelar sin la restricción de 4 horas. Un paciente registrado en ventanilla puede crear después su
  cuenta sobre la misma ficha.
- **Agenda del médico (CU-05, Médico):** vista de su propia agenda por día o por semana (agrupada por
  día), con el motivo de consulta; confirma y marca como atendidas solo sus citas. La API fuerza el
  filtro por su médico aunque pida otro (`GET /api/citas?fecha=&hasta=`, rango máximo de 31 días).
- **Notificaciones por correo (CU-07, Issue #5):** correo al paciente al reservar, reprogramar y cancelar, y
  recordatorio automático 24 horas antes de la cita (tarea programada cada 15 minutos, una sola vez por
  cita). Cada correo queda en la tabla `notificacion` (destinatario, asunto, cuerpo, estado, error);
  con `SPRING_MAIL_HOST` configurado se envía por SMTP y sin él queda REGISTRADA. Pantalla de
  Notificaciones para recepción y administración (registro, detalle del correo, emitir recordatorios a
  mano) y correos de la cita en el comprobante.
- **Reportes:** citas del periodo por estado, por especialidad, por médico y por día, tasa de cancelación,
  tasa de atención y pacientes nuevos (`GET /api/reportes?desde=&hasta=`), con exportación del detalle a
  CSV (`/api/reportes/citas.csv`). Pantalla de Reportes para recepción y administración. La ficha del
  paciente guarda su fecha de registro (`registrado_en`).
- **Datos de ejemplo:** 12 especialidades (medicina general, pediatría, ginecología, odontología, cardiología,
  dermatología, traumatología, oftalmología, otorrinolaringología, gastroenterología, psicología y nutrición)
  y 26 médicos con horarios de atención variados, cada uno con su cuenta.
- **Portal (mejoras de interfaz):** menú agrupado por rol (Agenda, Administración, Gestión) con desplegables
  y menú para móvil; panel de Médicos con buscador, filtro y agrupación por especialidad, resumen del horario
  de atención de cada médico y contador; reserva del paciente en cuatro pasos con turnos separados en mañana
  y tarde, aviso local cuando el médico no atiende ese día y confirmación de la cita antes de registrarla.
  Tildes en toda la interfaz, en los mensajes de la API y en los datos de ejemplo.
- **Tablas reutilizables:** paginador compartido (rango visible, tamaño de página, navegación) y buscador sin
  distinguir tildes en Cuentas (pestañas Personal / Médicos / Pacientes con contador, filtro por estado y
  cambio de contraseña en línea por fila), Agenda del día (búsqueda por paciente, DNI, médico o motivo),
  Notificaciones (filtro por tipo y búsqueda) y Mis citas (Próximas / Historial).
- **Backend:** catálogo de especialidades (`/api/especialidades`), búsqueda y registro de pacientes por DNI,
  agenda del día y cambio de estado desde recepción (`PUT /api/citas/{id}/estado`), DTOs `CitaRequest`/`CitaResponse`,
  manejo centralizado de errores (`ManejadorErrores`, respuestas JSON con `mensaje`), CORS configurable por
  variable de entorno, endpoint de salud (`/actuator/health`), datos iniciales idempotentes (`data.sql`),
  perfil `dev` con H2 en memoria y Maven Wrapper.
- **Pruebas:** 26 pruebas automatizadas (reglas de negocio de `CitaService`, API con MockMvc, login, control de acceso por rol, administración, reprogramación, recepción, agenda del médico, notificaciones y reportes).
- **Frontend:** identificación y registro del paciente, selección de médico por especialidad desde la API,
  panel de recepción con confirmación y atención de citas, mensajes de error de la API en pantalla,
  entornos de desarrollo y producción.
- **Contenedores:** `backend/Dockerfile` (Maven -> JRE 17 Alpine, usuario sin privilegios, healthcheck),
  `frontend/Dockerfile` (Node -> nginx con reenvío de `/api` a la API) y `docker-compose.yml` con
  PostgreSQL 16, volumen de datos y `.env.example`. El portal consume la API en el mismo origen (`/api`).
- **CI:** el flujo de GitHub Actions compila y prueba el backend, compila el frontend, construye las
  imágenes, levanta el sistema completo con Docker Compose sobre PostgreSQL y ejecuta una prueba de humo;
  en `main` publica las imágenes en GitHub Container Registry.

### Cambiado (Changed)
- Base de datos: de MySQL a PostgreSQL (misma estructura; `docs/bd/schema.sql` actualizado).
- La conexión a la base y los orígenes CORS se leen de variables de entorno.

### Corregido (Fixed)
- El portal enviaba la cita con ids planos y el backend esperaba objetos anidados: la reserva fallaba.
- La disponibilidad recibía solo la fecha y el backend exigía fecha y hora.
- `MedicoController` llamaba a un método inexistente del repositorio (no compilaba).
- El selector de médicos quedaba vacío y el paciente estaba fijo en el id 1.
- Faltaba el polyfill de Zone.js en `angular.json`: la aplicación no arrancaba en el navegador.
- Un turno cancelado quedaba bloqueado para siempre por la restricción única; ahora se reutiliza.
- Faltaba `<base href="/">` en `index.html`: al abrir directamente una ruta anidada (por ejemplo
  `/admin/medicos/9/horarios`) el navegador buscaba los scripts en la carpeta equivocada y la página quedaba en blanco.

### Eliminado (Removed)
- La configuración de correo sin implementación de v1.0.0 (reemplazada por el módulo de notificaciones).

## [v1.0.0] - 2026-10-17

### Añadido (Added)
- **Backend (Spring Boot):**
  - Entidades de dominio: `Especialidad`, `Paciente`, `Medico`, `Cita` y `EstadoCita`.
  - Repositorios JPA (`PacienteRepository`, `MedicoRepository`, `CitaRepository`).
  - Lógica de negocio en `CitaService` con validación de disponibilidad en tiempo real y bloqueo de franja horaria.
  - Controladores REST: `CitaController` (`/api/citas`), `PacienteController` (`/api/pacientes`) y `MedicoController` (`/api/medicos`).
  - Configuración de CORS y servicio de notificaciones por correo electrónico.
- **Frontend (Angular):**
  - Modelo `Cita` y cliente HTTP `CitaService`.
  - Componente de autoservicio `ReservaComponent` y vista del paciente `MisCitasComponent`.
  - Componente administrativo `RecepcionComponent` para supervisión de la agenda diaria.
- **DevOps y Documentación:**
  - Plantilla de integración continua para GitHub Actions (`docs/ci/ci-workflow.yml`).
  - Documentación de procesos de negocio BPMN (AS-IS y TO-BE) y diagramas UML de diseño.

### Corregido (Fixed)
- Unificación de la documentación de arquitectura y módulos en `README.md` tras resolución de conflicto entre ramas `feature/backend-citas` y `feature/frontend-portal`.
