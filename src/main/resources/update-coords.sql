-- Actualización de coordenadas y nombres de restaurantes según datos precisos provistos
-- Este script se ejecuta después de data.sql en el perfil dev.

UPDATE restaurantes
  SET nombre='Bodega Fanning', latitud=-12.13607, longitud=-77.02158
  WHERE nombre IN ('Bodega Farming','Bodega Fanning');

UPDATE restaurantes SET nombre='Mr. Miga Express', latitud=-12.13563, longitud=-77.02181 WHERE nombre IN ('Mr. Migo Express','Mr. Miga Express');

UPDATE restaurantes SET latitud=-12.134884, longitud=-77.021481 WHERE nombre='Piatto';

UPDATE restaurantes SET latitud=-12.14282, longitud=-77.02216 WHERE nombre='Oxxo';

UPDATE restaurantes SET latitud=-12.136222, longitud=-77.0225999 WHERE nombre='Tambo';

UPDATE restaurantes SET nombre='Fú Café', latitud=-12.13580, longitud=-77.02191 WHERE nombre IN ('FU Cafe','Fú Café');

UPDATE restaurantes SET nombre='Cafetería Don Guto', latitud=-12.13614, longitud=-77.02256 WHERE nombre IN ('Cafeteria "Don Guto"','Cafetería Don Guto');

UPDATE restaurantes SET nombre='Experiencia Tinkuy Café', latitud=-12.13585, longitud=-77.02257 WHERE nombre IN ('Experiencia Tinkuy Cafe','Experiencia Tinkuy Café');

UPDATE restaurantes SET latitud=-12.136970935395317, longitud=-77.0199724197444 WHERE nombre='Don Mario';

UPDATE restaurantes SET nombre='Alithai', latitud=-12.13576, longitud=-77.02211 WHERE nombre IN ('Alithai Barranco','Alithai');