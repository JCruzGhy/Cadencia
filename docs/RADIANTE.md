# Radiante con Cadencia

**Aparcado.** Se juega con Sodium e Iris, y el [plan](PLAN.md) es para ellos. Esto se guarda por si se vuelve.

## En qué se va el procesador

Arena con dos jugadores, Flux a 4K sin reescalar, 85 FPS y la gráfica al 96 %. Ventana de cinco segundos del registro `exact-dev-4k.log`, del 30 de diciembre. El perfil interno cuenta vistas, y cada fotograma tiene dos.

| Parte, por vista | Tiempo |
| --- | ---: |
| Parámetros y tablas | 0,08 ms |
| Terreno | 0,30 ms |
| Entidades y otros elementos | 1,01 ms, de ellos 0,49 en criaturas y 0,30 en subirlas |
| Motor nativo | 1,35 ms |
| Envío | 0,19 ms |

Suman 2,9 ms por vista. **Un 32 % de las muestras del hilo están esperando a la gráfica**, así que aliviarlo no subiría la media en esa escena. Los 2,34 ms de envío que se apuntaron en la primera medida eran espera, y ya no están en esa fila.

Entre 120 criaturas, recogerlas cuesta 1,6 ms por jugador. A 1440p eso limita a unos 100 FPS. A 4K sin reescalar manda la gráfica, con 80,6 FPS al 98 %. Con DLSS en Quality no se ha medido.

## Para su versión 4

Se hace en el repositorio de Radiante, nunca aquí. Por orden de lo que podría dar:

- [ ] **Preparar una vez lo que no depende de la cámara** cuando los dos ven las mismas criaturas. Hoy se hace dos veces, 3,2 ms en total. Cada jugador tiene su propia copia del mundo: emparejarlas por su identificador y comprobar que la postura es la misma. Si no lo es, recogerla aparte.
- [ ] **Rehacer solo la sección de terreno que cambia.** Hoy se rehace la lista entera, 0,5 ms más por jugador mientras carga.
- [ ] **Subir las criaturas en menos trozos.** Es el 30 % de esa parte en la arena.

## Lo que conviene revisar en Radiante

- [ ] Separar los historiales, cámaras, exposición, contadores y terrenos. Hay tres espacios para fotogramas y las dos vistas se entregan juntas. Validar ruido, viajes, jugadores separados y dimensiones distintas antes de comparar rendimiento.
- [ ] En `EntityBlockEntities.addFarBeacons` el nivel diferente reinicia la cuenta de unas 40 vistas. Alternar dos niveles puede recorrer los chunks en cada vista. La búsqueda completa de bloques especiales solo midió 0,09 ms por vista en esa ventana.
- [ ] `keepsNearOutOfView` comparte un presupuesto de 48 entidades cercanas. Las dos extracciones preceden al incremento de `levelFrames`. Comprobar si la primera consume el cupo de la segunda.
- [ ] Conservar sombras, reflejos y emisión de objetos fuera de pantalla al probar descarte de entidades.

Son observaciones del código, pendientes de reproducir. El trazador usa `EntityManager`, `EntityCollector` y `RigidPartCache`. Mantiene piezas locales y actualiza sus transformaciones. Las mejoras del renderizador normal pueden quedar fuera de esa ruta. Consultar `RadianteApi.isRayTracingEnabled()` si se añade integración. `RadianteViews` solo se usa desde el hilo de renderizado. Las modificaciones nativas pertenecen al repositorio de Radiante. No se incorpora código GPL a Cadencia.
