CREATE TABLE IF NOT EXISTS ciudad (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre_ciudad VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS aerolinea (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre_aerolinea VARCHAR(120) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS aeropuerto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre_aeropuerto VARCHAR(150) NOT NULL,
    ciudad_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_aeropuerto_ciudad FOREIGN KEY (ciudad_id) REFERENCES ciudad (id)
);

CREATE TABLE IF NOT EXISTS avion (
    numero_avion BIGINT NOT NULL AUTO_INCREMENT,
    marca_avion VARCHAR(120) NOT NULL,
    PRIMARY KEY (numero_avion)
);

CREATE TABLE IF NOT EXISTS asiento (
    id_asiento BIGINT NOT NULL AUTO_INCREMENT,
    fila_asiento INT NOT NULL,
    letra_asiento CHAR(1) NOT NULL,
    clase_asiento VARCHAR(20) NOT NULL,
    avion_id BIGINT NULL,
    PRIMARY KEY (id_asiento),
    CONSTRAINT fk_asiento_avion FOREIGN KEY (avion_id) REFERENCES avion (numero_avion)
);

CREATE TABLE IF NOT EXISTS piloto (
    numero_piloto BIGINT NOT NULL AUTO_INCREMENT,
    dni_persona INT NOT NULL,
    nombre_persona VARCHAR(100) NOT NULL,
    apellido_persona VARCHAR(100) NOT NULL,
    PRIMARY KEY (numero_piloto)
);

CREATE TABLE IF NOT EXISTS fecha (
    id_fecha BIGINT NOT NULL AUTO_INCREMENT,
    fecha DATE NOT NULL,
    PRIMARY KEY (id_fecha)
);

CREATE TABLE IF NOT EXISTS vuelo (
    numero_vuelo BIGINT NOT NULL AUTO_INCREMENT,
    avion_id BIGINT NOT NULL,
    aerolinea VARCHAR(120) NOT NULL,
    piloto_id BIGINT NOT NULL,
    fecha_id BIGINT NOT NULL,
    PRIMARY KEY (numero_vuelo),
    CONSTRAINT fk_vuelo_avion FOREIGN KEY (avion_id) REFERENCES avion (numero_avion),
    CONSTRAINT fk_vuelo_piloto FOREIGN KEY (piloto_id) REFERENCES piloto (numero_piloto),
    CONSTRAINT fk_vuelo_fecha FOREIGN KEY (fecha_id) REFERENCES fecha (id_fecha)
);

CREATE TABLE IF NOT EXISTS vuelo_escala (
    numero_vuelo BIGINT NOT NULL,
    id_aeropuerto BIGINT NOT NULL,
    PRIMARY KEY (numero_vuelo, id_aeropuerto),
    CONSTRAINT fk_vuelo_escala_vuelo FOREIGN KEY (numero_vuelo) REFERENCES vuelo (numero_vuelo),
    CONSTRAINT fk_vuelo_escala_aeropuerto FOREIGN KEY (id_aeropuerto) REFERENCES aeropuerto (id)
);

CREATE TABLE IF NOT EXISTS tarifa (
    numero_tarifa BIGINT NOT NULL AUTO_INCREMENT,
    impuesto_tarifa DECIMAL(12, 2) NOT NULL,
    precio_tarifa DECIMAL(12, 2) NOT NULL,
    clase_tarifa VARCHAR(20) NOT NULL,
    vuelo_id BIGINT NOT NULL,
    PRIMARY KEY (numero_tarifa),
    CONSTRAINT fk_tarifa_vuelo FOREIGN KEY (vuelo_id) REFERENCES vuelo (numero_vuelo)
);

CREATE TABLE IF NOT EXISTS tarjeta (
    numero_pago BIGINT NOT NULL AUTO_INCREMENT,
    cantidad_pago DECIMAL(12, 2) NOT NULL,
    ultimos_digitos VARCHAR(4) NOT NULL,
    tipo_tarjeta VARCHAR(20) NOT NULL,
    PRIMARY KEY (numero_pago)
);

CREATE TABLE IF NOT EXISTS usuario (
    numero_usuario BIGINT NOT NULL AUTO_INCREMENT,
    dni_persona INT NOT NULL,
    nombre_persona VARCHAR(100) NOT NULL,
    apellido_persona VARCHAR(100) NOT NULL,
    contrasena_usuario VARCHAR(255) NOT NULL,
    correo_electronico_usuario VARCHAR(150) NOT NULL,
    PRIMARY KEY (numero_usuario),
    CONSTRAINT uk_usuario_email UNIQUE (correo_electronico_usuario)
);

CREATE TABLE IF NOT EXISTS consulta (
    numero_consulta BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    vuelo_id BIGINT NOT NULL,
    PRIMARY KEY (numero_consulta),
    CONSTRAINT fk_consulta_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (numero_usuario),
    CONSTRAINT fk_consulta_vuelo FOREIGN KEY (vuelo_id) REFERENCES vuelo (numero_vuelo)
);

CREATE TABLE IF NOT EXISTS reserva (
    numero_reserva BIGINT NOT NULL AUTO_INCREMENT,
    vuelo_reservado_id BIGINT NOT NULL,
    pago_id BIGINT NOT NULL,
    PRIMARY KEY (numero_reserva),
    CONSTRAINT uk_reserva_pago UNIQUE (pago_id),
    CONSTRAINT fk_reserva_vuelo FOREIGN KEY (vuelo_reservado_id) REFERENCES vuelo (numero_vuelo),
    CONSTRAINT fk_reserva_pago FOREIGN KEY (pago_id) REFERENCES tarjeta (numero_pago)
);
