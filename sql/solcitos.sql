DROP DATABASE IF EXISTS solcitos;
CREATE DATABASE solcitos CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE solcitos;

CREATE TABLE nivel (
    id_nivel     INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_nivel PRIMARY KEY (id_nivel),
    CONSTRAINT uq_nivel_descripcion UNIQUE (descripcion)
);

CREATE TABLE apoderado (
    id_apoderado INT          NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(100) NOT NULL,
    CONSTRAINT pk_apoderado PRIMARY KEY (id_apoderado)
);

-- lactancia y comida_solida se usan solo para Sala Cuna (id_nivel = 1);
-- panial y siesta se usan solo para Nivel Medio (id_nivel = 2);
-- control_esfinter y cantidad_reflejo se usan solo para Nivel Transición (id_nivel = 3).
CREATE TABLE alumno (
    codigo           VARCHAR(10) NOT NULL,
    id_nivel         INT         NOT NULL,
    id_apoderado     INT         NOT NULL,
    nombre           VARCHAR(60) NOT NULL,
    apellido         VARCHAR(60) NOT NULL,
    edad             INT         NOT NULL,
    genero           VARCHAR(20) NOT NULL,
    estado           VARCHAR(20) NOT NULL,
    lactancia        BOOLEAN     NULL,
    comida_solida    BOOLEAN     NULL,
    panial           BOOLEAN     NULL,
    siesta           BOOLEAN     NULL,
    control_esfinter BOOLEAN     NULL,
    cantidad_reflejo INT         NULL,
    CONSTRAINT pk_alumno PRIMARY KEY (codigo),
    CONSTRAINT fk_alumno_nivel FOREIGN KEY (id_nivel) REFERENCES nivel (id_nivel),
    CONSTRAINT fk_alumno_apoderado FOREIGN KEY (id_apoderado) REFERENCES apoderado (id_apoderado),
    CONSTRAINT ck_alumno_edad CHECK (edad BETWEEN 0 AND 6),
    CONSTRAINT ck_alumno_genero CHECK (genero IN ('Femenino', 'Masculino')),
    CONSTRAINT ck_alumno_estado CHECK (estado IN ('PREINSCRITO', 'MATRICULADO', 'RETIRADO')),
    CONSTRAINT ck_alumno_cantidad_reflejo CHECK (cantidad_reflejo IS NULL OR cantidad_reflejo BETWEEN 0 AND 20)
);

-- Datos iniciales del catálogo de niveles
INSERT INTO nivel (id_nivel, descripcion) VALUES (1, 'Sala Cuna');
INSERT INTO nivel (id_nivel, descripcion) VALUES (2, 'Nivel Medio');
INSERT INTO nivel (id_nivel, descripcion) VALUES (3, 'Nivel Transición');

-- Datos ficticios para pruebas
INSERT INTO apoderado (nombre) VALUES ('María González');
INSERT INTO apoderado (nombre) VALUES ('Carlos Muñoz');
INSERT INTO apoderado (nombre) VALUES ('Daniela Rojas');

INSERT INTO alumno (codigo, id_nivel, id_apoderado, nombre, apellido, edad, genero, estado,
                    lactancia, comida_solida, panial, siesta, control_esfinter, cantidad_reflejo)
VALUES ('SC-0001', 1, 1, 'Sofía', 'González', 1, 'Femenino', 'MATRICULADO',
        TRUE, FALSE, NULL, NULL, NULL, NULL);

INSERT INTO alumno (codigo, id_nivel, id_apoderado, nombre, apellido, edad, genero, estado,
                    lactancia, comida_solida, panial, siesta, control_esfinter, cantidad_reflejo)
VALUES ('NM-0001', 2, 2, 'Mateo', 'Muñoz', 3, 'Masculino', 'PREINSCRITO',
        NULL, NULL, TRUE, TRUE, NULL, NULL);

INSERT INTO alumno (codigo, id_nivel, id_apoderado, nombre, apellido, edad, genero, estado,
                    lactancia, comida_solida, panial, siesta, control_esfinter, cantidad_reflejo)
VALUES ('NT-0001', 3, 3, 'Emilia', 'Rojas', 5, 'Femenino', 'MATRICULADO',
        NULL, NULL, NULL, NULL, TRUE, 2);