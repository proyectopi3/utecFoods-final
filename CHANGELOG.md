# Changelog

## Esquema: agregar campo dentro_campus a restaurantes (fecha: 2025-11-03)

- Se añade la columna `dentro_campus BOOLEAN NOT NULL DEFAULT FALSE` a la tabla `restaurantes` para indicar si el establecimiento está dentro del campus universitario.
- Se documenta la columna con `COMMENT ON COLUMN restaurantes.dentro_campus`.
- Se actualizan los registros existentes: se marca `TRUE` para locales con coordenadas dentro de ~300m del centro del campus (bounding box alrededor de `-12.130, -77.021`).
- Se incorpora la columna en `basededatos.sql` y se provee la migración en `scripts/sql/2025-11-03_add_dentro_campus.sql`.

Motivación: habilitar filtrado/etiquetado de establecimientos en el mapa y otras vistas según pertenencia al campus.

Impacto: nuevas inserciones respetan `DEFAULT FALSE`; vistas/consultas pueden usar `dentro_campus` para segmentar resultados.

## Ajuste: marcar todos los restaurantes como fuera de campus (fecha: 2025-11-03)

- Se añade el script `scripts/sql/2025-11-03_set_all_outside_campus.sql` que fuerza `dentro_campus = FALSE` para todas las filas de `restaurantes` (idempotente y seguro si la columna no existiera).
- Se actualiza `data.sql` para incluir la columna `dentro_campus BOOLEAN NOT NULL DEFAULT FALSE` en la creación de la tabla `restaurantes`.

Motivación: alinear el dataset actual con la preferencia operativa de considerar todos los locales como fuera de campus.

Impacto: todo el catálogo queda marcado como fuera de campus; futuros inserts usarán `DEFAULT FALSE` salvo que se indiquen explícitamente como dentro de campus.

## Ajuste: solo Piatto dentro de campus (fecha: 2025-11-03)

- Se actualizan `data.sql` y `basededatos.sql` con `UPDATE restaurantes SET dentro_campus = TRUE WHERE nombre = 'Piatto';` para que solo Piatto quede dentro de campus en inicializaciones nuevas.
- Se ajusta el script `scripts/sql/2025-11-03_set_all_outside_campus.sql` para forzar `FALSE` en todos y luego `TRUE` en Piatto.

Motivación: reflejar la política operativa solicitada de que únicamente Piatto esté dentro del campus.

Impacto: consultas que filtren por `dentro_campus = TRUE` retornarán exclusivamente Piatto, salvo cambios manuales posteriores.

## Reversión: soporte de imágenes en tarjetas de restaurantes (fecha: 2025-11-02)

- Eliminado el campo `imagenUrl` del modelo `Restaurante` y del esquema (`data.sql`).
- Retirado el input de “URL de Imagen (opcional)” del formulario `admin-perfil.html`.
- Eliminada la renderización de `<img class="card-img-top">` en `index.html`.
- Removida la persistencia `setImagenUrl(...)` en `AdminRestauranteController`.
- Diseño de tarjetas restaurado sin imágenes (solo nombre, dirección, estado, acciones).

Motivación: mantener la coherencia visual original y reducir complejidad.

Impacto: no se soporta carga/URL de imágenes por restaurante en la interfaz.