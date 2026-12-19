BEGIN TRANSACTION;

CREATE TABLE IF NOT EXISTS producto (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    nombre TEXT NOT NULL,
    descripcion TEXT NOT NULL,
    tipo TEXT NOT NULL,
    precio REAL NOT NULL,
    stock INTEGER NOT NULL,
    imagen TEXT NOT NULL
);

INSERT OR IGNORE INTO producto (id, nombre, descripcion, tipo, precio, stock, imagen) VALUES
    (1, 'Camiseta Ferrari', 'Camiseta roja de manga corta de la escuderia Ferrari.', 'Camisetas', 39.95, 15, 'camiseta_ferrari'),
    (2, 'Camiseta Red Bull', 'Camiseta azul marino de Red Bull Racing.', 'Camisetas', 39.95, 12, 'camiseta_red_bull'),
    (3, 'Gorra Mercedes', 'Gorra negra ajustable del equipo Mercedes.', 'Gorras', 29.95, 20, 'gorra_mercedes'),
    (4, 'Gorra McLaren', 'Gorra naranja ajustable de McLaren.', 'Gorras', 29.95, 18, 'gorra_mclaren'),
    (5, 'Sudadera Ferrari', 'Sudadera con capucha de Ferrari.', 'Sudaderas', 69.95, 8, 'sudadera_ferrari'),
    (6, 'Sudadera Aston Martin', 'Sudadera verde del equipo Aston Martin.', 'Sudaderas', 64.95, 10, 'sudadera_aston_martin'),
    (7, 'Llavero F1', 'Llavero para los aficionados a la Formula 1.', 'Accesorios', 9.95, 30, 'llavero_f1'),
    (8, 'Taza Formula 1', 'Taza de ceramica de Formula 1.', 'Accesorios', 14.95, 25, 'taza_formula_1');

INSERT OR IGNORE INTO producto (id, nombre, descripcion, tipo, precio, stock, imagen) VALUES
    (9, 'Camiseta McLaren Papaya', 'Camiseta naranja de estilo deportivo para aficionados de McLaren.', 'Camisetas', 44.95, 24, 'camiseta_mclaren_papaya'),
    (10, 'Camiseta Mercedes AMG', 'Camiseta negra con detalles en verde menta de Mercedes.', 'Camisetas', 44.95, 18, 'camiseta_mercedes_amg'),
    (11, 'Camiseta Williams Racing', 'Camiseta azul de estilo racing para seguidores de Williams.', 'Camisetas', 39.95, 16, 'camiseta_williams'),
    (12, 'Camiseta Audi F1', 'Camiseta deportiva gris con detalles rojos inspirados en Audi.', 'Camisetas', 42.95, 14, 'camiseta_audi'),
    (13, 'Camiseta Alpine F1', 'Camiseta azul con detalles rosas inspirados en los colores del equipo.', 'Camisetas', 39.95, 17, 'camiseta_alpine'),
    (14, 'Gorra Ferrari Leclerc', 'Gorra roja ajustable de estilo piloto para seguidores de Charles Leclerc.', 'Gorras', 34.95, 23, 'gorra_ferrari_leclerc'),
    (15, 'Gorra Red Bull Verstappen', 'Gorra azul marino con detalles de estilo carreras.', 'Gorras', 34.95, 22, 'gorra_red_bull_verstappen'),
    (16, 'Gorra Aston Martin Alonso', 'Gorra verde ajustable para aficionados de Fernando Alonso.', 'Gorras', 34.95, 19, 'gorra_aston_martin_alonso'),
    (17, 'Gorra Racing Bulls', 'Gorra deportiva en blanco y azul inspirada en Racing Bulls.', 'Gorras', 29.95, 15, 'gorra_racing_bulls'),
    (18, 'Gorra Cadillac F1', 'Gorra negra ajustable de diseño deportivo para seguidores de Cadillac.', 'Gorras', 32.95, 16, 'gorra_cadillac'),
    (19, 'Sudadera McLaren Papaya', 'Sudadera naranja con capucha y bolsillo delantero.', 'Sudaderas', 74.95, 12, 'sudadera_mclaren_papaya'),
    (20, 'Sudadera Haas F1', 'Sudadera negra con capucha y detalles deportivos blancos y rojos.', 'Sudaderas', 64.95, 11, 'sudadera_haas'),
    (21, 'Polo Ferrari', 'Polo rojo de manga corta con cuello clásico y cierre de botones.', 'Polos', 54.95, 14, 'polo_ferrari'),
    (22, 'Polo McLaren', 'Polo deportivo naranja de manga corta para uso diario.', 'Polos', 59.95, 13, 'polo_mclaren'),
    (23, 'Polo Red Bull', 'Polo azul marino de estilo deportivo con cuello de botones.', 'Polos', 59.95, 15, 'polo_red_bull'),
    (24, 'Chaqueta Mercedes AMG', 'Chaqueta deportiva negra con cierre frontal y bolsillos laterales.', 'Chaquetas', 109.95, 10, 'chaqueta_mercedes'),
    (25, 'Chaqueta Williams Racing', 'Chaqueta ligera azul con cremallera y estilo de paddock.', 'Chaquetas', 99.95, 9, 'chaqueta_williams'),
    (26, 'Chaqueta Alpine F1', 'Chaqueta azul con detalles rosas y cuello alto.', 'Chaquetas', 94.95, 8, 'chaqueta_alpine'),
    (27, 'Mini casco Lando Norris', 'Casco decorativo a escala 1:5 inspirado en Lando Norris.', 'Coleccionables', 49.95, 10, 'mini_casco_norris'),
    (28, 'Mini casco Max Verstappen', 'Casco decorativo a escala 1:5 inspirado en Max Verstappen.', 'Coleccionables', 49.95, 11, 'mini_casco_verstappen'),
    (29, 'Monoplaza Ferrari 1:43', 'Modelo de colección a escala 1:43 inspirado en un monoplaza Ferrari.', 'Coleccionables', 34.95, 14, 'monoplaza_ferrari'),
    (30, 'Monoplaza McLaren 1:43', 'Modelo de colección a escala 1:43 de estilo McLaren.', 'Coleccionables', 34.95, 13, 'monoplaza_mclaren'),
    (31, 'Póster Gran Premio de Mónaco', 'Lámina decorativa inspirada en el circuito urbano de Mónaco.', 'Decoración', 19.95, 25, 'poster_monaco'),
    (32, 'Mochila F1', 'Mochila negra de estilo deportivo con compartimento principal y bolsillos.', 'Accesorios', 44.95, 18, 'mochila_f1');

COMMIT;
