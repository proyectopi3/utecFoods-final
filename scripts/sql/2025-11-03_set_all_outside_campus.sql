-- Script: Marcar todos los restaurantes como FUERA de campus
-- Fecha: 2025-11-03
-- Objetivo: Forzar dentro_campus = FALSE para todas las filas existentes.

BEGIN;

-- Asegurar que la columna exista (idempotente si ya se creó previamente)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'restaurantes'
          AND column_name = 'dentro_campus'
    ) THEN
        ALTER TABLE restaurantes
            ADD COLUMN dentro_campus BOOLEAN NOT NULL DEFAULT FALSE;
        COMMENT ON COLUMN restaurantes.dentro_campus IS 'Indica si el local está dentro del campus';
    END IF;
END $$;

-- Forzar todos los registros como fuera de campus
UPDATE restaurantes
SET dentro_campus = FALSE;

-- Excepción: dejar a Piatto como dentro de campus
UPDATE restaurantes
SET dentro_campus = TRUE
WHERE nombre = 'Piatto';

COMMIT;