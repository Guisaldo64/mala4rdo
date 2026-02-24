-- Estructura de la base de datos para el Bot Mala4rdo
-- Base de datos recomendada: bot_test o mala4rdo_db

CREATE TABLE IF NOT EXISTS sanciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,          -- BAN, MUTE, WARN, KICK
    usuario_id VARCHAR(30) NOT NULL,    -- ID de Discord del sancionado
    usuario_tag VARCHAR(100),           -- Nombre#0000 o Username
    moderador_id VARCHAR(30) NOT NULL,  -- ID de Discord del Staff
    razon TEXT,                         -- Motivo de la sanción
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
