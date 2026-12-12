CREATE DATABASE IF NOT EXISTS xpresscoffee_eft CHARACTER SET utf8mb4;
USE xpresscoffee_eft;
CREATE TABLE IF NOT EXISTS proveedor (rut VARCHAR(20) PRIMARY KEY,nombre VARCHAR(100) NOT NULL,telefono CHAR(9) NOT NULL,zona_origen VARCHAR(100) NOT NULL);
CREATE TABLE IF NOT EXISTS producto (codigo CHAR(7) PRIMARY KEY,nombre VARCHAR(100) NOT NULL,tipo ENUM('Bebida','Comida') NOT NULL,precio_base INT NOT NULL CHECK(precio_base BETWEEN 500 AND 12000),stock INT NOT NULL CHECK(stock>=0),estado ENUM('DISPONIBLE','BAJO_STOCK','AGOTADO') NOT NULL DEFAULT 'DISPONIBLE',proveedor_rut VARCHAR(20) NOT NULL,tamano ENUM('CHICO','MEDIANO','GRANDE'),temperatura ENUM('FRIO','CALIENTE'),tiene_leche BOOLEAN,tipo_comida ENUM('SANDWICH','PASTEL','HELADO','SNACK'),es_vegano BOOLEAN,calorias INT CHECK(calorias BETWEEN 50 AND 900),FOREIGN KEY(proveedor_rut) REFERENCES proveedor(rut));


-- Actualiza los estados de productos existentes sin borrar sus datos.
UPDATE producto
SET estado = CASE
    WHEN stock = 0 THEN 'AGOTADO'
    WHEN stock BETWEEN 1 AND 3 THEN 'BAJO_STOCK'
    ELSE 'DISPONIBLE'
END;
