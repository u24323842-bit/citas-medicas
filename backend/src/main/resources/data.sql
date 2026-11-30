-- Datos iniciales del sistema. Cada INSERT comprueba que la fila no exista,
-- por lo que el archivo puede ejecutarse en cada arranque sin duplicar datos.
-- Compatible con PostgreSQL y con H2 en modo PostgreSQL.

INSERT INTO especialidad (nombre, descripcion)
SELECT 'Medicina general', 'Atencion primaria y consultas generales'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Medicina general');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Pediatria', 'Atencion de ninos y adolescentes'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Pediatria');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Ginecologia', 'Salud de la mujer'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Ginecologia');
INSERT INTO especialidad (nombre, descripcion)
SELECT 'Odontologia', 'Salud bucal'
WHERE NOT EXISTS (SELECT 1 FROM especialidad WHERE nombre = 'Odontologia');

INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '40123456', 'Carlos', 'Ramos Diaz', 'CMP 045120', (SELECT id FROM especialidad WHERE nombre = 'Medicina general')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 045120');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '41234567', 'Maria', 'Torres Vega', 'CMP 051233', (SELECT id FROM especialidad WHERE nombre = 'Medicina general')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 051233');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '42345678', 'Lucia', 'Paredes Soto', 'CMP 048771', (SELECT id FROM especialidad WHERE nombre = 'Pediatria')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 048771');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '43456789', 'Jorge', 'Mendoza Rios', 'CMP 053902', (SELECT id FROM especialidad WHERE nombre = 'Pediatria')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 053902');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '44567890', 'Ana', 'Castillo Pena', 'CMP 047315', (SELECT id FROM especialidad WHERE nombre = 'Ginecologia')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 047315');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '45678901', 'Rosa', 'Huaman Quispe', 'CMP 055480', (SELECT id FROM especialidad WHERE nombre = 'Ginecologia')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'CMP 055480');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '46789012', 'Miguel', 'Salazar Luna', 'COP 018244', (SELECT id FROM especialidad WHERE nombre = 'Odontologia')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'COP 018244');
INSERT INTO medico (dni, nombres, apellidos, colegiatura, especialidad_id)
SELECT '47890123', 'Patricia', 'Flores Chavez', 'COP 020917', (SELECT id FROM especialidad WHERE nombre = 'Odontologia')
WHERE NOT EXISTS (SELECT 1 FROM medico WHERE colegiatura = 'COP 020917');

-- Paciente de prueba para demostraciones (DNI 12345678)
INSERT INTO paciente (dni, nombres, apellidos, telefono, correo)
SELECT '12345678', 'Juan', 'Perez Gomez', '987654321', 'juan.perez@example.com'
WHERE NOT EXISTS (SELECT 1 FROM paciente WHERE dni = '12345678');
