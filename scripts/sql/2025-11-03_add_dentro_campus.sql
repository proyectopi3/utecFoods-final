-- Migración: agregar columna dentro_campus a restaurantes
-- Entorno: PostgreSQL
-- Objetivo: indicar si el restaurante está dentro (TRUE) o fuera (FALSE) del campus

BEGIN;

-- 1) Agregar columna con tipo BOOLEAN, NOT NULL y valor por defecto
ALTER TABLE restaurantes
    ADD COLUMN IF NOT EXISTS dentro_campus BOOLEAN NOT NULL DEFAULT FALSE;

-- 2) Comentario descriptivo de la columna
COMMENT ON COLUMN restaurantes.dentro_campus IS 'Indica si el restaurante está dentro del campus universitario (TRUE) o fuera (FALSE).';

-- 3) Actualizar registros existentes según coordenadas (aprox. UTEC: -12.130, -77.021)
--    Se considera un bounding box de ~300m alrededor del campus
UPDATE restaurantes
SET dentro_campus = TRUE
WHERE latitud BETWEEN -12.133 AND -12.127
  AND longitud BETWEEN -77.024 AND -77.018;

-- El resto permanece con FALSE (por defecto), garantizando integridad

COMMIT;