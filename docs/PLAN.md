# Cadencia · Repartir el trabajo de cada fotograma

30 de diciembre de 2026 · Minecraft Java 26.4.1 · Fabric · Windows

## En corto

**Es viable sacar parte del cálculo del hilo que dibuja.** Ese hilo sigue eligiendo la vista, leyendo el mundo y enviando las órdenes a la gráfica. Los demás reciben datos independientes. La meta es mantener la imagen y la respuesta de los mandos, incluso cuando los jugadores se separan.

Partimos del estudio de criaturas del 29 de diciembre. Ampliamos el alcance a todo el fotograma. El proyecto es independiente de Couchcraft y de Radiante. La situación de cada versión está en [ESTADO](ESTADO.md), y lo comprobado en [CAMBIOS](CAMBIOS.md). Las [mediciones de Cadencia](MEDIDAS.md) separan los resultados de estas versiones de las referencias históricas.

## El equipo y la meta

i7-13700KF, RTX 5080, 32 GB DDR4. Dos personas, una instancia, mandos virtuales en las pruebas y dos mandos físicos en el salón. Referencia del plan del salón, TCL 65C8L de 120 Hz a 3840 × 2160. Falta comprobar el modo real de la tele.

| Meta | Tiempo por fotograma | Prioridad |
| --- | ---: | --- |
| 60 FPS | 16,67 ms | Mantenerlos en las escenas exigentes |
| 90 FPS | 11,11 ms | Segundo objetivo |
| 120 FPS | 8,33 ms | Aprovechar la pantalla si queda margen |

## Antes de Cadencia

Ocho registros de la partida `performance` de Couchcraft del 29 de diciembre. Dos jugadores, Vulkan, distancia 12, Sodium 0.9.4, Iris 1.12.5, Complementary Reimagined y mods de contenido. Las cifras son medias de los resultados por pasada, también para los percentiles. Incluyen distintas configuraciones de Java. La prueba de Flux es otra escena.

| Escena | FPS | GPU | p95 | p99 |
| --- | ---: | ---: | ---: | ---: |
| 120 criaturas en movimiento y la arena | 90,2 | 52 % | 14,69 ms | 18,63 ms |
| Volando juntos por terreno nuevo | 182,8 | 95 % | 6,42 ms | 8,45 ms |
| Volando separados | 189,1 | 95 % | 6,00 ms | 7,94 ms |
| Radiante Flux, arena con cachés por vista, una pasada | 65,5 | Sin dato comparable | 18,02 ms | 21,44 ms |

El p99 es el tiempo que deja por debajo o a su altura al 99 % de los fotogramas. En las ocho pasadas de criaturas estuvo entre 16,73 y 22,26 ms. Incluso a 60 FPS interesa reducir los tirones. En vuelo domina la gráfica. Compartir el terreno solo porque las dos cámaras están juntas arriesga mezclar mundos sin una ganancia demostrada.

El informe inicial escoge cuatro pasadas con G1 y da 91 FPS y 54 % de GPU en la arena. Usa la media del 5 % más lento, 17,4 ms con G1 y 16,5 con ZGC. Esa media es distinta del p95. ZGC perdió cerca del 4 % de FPS y usó 6,6 GB frente a 2–3 GB. En una pasada se observaron 78 pausas de recogida de memoria, de unos 8 ms y hasta 26 ms. Reducir las asignaciones también ayuda a perseguir la estabilidad.

## Dónde está el coste

Dos grabaciones de 12 segundos entre criaturas, resumidas por Couchcraft. Son muestras del hilo de renderizado de esa escena. No describen el mundo entero y los rangos están redondeados.

| Trabajo | Parte del hilo | Qué estudiar |
| --- | ---: | --- |
| Modelos y objetos en la imagen | 28–30 % | Vértices y transformaciones |
| Modelos y objetos en sombras | 19–20 % | Geometría independiente de la cámara |
| Resto de las sombras | 13 % | Separar cálculo, envío y espera |
| Extracción | 14–17 % | Cálculos con datos ya leídos |
| Actualizaciones de los jugadores | 4–5 % | Mantener el orden del juego |
| Resto | 17–20 % | Desglosar antes de tocarlo |

Dentro de ese trabajo, preparar modelos supone un 22–25 % del hilo y objetos un 5–6 %. La subida ocupa otro 4–5 % y la ordenación, textos y otros un 5–6 %. Son desgloses que se solapan con la tabla. El candidato inicial es un 27–31 % del hilo. En otra prueba sin mods a 900p con cuatro jugadores el propio Couchcraft representaba un 1,9 %. Alternar los ticks entre fotogramas no mejoró las tres pasadas de comparación.

La CPU total al 25–29 % puede ocultar un hilo saturado. El servidor integrado ya tiene su propio hilo. Cambiar la IA de los animales no resuelve este coste gráfico. Sodium abrió 10 hilos de terreno por vista, hasta 20 con dos personas. Estar creados no implica estar ocupados.

## Cómo encaja con Couchcraft

Cada jugador tiene cámara, nivel cliente, partículas, interfaz y renderizadores propios. Couchcraft cambia el jugador activo en el único Minecraft y adapta el tamaño de ventana. Hay despachadores, modelos, teclas y datos de otros mods compartidos. Cada conexión, menú, cámara, comando y acción del servidor tiene su propio orden. Dibujar simultáneamente dos jugadores completos rompería ese aislamiento.

| Hilo del juego | Trabajo que podría adelantarse |
| --- | --- |
| Actualizar los jugadores y extraer P1 | Cerrar las tareas anteriores |
| Extraer P2 | Cálculos sobre copias de P1 |
| Preparar y dibujar P1 | Cálculos de P2 y lotes listos de P1 |
| Dibujar P2 | Terminar los lotes que le faltan |
| Componer y presentar | Resumir las mediciones terminadas |

El solapamiento es una propuesta. Muchas órdenes solo existen dentro de `render`. Cada tarea de imagen tendría que identificar vista, generación del mundo, fotograma y pasada. Al cerrar una vista, recargar recursos o viajar se descartan sus resultados antiguos. No se guarda el mundo en trabajadores. Se conservan el orden y las transparencias y se utiliza la ruta original si el caso se desconoce. Las tareas pequeñas pueden costar más que el cálculo.

## Qué merece una prueba

| Trabajo | Viabilidad | Prioridad | Límite |
| --- | --- | --- | --- |
| Modelos de criaturas y jugadores | Alta para geometría aislada | Muy alta | Animaciones y estado compartido |
| Objetos equipados o en el suelo | Alta | Alta | Brillos, tintes y materiales |
| Cofres, carteles y bloques especiales | Media-alta | Alta | Invalidar al cambiar texto, estado o recursos |
| Sombras | Media | Alta | Otra cámara y otra selección |
| Partículas | Alta | Alta | Lotes y orden de mezcla |
| Visibilidad | Media | Alta | Solo pruebas geométricas sobre copias |
| Memoria | Alta | Alta | Reutilizar sin retener niveles ni buffers en uso |
| Lluvia y nieve | Alta | Media | Leer luz y alturas en el hilo del juego |
| Luces dinámicas | Media | Media | También cuentan fuentes fuera de vista |
| Terreno | Media | Media | Ya tiene trabajadores y colas propias |
| Interfaz, HUD y sonido | Baja rentabilidad medida | Baja | Conservar el estado de cada jugador |

Quedan en el hilo correspondiente los controles, las lecturas del mundo vivo, la selección de vista y shaders, las llamadas de mods sin garantías de concurrencia, los recursos de la GPU y la presentación. No se sacrifican distancia, efectos, calidad o resolución para atribuir una mejora al mod.

## Modelos y shaders

Minecraft recoge órdenes, prepara geometría y dibuja. Con dos cámaras y sombras un modelo puede aparecer en cuatro pasadas. Todos los animales de un modelo pueden compartir el objeto mutable que usa `setupAnim`. Repartir por especie se atasca con 120 vacas. La alternativa es conservar geometría base inmutable, capturar transformaciones locales después de animar, calcular en lotes con memoria privada y reunirlos en orden. Hay que medir la copia. Imagen y sombra usan matrices distintas, aunque alguna transformación local podría coincidir.

Sodium usa memoria estática para preparar vértices y normales. Iris registra identificadores de entidad, objeto y bloque en las órdenes y luego los restaura en estado global. Habría que aislar ambos mecanismos respetando el formato extendido y los materiales. Los modelos desconocidos, EMF y GeckoLib requieren una ruta segura. No se copia código de Sodium, Iris ni Radiante. Los detalles de cada versión se revisan en [PORTING](PORTING-26.4.1.md).

Antes de desarrollar geometría, comparar con Entity Culling e ImmediatelyFast. Ambos se probaron en Couchcraft, queda cuantificar su efecto a 4K. Ocultar animales visibles en las sombras cambia la imagen. Un sistema de geometría en GPU exigiría otra integración con shaders. El estudio anterior menciona Rentities y Async como referencias de enfoques distintos.

## Radiante

La ruta de trazado usa Java, C++ y Vulkan, recoge entidades y bloques para su propio motor y conserva geometría rígida por pieza. La optimización del preparador normal de Minecraft no se traslada automáticamente. Cadencia debe funcionar sin Radiante. Su API pública permite consultar si el trazado está activo. La copia local pausa el trazado al activar un pack de Iris. Falta validar la combinación con pantalla dividida. Más en [RADIANTE](RADIANTE.md).

## Qué se podría ganar

Estimación con 91 FPS de partida. Para una fracción repartible f y cuatro hilos en total, FPS = 91 / (1 − f + f / 4). Se supone reparto perfecto, sin esperas, copias ni otro límite. Con cuatro auxiliares más el principal serían cinco hilos y el 30 % daría 119,7 FPS.

| Fracción repartida | FPS ideales con cuatro hilos | Mejora |
| ---: | ---: | ---: |
| 10 % | 98 | 8 % |
| 20 % | 107 | 18 % |
| 30 % | 117 | 29 % |
| 40 % | 130 | 43 % |
| 50 % | 146 | 60 % |
| 60 % | 165 | 82 % |

De 91 a 100 hacen falta 0,99 ms de ahorro, a 110 hacen falta 1,90 y a 120 hacen falta 2,66, un 24 % del fotograma. Los 100–110 del estudio son una hipótesis para la fase de modelos. Con Flux a 65,5 FPS harían falta 4,16 ms para 90 y 6,94 para 120. Los números de la tabla no son predicciones para Flux.

## Versiones

| Fase | Versión o alcance | Propósito |
| --- | --- | --- |
| 0 | 0.1.0-beta.1 | Medir el hilo y separar vistas |
| 1 | 0.2.0-beta.1 | Evitar trabajo y asignaciones repetidos |
| 2 | 0.3.0-beta.1 | Infraestructura multihilo con límites y cancelación |
| 3 | Fuera de este trabajo | Partículas, objetos y geometría sencilla |
| 4 | Fuera de este trabajo | Modelos y Sodium |
| 5 | Fuera de este trabajo | Sombras e Iris |
| 6 | Fuera de este trabajo | Integración específica de Radiante, cambios nativos en su propio proyecto |
| 7 | Fuera de este trabajo | Animaciones, contenido y sesiones largas |

## Cómo decidir si compensa

Primero comprobar la imagen y el aislamiento de cada jugador. Medir juntos, separados y en otras dimensiones, con uno, dos y cuatro jugadores cuando el motor lo admita. Repetir granjas mixtas y de una especie, aldeas, bases con cofres y mecanismos, bosques, cuevas, lluvia, explosiones, combate y vuelo. Calentar dos minutos, medir cinco por escenario y alternar al menos tres veces con y sin cada cambio. Las pruebas breves sirven para detectar fallos.

Registrar FPS, p50, p95, p99, 1 % bajo, pausas, CPU por vista, GPU, RAM, VRAM, colas, tareas descartadas y esperas. Comparar 0, 2, 4 y 6 trabajadores. En la prueba corta, dos segundos sin pausas de 100 ms y el aviso de carga del cliente no garantizan que hayan acabado los constructores de terreno. Revisar su ocupación. Una media mejor con más tirones, errores de luz o cambios en P2 no basta.

## Procedencia

- [Estudio inicial](../../Docs/PLAN-MOD-CRIATURAS.md) y [plan del salón](../../Docs/Plan-Minecraft-Cooperativo.md).
- [Mediciones de Couchcraft](../../Couchcraft/docs/PORTING-26.4.1.md#the-slowest-frames) y sus registros locales en `Couchcraft/run/performance/logs`.
- [Diseño de vistas de Radiante](../../Radiante/docs/couch/VIEWS.md) y registro local `Couchcraft-Radiante/run/measures/flux-caches-4k.log`, líneas 774–787.

Estos enlaces externos al repositorio corresponden al espacio de trabajo original.
