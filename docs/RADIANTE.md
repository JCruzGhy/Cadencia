# Radiante con Cadencia

## Lo medido antes de Cadencia

La copia para Couchcraft separa en Java las cachés de nubes, bloques especiales y piezas de modelos. Con Flux y dos jugadores juntos a 1440p pasó de 15–17 a 101–103 FPS. En la arena a 4K pasó la prueba de 60 de media con 65,5 FPS, p95 de 18,02 ms y p99 de 21,44 ms. PT con DLSS rondó los 41 FPS a 1440p. Falta PT con dos a 4K.

| Parte por vista | Tiempo aproximado en una ventana de Flux a 4K |
| --- | ---: |
| Parámetros y tablas | 0,13 y 0,02 ms |
| Terreno | 0,42 ms |
| Entidades y otros elementos | 1,30 ms, de ellos 0,62 ms en criaturas |
| Motor nativo | 2,71 ms |
| Envío y sincronización | 2,34 ms |

El perfil interno cuenta vistas. Los FPS de la partida cuentan imágenes completas. Son ventanas distintas. En `render_framework.cpp`, `markSubmitted` abre el siguiente contexto. Puede esperar al semáforo de la entrega anterior. El temporizador de adquisición dentro de `renderFrame` no abarca toda esa espera. Medirla aparte antes de atribuir los 2,34 ms a cálculo que se pueda repartir.

## Lo que conviene revisar en Radiante

- [ ] Separar los historiales, cámaras, exposición, contadores y terrenos. Hay tres espacios para fotogramas y las dos vistas se entregan juntas. Validar ruido, viajes, jugadores separados y dimensiones distintas antes de comparar rendimiento.
- [ ] En `EntityBlockEntities.addFarBeacons` el nivel diferente reinicia la cuenta de unas 40 vistas. Alternar dos niveles puede recorrer los chunks en cada vista. La búsqueda completa de bloques especiales solo midió 0,09 ms por vista en esa ventana.
- [ ] `keepsNearOutOfView` comparte un presupuesto de 48 entidades cercanas. Las dos extracciones preceden al incremento de `levelFrames`. Comprobar si la primera consume el cupo de la segunda.
- [ ] Conservar sombras, reflejos y emisión de objetos fuera de pantalla al probar descarte de entidades.

Son observaciones del código, pendientes de reproducir. El trazador usa `EntityManager`, `EntityCollector` y `RigidPartCache`. Mantiene piezas locales y actualiza sus transformaciones. Las mejoras del renderizador normal pueden quedar fuera de esa ruta. Consultar `RadianteApi.isRayTracingEnabled()` si se añade integración. `RadianteViews` solo se usa desde el hilo de renderizado. Las modificaciones nativas pertenecen al repositorio de Radiante. No se incorpora código GPL a Cadencia.
