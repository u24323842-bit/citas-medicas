-- Datos iniciales del sistema. Cada INSERT comprueba que la fila no exista,
-- por lo que el archivo puede ejecutarse en cada arranque sin duplicar datos.
-- Compatible con PostgreSQL y con H2 en modo PostgreSQL.

INSERT INTO especialidad (nombre, descripcion)
SELECT 'Medicina general', 'Atención primaria y consultas generales'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Medicina general');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Pediatría', 'Atención de niños y adolescentes'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Pediatría');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Ginecología', 'Salud de la mujer'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Ginecología');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Odontología', 'Salud bucal'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Odontología');

INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '40123456', 'Carlos', 'Ramos Díaz', 'CMP 045120', (SELECT id FROM especialidad WHERE nombre = 'Medicina general')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 045120');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '41234567', 'María', 'Torres Vega', 'CMP 051233', (SELECT id FROM especialidad WHERE nombre = 'Medicina general')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 051233');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '42345678', 'Lucía', 'Paredes Soto', 'CMP 048771', (SELECT id FROM especialidad WHERE nombre = 'Pediatría')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 048771');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '43456789', 'Jorge', 'Mendoza Ríos', 'CMP 053902', (SELECT id FROM especialidad WHERE nombre = 'Pediatría')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 053902');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '44567890', 'Ana', 'Castillo Peña', 'CMP 047315', (SELECT id FROM especialidad WHERE nombre = 'Ginecología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 047315');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '45678901', 'Rosa', 'Huamán Quispe', 'CMP 055480', (SELECT id FROM especialidad WHERE nombre = 'Ginecología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 055480');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '46789012', 'Miguel', 'Salazar Luna', 'COP 018244', (SELECT id FROM especialidad WHERE nombre = 'Odontología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'COP 018244');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '47890123', 'Patricia', 'Flores Chávez', 'COP 020917', (SELECT id FROM especialidad WHERE nombre = 'Odontología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'COP 020917');

-- Paciente de prueba para demostraciones (DNI 12345678)
INSERT INTO paciente (dni, nombres, apellidos, telefono, correo)
SELECT '12345678', 'Juan', 'Pérez Gómez', '987654321', 'juan.perez@example.com'
WHERE NOT EXISTS (SELECT 1 FROM paciente WHERE dni = '12345678');

-- Horarios de atencion iniciales (bloques por dia de la semana; el administrador los edita desde el sistema)
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 045120'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 045120'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 045120'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 045120'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 045120'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 051233'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 051233'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 051233'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 051233'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 051233'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 048771'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 048771'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 048771'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 048771'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 048771'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 048771'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 053902'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 053902'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 053902'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 053902'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 053902'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 047315'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 055480'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 055480'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 055480'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 055480'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 055480'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'COP 018244'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'COP 018244'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'COP 018244'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'COP 018244'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'COP 018244'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'COP 018244'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'COP 020917'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'COP 020917'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'COP 020917'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'COP 020917'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '14:00', '20:00' FROM medico m WHERE m.colegiatura = 'COP 020917'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '14:00');

-- Especialidades y medicos adicionales (ampliacion del catalogo)
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Cardiología', 'Enfermedades del corazón y el sistema circulatorio'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Cardiología');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Dermatología', 'Enfermedades de la piel'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Dermatología');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Traumatología', 'Lesiones de huesos, músculos y articulaciones'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Traumatología');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Oftalmología', 'Salud de los ojos y la visión'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Oftalmología');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Otorrinolaringología', 'Oído, nariz y garganta'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Otorrinolaringología');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Gastroenterología', 'Aparato digestivo'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Gastroenterología');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Psicología', 'Salud mental y bienestar emocional'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Psicología');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Nutrición', 'Alimentación y control de peso'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Nutrición');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '48901234', 'Fernando', 'Alvarado Pinto', 'CMP 038452', (SELECT id FROM especialidad WHERE nombre = 'Medicina general')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 038452');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '49012345', 'Diana', 'Rojas Cabrera', 'CMP 061278', (SELECT id FROM especialidad WHERE nombre = 'Cardiología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 061278');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '50123456', 'Ricardo', 'Benavides Ortiz', 'CMP 044910', (SELECT id FROM especialidad WHERE nombre = 'Cardiología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 044910');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '51234567', 'Elena', 'Vargas Luna', 'CMP 057733', (SELECT id FROM especialidad WHERE nombre = 'Dermatología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 057733');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '52345678', 'Hugo', 'Espinoza Reyes', 'CMP 049086', (SELECT id FROM especialidad WHERE nombre = 'Dermatología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 049086');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '53456789', 'Marco', 'Delgado Vera', 'CMP 052117', (SELECT id FROM especialidad WHERE nombre = 'Traumatología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 052117');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '54567890', 'Paola', 'Sánchez Mori', 'CMP 058640', (SELECT id FROM especialidad WHERE nombre = 'Traumatología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 058640');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '55678901', 'Gabriel', 'Núñez Aguilar', 'CMP 046395', (SELECT id FROM especialidad WHERE nombre = 'Oftalmología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 046395');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '56789012', 'Claudia', 'Ponce Zapata', 'CMP 059821', (SELECT id FROM especialidad WHERE nombre = 'Oftalmología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 059821');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '57890123', 'Alberto', 'Guerrero Lazo', 'CMP 043208', (SELECT id FROM especialidad WHERE nombre = 'Otorrinolaringología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 043208');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '58901234', 'Verónica', 'Campos Ruiz', 'CMP 060514', (SELECT id FROM especialidad WHERE nombre = 'Otorrinolaringología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 060514');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '59012345', 'Sergio', 'Medina Córdova', 'CMP 047762', (SELECT id FROM especialidad WHERE nombre = 'Gastroenterología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 047762');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '60123456', 'Natalia', 'Herrera Soto', 'CMP 062039', (SELECT id FROM especialidad WHERE nombre = 'Gastroenterología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 062039');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '61234567', 'Andrea', 'Vílchez Pardo', 'CPsP 021344', (SELECT id FROM especialidad WHERE nombre = 'Psicología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CPsP 021344');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '62345678', 'Daniel', 'Quiroga León', 'CPsP 024781', (SELECT id FROM especialidad WHERE nombre = 'Psicología')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CPsP 024781');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '63456789', 'Karina', 'Montes Rivas', 'CNP 006512', (SELECT id FROM especialidad WHERE nombre = 'Nutrición')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CNP 006512');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '64567890', 'Luis', 'Paredes Ibáñez', 'CNP 007925', (SELECT id FROM especialidad WHERE nombre = 'Nutrición')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CNP 007925');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '65678901', 'Silvia', 'Arce Villanueva', 'CMP 063307', (SELECT id FROM especialidad WHERE nombre = 'Pediatría')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 063307');

-- Horarios de atencion de los medicos adicionales
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 038452'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 038452'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 038452'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 038452'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 038452'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 038452'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '15:00', '18:00' FROM medico m WHERE m.colegiatura = 'CMP 061278'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 044910'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 044910'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 044910'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '10:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 057733'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '10:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '10:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 057733'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '10:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '10:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 057733'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '10:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 049086'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 049086'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 049086'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 049086'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 049086'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 052117'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 052117'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 052117'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 052117'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CMP 052117'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 058640'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 058640'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 058640'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 058640'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 058640'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 058640'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:30', '13:30' FROM medico m WHERE m.colegiatura = 'CMP 046395'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:30');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:30', '13:30' FROM medico m WHERE m.colegiatura = 'CMP 046395'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:30');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:30', '13:30' FROM medico m WHERE m.colegiatura = 'CMP 046395'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:30');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:30', '13:30' FROM medico m WHERE m.colegiatura = 'CMP 046395'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:30');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:30', '13:30' FROM medico m WHERE m.colegiatura = 'CMP 046395'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:30');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 059821'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CMP 059821'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '08:00', '12:00' FROM medico m WHERE m.colegiatura = 'CMP 059821'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '09:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 043208'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '09:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 043208'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '09:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 043208'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '09:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 043208'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '09:00', '14:00' FROM medico m WHERE m.colegiatura = 'CMP 043208'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '15:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 060514'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '15:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 060514'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '15:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 060514'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '12:00' FROM medico m WHERE m.colegiatura = 'CMP 047762'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '12:00' FROM medico m WHERE m.colegiatura = 'CMP 047762'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '12:00' FROM medico m WHERE m.colegiatura = 'CMP 047762'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '12:00' FROM medico m WHERE m.colegiatura = 'CMP 047762'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '12:00' FROM medico m WHERE m.colegiatura = 'CMP 047762'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 062039'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 062039'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 062039'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '09:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '09:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '16:00', '19:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '16:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '16:00', '19:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '16:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '16:00', '19:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '16:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '16:00', '19:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '16:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '16:00', '19:00' FROM medico m WHERE m.colegiatura = 'CPsP 021344'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '16:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 024781'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 024781'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 024781'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 024781'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 024781'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '08:00', '13:00' FROM medico m WHERE m.colegiatura = 'CPsP 024781'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CNP 006512'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CNP 006512'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CNP 006512'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CNP 006512'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '08:00', '14:00' FROM medico m WHERE m.colegiatura = 'CNP 006512'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '08:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CNP 007925'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CNP 007925'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'SATURDAY', '15:00', '20:00' FROM medico m WHERE m.colegiatura = 'CNP 007925'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'SATURDAY' AND h.hora_inicio = '15:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'MONDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 063307'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'MONDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'TUESDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 063307'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'TUESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'WEDNESDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 063307'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'WEDNESDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'THURSDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 063307'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'THURSDAY' AND h.hora_inicio = '14:00');
INSERT INTO horario_atencion (medico_id, dia_semana, hora_inicio, hora_fin)
SELECT m.id, 'FRIDAY', '14:00', '19:00' FROM medico m WHERE m.colegiatura = 'CMP 063307'
  AND NOT EXISTS (SELECT 1 FROM horario_atencion h WHERE h.medico_id = m.id AND h.dia_semana = 'FRIDAY' AND h.hora_inicio = '14:00');
