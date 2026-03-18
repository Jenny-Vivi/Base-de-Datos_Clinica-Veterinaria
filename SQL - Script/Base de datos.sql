 -- DROP DATABASE ClinicVeterinario;   
  
-- Crear base de datos
CREATE DATABASE ClinicVeterinario;
USE ClinicVeterinario;

-- Tabla Especialidades
create table Especialidad(
	codEspecialidad int not null auto_increment,
    primary key(codEspecialidad),
    nombreEspecialidad varchar(50)
);

-- Tabla Veterinarios
 create table Veterinario(
	codVeterinario int not null auto_increment,
    primary key(codVeterinario),
	nombresVeterinario varchar(50),
	apellidosVeterinario varchar(50),
    fechaNacimientoVeterinario varchar(10)
 );
-- Tabla intermedia: veterinario_especialidad
create table VeterinarioEspecialidad(
	codVeterinarioEspecialidad int not null auto_increment,
	primary key(codVeterinarioEspecialidad),
	codVeterinario INT,
    codEspecialidad INT,
    FOREIGN KEY (codEspecialidad) REFERENCES especialidad(codEspecialidad) ON DELETE CASCADE

 );
 Alter table VeterinarioEspecialidad
add constraint FK_id_VeterinarioEspecialidadVeterinario foreign key (codVeterinario) references Veterinario(codVeterinario),
add	constraint FK_id_VeterinarioEspecialidadEspecialidad foreign key (codEspecialidad) references Especialidad(codEspecialidad);
