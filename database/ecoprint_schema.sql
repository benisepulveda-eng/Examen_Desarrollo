CREATE DATABASE IF NOT EXISTS eco_print
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'alumno_java'@'localhost'
  IDENTIFIED BY 'hikari1348.';

GRANT SELECT, INSERT, UPDATE, DELETE
      ON eco_print.*
          TO 'alumno_java'@'localhost';

USE eco_print;

CREATE TABLE tipos_orden (
                             id     TINYINT UNSIGNED NOT NULL,
                             nombre VARCHAR(20)      NOT NULL,
                             CONSTRAINT pk_tipos_orden        PRIMARY KEY (id),
                             CONSTRAINT uq_tipos_orden_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE estados_orden (
                               id        TINYINT UNSIGNED NOT NULL,
                               nombre    VARCHAR(20)      NOT NULL,
                               es_final  BOOLEAN          NOT NULL DEFAULT FALSE,
                               CONSTRAINT pk_estados_orden        PRIMARY KEY (id),
                               CONSTRAINT uq_estados_orden_nombre UNIQUE (nombre)
) ENGINE=InnoDB;


CREATE TABLE modalidades_impresion (
                                       id             TINYINT UNSIGNED NOT NULL,
                                       nombre         VARCHAR(20)      NOT NULL,
                                       tarifa_pagina  INT UNSIGNED     NOT NULL,
                                       CONSTRAINT pk_modalidades        PRIMARY KEY (id),
                                       CONSTRAINT uq_modalidades_nombre UNIQUE (nombre),
                                       CONSTRAINT ck_modalidades_tarifa CHECK (tarifa_pagina > 0)
) ENGINE=InnoDB;


CREATE TABLE tamanos_afiche (
                                id      TINYINT UNSIGNED NOT NULL,
                                nombre  VARCHAR(5)       NOT NULL,
                                tarifa  INT UNSIGNED     NOT NULL,
                                CONSTRAINT pk_tamanos        PRIMARY KEY (id),
                                CONSTRAINT uq_tamanos_nombre UNIQUE (nombre),
                                CONSTRAINT ck_tamanos_tarifa CHECK (tarifa > 0)
) ENGINE=InnoDB;


CREATE TABLE acabados_afiche (
                                 id       TINYINT UNSIGNED NOT NULL,
                                 nombre   VARCHAR(20)      NOT NULL,
                                 recargo  INT UNSIGNED     NOT NULL DEFAULT 0,
                                 CONSTRAINT pk_acabados        PRIMARY KEY (id),
                                 CONSTRAINT uq_acabados_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE clientes (
                          codigo          VARCHAR(8)   NOT NULL,
                          nombre          VARCHAR(120) NOT NULL,
                          correo          VARCHAR(150) NOT NULL,
                          fecha_registro  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT pk_clientes        PRIMARY KEY (codigo),
                          CONSTRAINT uq_clientes_correo UNIQUE (correo),
                          CONSTRAINT ck_clientes_codigo CHECK (REGEXP_LIKE(codigo, '^CLI-[0-9]{4}$', 'c')),
                          CONSTRAINT ck_clientes_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
                          CONSTRAINT ck_clientes_correo CHECK (REGEXP_LIKE(correo, '^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+([.][A-Za-z0-9-]+)*[.][A-Za-z]{2,}$'))
) ENGINE=InnoDB;

CREATE INDEX idx_clientes_nombre ON clientes (nombre);

CREATE TABLE ordenes_impresion (
                                   codigo           VARCHAR(8)       NOT NULL,
                                   tipo_orden_id    TINYINT UNSIGNED NOT NULL,
                                   descripcion      VARCHAR(255)     NOT NULL,
                                   cantidad_copias  SMALLINT UNSIGNED NOT NULL,
                                   estado_id        TINYINT UNSIGNED NOT NULL DEFAULT 1,       -- 1 = Pendiente (C6)
                                   cliente_codigo   VARCHAR(8)       NOT NULL,
                                   fecha_registro   DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,   -- [SUPUESTO]
                                   CONSTRAINT pk_ordenes PRIMARY KEY (codigo),

                                   CONSTRAINT uq_ordenes_codigo_tipo UNIQUE (codigo, tipo_orden_id),
                                   CONSTRAINT ck_ordenes_codigo      CHECK (REGEXP_LIKE(codigo, '^IMP-[0-9]{4}$', 'c')),
                                   CONSTRAINT ck_ordenes_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
                                   CONSTRAINT ck_ordenes_copias      CHECK (cantidad_copias BETWEEN 1 AND 100),
                                   CONSTRAINT fk_ordenes_tipo    FOREIGN KEY (tipo_orden_id) REFERENCES tipos_orden (id)
                                       ON UPDATE RESTRICT ON DELETE RESTRICT,
                                   CONSTRAINT fk_ordenes_estado  FOREIGN KEY (estado_id)     REFERENCES estados_orden (id)
                                       ON UPDATE RESTRICT ON DELETE RESTRICT,
                                   CONSTRAINT fk_ordenes_cliente FOREIGN KEY (cliente_codigo) REFERENCES clientes (codigo)
                                       ON UPDATE CASCADE  ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_ordenes_cliente ON ordenes_impresion (cliente_codigo);
CREATE INDEX idx_ordenes_estado  ON ordenes_impresion (estado_id);
CREATE INDEX idx_ordenes_tipo    ON ordenes_impresion (tipo_orden_id);

CREATE TABLE documentos (
                            codigo         VARCHAR(8)        NOT NULL,
                            tipo_orden_id  TINYINT UNSIGNED  NOT NULL DEFAULT 1,        -- 1 = Documento
                            numero_paginas SMALLINT UNSIGNED NOT NULL,
                            modalidad_id   TINYINT UNSIGNED  NOT NULL,
                            CONSTRAINT pk_documentos PRIMARY KEY (codigo),
                            CONSTRAINT ck_documentos_tipo     CHECK (tipo_orden_id = 1),
                            CONSTRAINT ck_documentos_paginas  CHECK (numero_paginas BETWEEN 1 AND 500),
                            CONSTRAINT fk_documentos_orden FOREIGN KEY (codigo, tipo_orden_id)
                                REFERENCES ordenes_impresion (codigo, tipo_orden_id)
                                ON UPDATE RESTRICT ON DELETE CASCADE,
                            CONSTRAINT fk_documentos_modalidad FOREIGN KEY (modalidad_id)
                                REFERENCES modalidades_impresion (id)
                                ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_documentos_modalidad ON documentos (modalidad_id);

CREATE TABLE afiches (
                         codigo         VARCHAR(8)       NOT NULL,
                         tipo_orden_id  TINYINT UNSIGNED NOT NULL DEFAULT 2,
                         tamano_id      TINYINT UNSIGNED NOT NULL,
                         acabado_id     TINYINT UNSIGNED NOT NULL,
                         CONSTRAINT pk_afiches PRIMARY KEY (codigo),
                         CONSTRAINT ck_afiches_tipo CHECK (tipo_orden_id = 2),
                         CONSTRAINT fk_afiches_orden FOREIGN KEY (codigo, tipo_orden_id)
                             REFERENCES ordenes_impresion (codigo, tipo_orden_id)
                             ON UPDATE RESTRICT ON DELETE CASCADE,
                         CONSTRAINT fk_afiches_tamano  FOREIGN KEY (tamano_id)  REFERENCES tamanos_afiche (id)
                             ON UPDATE RESTRICT ON DELETE RESTRICT,
                         CONSTRAINT fk_afiches_acabado FOREIGN KEY (acabado_id) REFERENCES acabados_afiche (id)
                             ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_afiches_tamano  ON afiches (tamano_id);
CREATE INDEX idx_afiches_acabado ON afiches (acabado_id);

INSERT INTO tipos_orden (id, nombre) VALUES (1, 'Documento'), (2, 'Afiche');

INSERT INTO estados_orden (id, nombre, es_final) VALUES
                                                     (1, 'Pendiente',  FALSE),
                                                     (2, 'En proceso', FALSE),
                                                     (3, 'Finalizada', TRUE);

INSERT INTO modalidades_impresion (id, nombre, tarifa_pagina) VALUES
                                                                  (1, 'Blanco y negro', 50),
                                                                  (2, 'Color',         150);

INSERT INTO tamanos_afiche (id, nombre, tarifa) VALUES
                                                    (1, 'A3', 2000),
                                                    (2, 'A2', 3500);

INSERT INTO acabados_afiche (id, nombre, recargo) VALUES
                                                      (1, 'Mate',       0),
                                                      (2, 'Brillante', 500);

DELIMITER $$

CREATE TRIGGER trg_ordenes_bi BEFORE INSERT ON ordenes_impresion
    FOR EACH ROW
BEGIN
    IF NEW.estado_id <> 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Toda orden nueva debe iniciar en estado Pendiente (C6).';
END IF;
END$$

CREATE TRIGGER trg_ordenes_bu BEFORE UPDATE ON ordenes_impresion
    FOR EACH ROW
BEGIN
    IF NEW.codigo <> OLD.codigo THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El código de la orden es inmutable (C5).';
END IF;
IF NEW.tipo_orden_id <> OLD.tipo_orden_id THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede cambiar el tipo de una orden ya registrada.';
END IF;
    IF OLD.estado_id = 3 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede editar una orden Finalizada (R1).';
END IF;
    IF NEW.estado_id <> OLD.estado_id AND NEW.estado_id <> OLD.estado_id + 1 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Transición de estado no permitida (R1): solo se puede avanzar al estado siguiente.';
END IF;
END$$

CREATE TRIGGER trg_ordenes_bd BEFORE DELETE ON ordenes_impresion
    FOR EACH ROW
BEGIN
    IF OLD.estado_id = 3 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede eliminar una orden Finalizada (R1).';
END IF;
END$$

CREATE TRIGGER trg_documentos_bu BEFORE UPDATE ON documentos
    FOR EACH ROW
BEGIN
    IF (SELECT estado_id FROM ordenes_impresion WHERE codigo = OLD.codigo) = 3 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'No se puede editar un documento de una orden Finalizada (R1).';
END IF;
END$$

CREATE TRIGGER trg_afiches_bu BEFORE UPDATE ON afiches
    FOR EACH ROW
BEGIN
    IF (SELECT estado_id FROM ordenes_impresion WHERE codigo = OLD.codigo) = 3 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'No se puede editar un afiche de una orden Finalizada (R1).';
END IF;
END$$

DELIMITER ;

CREATE OR REPLACE VIEW v_ordenes_detalle AS
SELECT  o.codigo,
        t.nombre              AS tipo_orden,
        o.descripcion,
        o.cantidad_copias,
        e.nombre              AS estado,
        d.numero_paginas,
        m.nombre              AS modalidad,
        tz.nombre             AS tamano,
        ac.nombre             AS acabado,
        c.codigo              AS cli_codigo,
        c.nombre              AS cli_nombre,
        c.correo              AS cli_correo,
        CASE o.tipo_orden_id
            WHEN 1 THEN o.cantidad_copias * d.numero_paginas * m.tarifa_pagina
            WHEN 2 THEN o.cantidad_copias * (tz.tarifa + ac.recargo)
            END                   AS valor_total
FROM ordenes_impresion o
         JOIN tipos_orden   t  ON t.id = o.tipo_orden_id
         JOIN estados_orden e  ON e.id = o.estado_id
         JOIN clientes      c  ON c.codigo = o.cliente_codigo
         LEFT JOIN documentos             d  ON d.codigo = o.codigo
         LEFT JOIN modalidades_impresion  m  ON m.id = d.modalidad_id
         LEFT JOIN afiches                a  ON a.codigo = o.codigo
         LEFT JOIN tamanos_afiche         tz ON tz.id = a.tamano_id
         LEFT JOIN acabados_afiche        ac ON ac.id = a.acabado_id;

INSERT INTO clientes (codigo, nombre, correo) VALUES
                                                  ('CLI-0001', 'Camila Rojas',   'camila.rojas@ecoprint-demo.cl'),
                                                  ('CLI-0002', 'Matias Vega',    'matias.vega@ecoprint-demo.cl'),
                                                  ('CLI-0003', 'Valentina Soto', 'valentina.soto@ecoprint-demo.cl'),
                                                  ('CLI-0004', 'Diego Fuentes',  'diego.fuentes@ecoprint-demo.cl');   -- cliente sin órdenes (0..N)

START TRANSACTION;

INSERT INTO ordenes_impresion (codigo, tipo_orden_id, descripcion, cantidad_copias, cliente_codigo) VALUES
                                                                                                        ('IMP-0001', 1, 'Informe trimestral ilustrado',   2, 'CLI-0001'),
                                                                                                        ('IMP-0002', 2, 'Afiche feria sustentable',       3, 'CLI-0002'),
                                                                                                        ('IMP-0003', 1, 'Apuntes de estudio',            10, 'CLI-0001'),
                                                                                                        ('IMP-0004', 2, 'Afiche taller de reciclaje',     5, 'CLI-0003'),
                                                                                                        ('IMP-0005', 1, 'Manual de usuario',              1, 'CLI-0003'),
                                                                                                        ('IMP-0006', 2, 'Afiche campaña de limpieza',     4, 'CLI-0002');

INSERT INTO documentos (codigo, numero_paginas, modalidad_id) VALUES
                                                                  ('IMP-0001', 10,  2),
                                                                  ('IMP-0003', 40,  1),
                                                                  ('IMP-0005', 500, 1);

INSERT INTO afiches (codigo, tamano_id, acabado_id) VALUES
                                                        ('IMP-0002', 2, 2),
                                                        ('IMP-0004', 1, 1),
                                                        ('IMP-0006', 1, 2);

COMMIT;

UPDATE ordenes_impresion SET estado_id = 2 WHERE codigo IN ('IMP-0002', 'IMP-0003', 'IMP-0004');
UPDATE ordenes_impresion SET estado_id = 3 WHERE codigo = 'IMP-0004';