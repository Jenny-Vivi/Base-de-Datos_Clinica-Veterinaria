USE ClinicVeterinario;

SELECT * from Especialidad;

-- Agregar
INSERT INTO Veterinario (codVeterinario, nombresVeterinario, apellidosVeterinario,fechaNacimientoVeterinario) VALUES (1, 'luis', 'Fajardo', 15-10-2005);

-- Existencia Veterinario
SELECT * FROM Veterinario WHERE codVeterinario = 1;

-- Codigo del veterinario
SELECT nombresVeterinario, apellidosVeterinario FROM Veterinario WHERE codVeterinario = 1;

-- Insertar especialidad
INSERT INTO VeterinarioEspecialidad (codVeterinario, codEspecialidad ) VALUES (1, 'Cardiologia');

-- Buscar Veterinario
SELECT v.nombresVeterinario, v.apellidosVeterinario, v.fechaNacimientoVeterinario, e.nombreEspecialidad "
                     "FROM Veterinario v 
                    INNER JOIN VeterinarioEspecialidad ve ON v.codVeterinario = ve.codVeterinario 
                    INNER JOIN Especialidad e ON ve.codEspecialidad = e.codEspecialidad
                    WHERE v.codVeterinario = 1;
                    
-- Actualizar Veterinario
UPDATE Veterinario SET nombresVeterinario = ?, apellidosVeterinario = ?, fechaNacimientoVeterinario = ? WHERE codVeterinario = 1;

-- Eliminar Veterinario Especialidad
DELETE FROM VeterinarioEspecialidad WHERE codVeterinario = 1;

-- Eliminar Veterinario
DELETE FROM Veterinario WHERE codVeterinario = 1;

-- Existencia del codigo veterinario
SELECT 1 FROM Veterinario WHERE codVeterinario = 1;
SELECT 
    v.nombresVeterinario AS Nombre,
    v.apellidosVeterinario AS Apellido,
    v.fechaNacimientoVeterinario AS FechaNacimiento,
    e.nombreEspecialidad AS Especialidad
FROM 
    Veterinario v
INNER JOIN VeterinarioEspecialidad ve ON v.codVeterinario = ve.codVeterinario
INNER JOIN Especialidad e ON ve.codEspecialidad = e.codEspecialidad;
