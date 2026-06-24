-- =====================================================================
-- SCRIPT DE DESPLIEGUE DE BASE DE DATOS - ORACLE 21C XE
-- Autor: Andrés Montoya Córdoba
-- =====================================================================

-- NOTA PARA EL INSTALADOR: 
-- Inicia sesión en SQL*Plus como administrador (system) antes de ejecutar.
-- Ejemplo: sqlplus system/TuClave@localhost:1521/XEPDB1

-- 1. Forzar la sesión a la Base de Datos Enchufable (Pluggable Database)
-- En Oracle 21c, los usuarios no deben crearse en el contenedor principal.
ALTER SESSION SET CONTAINER = XEPDB1;

-- 2. Creación del espacio de almacenamiento (Tablespace)
-- Se usa REUSE por si el archivo de datos ya existía en un intento previo.
CREATE TABLESPACE DATOS 
DATAFILE 'datos.dbf' 
SIZE 100M 
REUSE
AUTOEXTEND ON NEXT 10M 
MAXSIZE UNLIMITED;

-- 3. Creación del Usuario / Esquema de trabajo
-- Puedes cambiar '1083' por la contraseña que prefieras.
CREATE USER Poli01 
IDENTIFIED BY 1083
DEFAULT TABLESPACE DATOS
TEMPORARY TABLESPACE temp;

-- 4. Asignación de Permisos de conexión, creación y escritura
GRANT CONNECT, RESOURCE, CREATE SESSION TO Poli01;
ALTER USER Poli01 QUOTA UNLIMITED ON DATOS;

-- 5. Cambio de sesión al nuevo usuario
-- A partir de esta línea, SQL*Plus cambiará de SYSTEM a Poli01
-- para garantizar que las tablas queden en el esquema correcto.
CONNECT Poli01/1083@localhost:1521/XEPDB1;

-- =====================================================================
-- FIN DE LA PREPARACIÓN. INICIO DE ESTRUCTURA Y DATOS.
-- =====================================================================

CREATE TABLE PAISES (
    pais_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pais_nombre VARCHAR2(100) NOT NULL
);


CREATE TABLE CIUDADES (
    ciud_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ciud_nombre VARCHAR2(100) NOT NULL,
    ciud_pais_ID NUMBER,
    CONSTRAINT fk_ciud_pais FOREIGN KEY (ciud_pais_ID) REFERENCES PAISES(pais_ID)
);


CREATE TABLE LOCALIZACIONES (
    localiz_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    localiz_direccion VARCHAR2(150),
    localiz_ciudad_ID NUMBER,
    CONSTRAINT fk_loc_ciudad FOREIGN KEY (localiz_ciudad_ID) REFERENCES CIUDADES(ciud_ID)
);


CREATE TABLE DEPARTAMENTOS (
    dpto_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dpto_nombre VARCHAR2(100) NOT NULL,
    dpto_localiz_ID NUMBER,
    CONSTRAINT fk_dpto_loc FOREIGN KEY (dpto_localiz_ID) REFERENCES LOCALIZACIONES(localiz_ID)
);


CREATE TABLE CARGOS (
    cargo_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cargo_nombre VARCHAR2(100) NOT NULL,
    cargo_sueldo_minimo NUMBER(10,2),
    cargo_sueldo_maximo NUMBER(10,2)
);


CREATE TABLE EMPLEADOS (
    empl_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    empl_primer_nombre VARCHAR2(50) NOT NULL,
    empl_segundo_nombre VARCHAR2(50),
    empl_email VARCHAR2(100) UNIQUE,
    empl_fecha_nac DATE,
    empl_sueldo NUMBER(10,2),
    empl_comision NUMBER(5,2),
    empl_cargo_ID NUMBER,
    empl_Gerente_ID NUMBER,
    empl_dpto_ID NUMBER,
    CONSTRAINT fk_empl_cargo FOREIGN KEY (empl_cargo_ID) REFERENCES CARGOS(cargo_ID),
    CONSTRAINT fk_empl_gerente FOREIGN KEY (empl_Gerente_ID) REFERENCES EMPLEADOS(empl_ID),
    CONSTRAINT fk_empl_dpto FOREIGN KEY (empl_dpto_ID) REFERENCES DEPARTAMENTOS(dpto_ID)
);


CREATE TABLE HISTORICO (
    emphist_ID NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    emphist_fecha_retiro DATE,
    emphist_empl_ID NUMBER,
    emphist_cargo_ID NUMBER,
    emphist_dpto_ID NUMBER,
    CONSTRAINT fk_hist_empl FOREIGN KEY (emphist_empl_ID) REFERENCES EMPLEADOS(empl_ID),
    CONSTRAINT fk_hist_cargo FOREIGN KEY (emphist_cargo_ID) REFERENCES CARGOS(cargo_ID),
    CONSTRAINT fk_hist_dpto FOREIGN KEY (emphist_dpto_ID) REFERENCES DEPARTAMENTOS(dpto_ID)
);

-- Países (Todos los ID serán 1, 2, 3, 4, 5 automáticamente)
INSERT INTO PAISES (pais_nombre) VALUES ('Colombia');
INSERT INTO PAISES (pais_nombre) VALUES ('México');
INSERT INTO PAISES (pais_nombre) VALUES ('Perú');
INSERT INTO PAISES (pais_nombre) VALUES ('Chile');
INSERT INTO PAISES (pais_nombre) VALUES ('Argentina');

-- Ciudades (Todas apuntan al pais_ID = 1, es decir, Colombia)
INSERT INTO CIUDADES (ciud_nombre, ciud_pais_ID) VALUES ('Zarzal', 1);
INSERT INTO CIUDADES (ciud_nombre, ciud_pais_ID) VALUES ('Cali', 1);
INSERT INTO CIUDADES (ciud_nombre, ciud_pais_ID) VALUES ('Tuluá', 1);
INSERT INTO CIUDADES (ciud_nombre, ciud_pais_ID) VALUES ('Bogotá', 1);
INSERT INTO CIUDADES (ciud_nombre, ciud_pais_ID) VALUES ('Medellín', 1);

-- Localizaciones (Sedes físicas)
INSERT INTO LOCALIZACIONES (localiz_direccion, localiz_ciudad_ID) VALUES ('Calle 10 # 5-20 Centro', 1);
INSERT INTO LOCALIZACIONES (localiz_direccion, localiz_ciudad_ID) VALUES ('Cra 100 # 11-60 Sur', 2);
INSERT INTO LOCALIZACIONES (localiz_direccion, localiz_ciudad_ID) VALUES ('Calle Sarmiento # 25-10', 3);
INSERT INTO LOCALIZACIONES (localiz_direccion, localiz_ciudad_ID) VALUES ('Av El Dorado # 68-50', 4);
INSERT INTO LOCALIZACIONES (localiz_direccion, localiz_ciudad_ID) VALUES ('Cra 43A # 1-50 Poblado', 5);

-- Departamentos de la empresa (Contabilidad, Sistemas, etc.)
INSERT INTO DEPARTAMENTOS (dpto_nombre, dpto_localiz_ID) VALUES ('Administración', 1);
INSERT INTO DEPARTAMENTOS (dpto_nombre, dpto_localiz_ID) VALUES ('Contabilidad y Costos', 2);
INSERT INTO DEPARTAMENTOS (dpto_nombre, dpto_localiz_ID) VALUES ('Desarrollo de Software', 3);
INSERT INTO DEPARTAMENTOS (dpto_nombre, dpto_localiz_ID) VALUES ('Ventas', 4);
INSERT INTO DEPARTAMENTOS (dpto_nombre, dpto_localiz_ID) VALUES ('Recursos Humanos', 5);

-- Cargos y rangos salariales
INSERT INTO CARGOS (cargo_nombre, cargo_sueldo_minimo, cargo_sueldo_maximo) 
VALUES ('Gerente General', 6000000, 15000000);
INSERT INTO CARGOS (cargo_nombre, cargo_sueldo_minimo, cargo_sueldo_maximo) 
VALUES ('Auxiliar de Costos', 1500000, 3000000);
INSERT INTO CARGOS (cargo_nombre, cargo_sueldo_minimo, cargo_sueldo_maximo) 
VALUES ('Desarrollador de Software', 3500000, 7000000);
INSERT INTO CARGOS (cargo_nombre, cargo_sueldo_minimo, cargo_sueldo_maximo) 
VALUES ('Asesor Comercial', 1300000, 2500000);
INSERT INTO CARGOS (cargo_nombre, cargo_sueldo_minimo, cargo_sueldo_maximo) 
VALUES ('Administrador de Base de Datos', 4000000, 8000000);

-- Empleados
-- 1. Gerente (Sin jefe)
INSERT INTO EMPLEADOS (empl_primer_nombre, empl_segundo_nombre, empl_email, empl_fecha_nac, empl_sueldo, empl_comision, empl_cargo_ID, empl_Gerente_ID, empl_dpto_ID) 
VALUES ('Carlos', 'Arturo', 'carlos.gerencia@empresa.com.co', TO_DATE('1980-05-15', 'YYYY-MM-DD'), 8500000, 0, 1, NULL, 1);

-- 2. Auxiliar de Costos (Reporta al ID 1)
INSERT INTO EMPLEADOS (empl_primer_nombre, empl_segundo_nombre, empl_email, empl_fecha_nac, empl_sueldo, empl_comision, empl_cargo_ID, empl_Gerente_ID, empl_dpto_ID) 
VALUES ('Maria', 'Fernanda', 'mafe.costos@empresa.com.co', TO_DATE('1995-11-20', 'YYYY-MM-DD'), 2200000, 0, 2, 1, 2);

-- 3. Desarrollador (Reporta al ID 1)
INSERT INTO EMPLEADOS (empl_primer_nombre, empl_segundo_nombre, empl_email, empl_fecha_nac, empl_sueldo, empl_comision, empl_cargo_ID, empl_Gerente_ID, empl_dpto_ID) 
VALUES ('Juan', 'David', 'jd.dev@empresa.com.co', TO_DATE('1998-03-10', 'YYYY-MM-DD'), 4500000, 0, 3, 1, 3);

-- 4. Asesor (Reporta al ID 1, con comisión)
INSERT INTO EMPLEADOS (empl_primer_nombre, empl_segundo_nombre, empl_email, empl_fecha_nac, empl_sueldo, empl_comision, empl_cargo_ID, empl_Gerente_ID, empl_dpto_ID) 
VALUES ('Valentina', NULL, 'valentina.ventas@empresa.com.co', TO_DATE('2000-08-25', 'YYYY-MM-DD'), 1500000, 5.5, 4, 1, 4);

-- 5. DBA (Reporta al ID 1)
INSERT INTO EMPLEADOS (empl_primer_nombre, empl_segundo_nombre, empl_email, empl_fecha_nac, empl_sueldo, empl_comision, empl_cargo_ID, empl_Gerente_ID, empl_dpto_ID) 
VALUES ('Jhon', 'Alexander', 'jhon.dba@empresa.com.co', TO_DATE('1992-12-05', 'YYYY-MM-DD'), 5000000, 0, 5, 1, 3);


-- Histórico (Simulando cargos pasados de los empleados actuales)
INSERT INTO HISTORICO (emphist_fecha_retiro, emphist_empl_ID, emphist_cargo_ID, emphist_dpto_ID) 
VALUES (TO_DATE('2023-12-31', 'YYYY-MM-DD'), 2, 4, 4);

INSERT INTO HISTORICO (emphist_fecha_retiro, emphist_empl_ID, emphist_cargo_ID, emphist_dpto_ID) 
VALUES (TO_DATE('2024-06-15', 'YYYY-MM-DD'), 3, 2, 2);

INSERT INTO HISTORICO (emphist_fecha_retiro, emphist_empl_ID, emphist_cargo_ID, emphist_dpto_ID) 
VALUES (TO_DATE('2022-10-30', 'YYYY-MM-DD'), 5, 3, 3);

INSERT INTO HISTORICO (emphist_fecha_retiro, emphist_empl_ID, emphist_cargo_ID, emphist_dpto_ID) 
VALUES (TO_DATE('2025-01-20', 'YYYY-MM-DD'), 4, 4, 4);

INSERT INTO HISTORICO (emphist_fecha_retiro, emphist_empl_ID, emphist_cargo_ID, emphist_dpto_ID) 
VALUES (TO_DATE('2021-08-10', 'YYYY-MM-DD'), 1, 2, 2);

COMMIT;