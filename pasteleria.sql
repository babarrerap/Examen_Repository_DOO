-- Region de creacion de la base de datos
CREATE DATABASE IF NOT EXISTS pasteleria CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pasteleria;

-- Region de borrado de objetos
DROP TABLE IF EXISTS cupcake;
DROP TABLE IF EXISTS torta;
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS cliente;

-- Region de creacion de tablas
CREATE TABLE cliente (
                         rut             VARCHAR(10) NOT NULL,
                         nombre_completo VARCHAR(60) NOT NULL,
                         telefono        CHAR(9)     NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (rut),
                         CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
    );

CREATE TABLE pedido (
                        codigo          CHAR(5)      NOT NULL,
                        sabor_base      VARCHAR(20)  NOT NULL,
                        observaciones   VARCHAR(200) NOT NULL DEFAULT '',
                        estado          VARCHAR(20)  NOT NULL DEFAULT 'Recibido',
                        cupon_descuento BOOLEAN      NOT NULL DEFAULT FALSE,
                        rut_cliente     VARCHAR(10)  NOT NULL,
                        CONSTRAINT pk_pedido PRIMARY KEY (codigo)
);

CREATE TABLE torta (
                       codigo                   CHAR(5)     NOT NULL,
                       porciones                INT(3)         NOT NULL,
                       relleno                  VARCHAR(20) NOT NULL,
                       decoracion_personalizada BOOLEAN     NOT NULL DEFAULT FALSE,
                       CONSTRAINT pk_torta PRIMARY KEY (codigo),
                       CONSTRAINT ck_torta_porciones CHECK (porciones BETWEEN 1 AND 50),
                       CONSTRAINT ck_torta_relleno CHECK (relleno IN ('Manjar', 'Crema pastelera', 'Frambuesa', 'Chocolate'))
);

CREATE TABLE cupcake (
                         codigo      CHAR(5)     NOT NULL,
                         unidades    INT(3)         NOT NULL,
                         cobertura   VARCHAR(20) NOT NULL,
                         con_relleno BOOLEAN     NOT NULL DEFAULT FALSE,
                         CONSTRAINT pk_cupcake PRIMARY KEY (codigo),
                         CONSTRAINT ck_cupcake_unidades CHECK (unidades BETWEEN 1 AND 100),
                         CONSTRAINT ck_cupcake_cobertura CHECK (cobertura IN ('Buttercream', 'Ganache', 'Fondant'))
);

-- Region de llaves foraneas
ALTER TABLE pedido
    ADD CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut);

ALTER TABLE torta
    ADD CONSTRAINT fk_torta_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE;

ALTER TABLE cupcake
    ADD CONSTRAINT fk_cupcake_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE;

-- Region de inserciones (datos ficticios de ejemplo)
INSERT INTO cliente (rut, nombre_completo, telefono) VALUES ('12345678-5', 'Ana Perez Soto', '912345678');
INSERT INTO cliente (rut, nombre_completo, telefono) VALUES ('11111111-1', 'Luis Rojas Vega', '987654321');

INSERT INTO pedido (codigo, sabor_base, observaciones, estado, cupon_descuento, rut_cliente)
VALUES ('T0001', 'Vainilla', 'Sin nueces', 'Recibido', TRUE, '12345678-5');
INSERT INTO torta (codigo, porciones, relleno, decoracion_personalizada)
VALUES ('T0001', 20, 'Manjar', TRUE);

INSERT INTO pedido (codigo, sabor_base, observaciones, estado, cupon_descuento, rut_cliente)
VALUES ('C0001', 'Chocolate', '', 'Recibido', FALSE, '11111111-1');
INSERT INTO cupcake (codigo, unidades, cobertura, con_relleno)
VALUES ('C0001', 12, 'Ganache', TRUE);