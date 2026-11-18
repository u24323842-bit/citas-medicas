-- Modelo de base de datos - Sistema Web de Gestion de Citas Medicas (Clinica Vitalis)
-- Esquema equivalente al que Hibernate genera a partir de las entidades JPA
-- (backend/src/main/java/pe/edu/utp/citasmedicas/model) con spring.jpa.hibernate.ddl-auto=update.
-- Motor: MySQL 8 (spring.datasource.url=jdbc:mysql://localhost:3306/citas_medicas)

CREATE DATABASE IF NOT EXISTS citas_medicas CHARACTER SET utf8mb4;
USE citas_medicas;

CREATE TABLE especialidad (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(60)  NOT NULL,
    descripcion VARCHAR(200),
    PRIMARY KEY (id)
);

CREATE TABLE paciente (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    dni       VARCHAR(8)   NOT NULL,
    nombres   VARCHAR(80)  NOT NULL,
    apellidos VARCHAR(80)  NOT NULL,
    telefono  VARCHAR(9),
    correo    VARCHAR(120) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_paciente_dni (dni)
);

CREATE TABLE medico (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    dni             VARCHAR(8)  NOT NULL,
    nombres         VARCHAR(80) NOT NULL,
    apellidos       VARCHAR(80) NOT NULL,
    colegiatura     VARCHAR(20) NOT NULL,
    especialidad_id BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_medico_especialidad FOREIGN KEY (especialidad_id) REFERENCES especialidad (id)
);

CREATE TABLE cita (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    paciente_id BIGINT      NOT NULL,
    medico_id   BIGINT      NOT NULL,
    fecha_hora  DATETIME(6) NOT NULL,
    estado      VARCHAR(15) NOT NULL,   -- RESERVADA | CONFIRMADA | ATENDIDA | CANCELADA (enum EstadoCita)
    motivo      VARCHAR(250),
    PRIMARY KEY (id),
    UNIQUE KEY uk_cita_medico_fecha (medico_id, fecha_hora),   -- un medico no puede tener dos citas a la misma hora
    CONSTRAINT fk_cita_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id),
    CONSTRAINT fk_cita_medico   FOREIGN KEY (medico_id)   REFERENCES medico (id)
);

-- Datos iniciales: las cuatro especialidades que atiende la clinica
INSERT INTO especialidad (nombre, descripcion) VALUES
  ('Medicina general', 'Atencion primaria y consultas generales'),
  ('Pediatria',        'Atencion de ninos y adolescentes'),
  ('Ginecologia',      'Salud de la mujer'),
  ('Odontologia',      'Salud bucal');
