# Mediciones de Cadencia

30 de diciembre de 2026 · Windows · Minecraft 26.4.1 · Cadencia 0.3.0-beta.1

**La prueba corta no demuestra una mejora estable.** En la arena, reutilizar elevó la media en 0,8 FPS y empeoró el p95 en 0,69 ms. Dos pasadas con reutilización tuvieron picos de casi 90 ms. No tenemos trazas que permitan atribuir su causa. En vuelo la GPU rondó el 94 % en ambas configuraciones.

## Cómo se midió

Dos jugadores con mandos virtuales en pantalla dividida a 3840 × 2160. Vulkan, Couchcraft 0.8.0-beta.1, Sodium 0.9.4, Iris 1.12.5, Complementary Reimagined r5.10.1 HIGH y [mods de contenido](../config/mods/content.txt). Distancia efectiva 16 y simulación 12. Los [datos históricos](PLAN.md) a distancia 12 son otra referencia. Radiante no participó.

Cada arranque creó un mundo nuevo. Las líneas `PERF` de Couchcraft miden el intervalo entre fotogramas de la pantalla completa. Tiempos en milisegundos, cuanto menores mejor. Se revisaron las capturas reducidas de ambas vistas. Esta revisión permite detectar problemas evidentes de composición, pero no garantiza igualdad píxel a píxel.

## Comparación sin perfil

Se usó la misma versión en los seis arranques. Off desactiva las dos reutilizaciones mediante `-PdisableReuse`. On las deja activas. Ambos grupos incluyen los mixins de Cadencia y funcionan sin sus hilos de diagnóstico. Se mide el conjunto de los dos cambios de la 0.2.0. No se ha medido el coste de instalar el mod frente a quitarlo.

Doce segundos por escena. Primero la arena de Couchcraft con 120 criaturas adicionales en movimiento. Después vuelo sobre terreno nuevo juntos y separados. Detalle de la arena en orden de ejecución.

| Pasada | Fotogramas | FPS | p95 | p99 | GPU (%) | Máximo |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Off1 | 1065 | 88,7 | 14,23 | 18,79 | 50,0 | 27,66 |
| On1 | 1068 | 89,0 | 14,64 | 17,44 | 50,0 | 86,98 |
| On2 | 1063 | 88,6 | 15,38 | 20,11 | 48,0 | 90,08 |
| Off2 | 1088 | 90,6 | 13,73 | 17,52 | 51,0 | 25,52 |
| Off3 | 1076 | 89,7 | 13,90 | 18,53 | 52,0 | 23,71 |
| On3 | 1128 | 94,0 | 13,89 | 16,43 | 52,0 | 26,63 |

Media aritmética de los tres resultados de cada grupo. Para los percentiles, cada pasada pesa lo mismo con independencia del número de fotogramas.

| Escena | Reutilización | FPS | p95 | p99 | GPU (%) |
| --- | --- | ---: | ---: | ---: | ---: |
| Arena mixta | Desactivada | 89,7 | 13,95 | 18,28 | 51,0 |
| Arena mixta | Activada | 90,5 | 14,64 | 17,99 | 50,0 |
| Vuelo juntos | Desactivada | 171,0 | 7,14 | 10,68 | 93,3 |
| Vuelo juntos | Activada | 172,3 | 7,09 | 9,78 | 93,7 |
| Vuelo separados | Desactivada | 195,0 | 5,95 | 7,81 | 94,0 |
| Vuelo separados | Activada | 197,4 | 5,79 | 7,52 | 94,7 |

Ninguna de las medias de p99 en la arena baja a 16,67 ms. Queda por comprobar si los picos se repiten con sesiones largas y registrar las pausas de Java. La prueba tampoco permite estimar la ganancia de repartir geometría entre hilos.

## Con perfil

Las partidas V01, V02 y V03 de [CAMBIOS](CAMBIOS.md) corresponden a una ejecución por versión. Sus tiempos incluyen el coste de medir. En la última, los hilos auxiliares solo procesaron copias de tiempos de fotogramas.

### Nueve escenas adicionales

Una pasada válida, Scenes02, con perfil, reutilización y dos trabajadores. Unos ocho segundos por escena. Se descartó Scenes01 porque al cabo de un minuto sin mover los mandos Minecraft activó el límite de 30 FPS. El [guion de desarrollo](../src/dev/scenes/dev/couchcraft/dev/PerformanceSuite.java) reinicia el contador de inactividad al preparar cada muestra sin cambiar las opciones guardadas.

| Escena | Fotogramas | FPS | p50 | p95 | p99 | Máximo | GPU (%) |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Plataforma vacía | 1528 | 190,9 | 5,15 | 5,67 | 6,75 | 17,32 | 96 |
| 120 vacas sin IA | 1421 | 177,6 | 5,56 | 6,13 | 6,99 | 17,23 | 96 |
| Aldea artificial con 32 aldeanos | 1479 | 184,8 | 5,36 | 5,70 | 6,07 | 16,09 | 97 |
| 65 cofres, lámparas y pistones | 1536 | 192,0 | 5,16 | 5,46 | 5,63 | 14,86 | 98 |
| Bosque artificial | 1486 | 185,7 | 5,34 | 5,66 | 5,89 | 10,07 | 98 |
| El mismo bosque con lluvia | 1438 | 179,7 | 5,50 | 5,93 | 6,32 | 17,51 | 97 |
| 6 gólems y 36 zombis de noche | 1491 | 186,3 | 5,34 | 5,60 | 5,74 | 11,88 | 98 |
| Seis cargas de TNT | 1520 | 189,7 | 5,22 | 5,50 | 5,64 | 13,86 | 98 |
| P1 en la superficie y P2 en el Nether | 1943 | 242,8 | 4,08 | 4,40 | 4,64 | 16,17 | 95 |

Los dos clientes vieron el cráter y conservaron su dimensión esperada. Pasaron las cuatro comprobaciones. Se registraron 23 informes con 68 tareas de diagnóstico terminadas a tiempo y ninguna resuelta localmente. Los informes pueden abarcar varias escenas.

La GPU estuvo entre el 95 y el 98 % en estas escenas. La granja de vacas quietas y la arena mixta se diferencian en la población, la decoración, las animaciones y el movimiento. La cifra de la granja no permite aislar el coste de la IA. La muestra del Nether empieza cuando P2 ya ha llegado a una sala pequeña. No mide la transición ni el vuelo por el Nether.

Los [comandos de desarrollo](../CLAUDE.md) permiten repetir la prueba con un nombre de mundo nuevo. Quedan pendientes las [sesiones largas](ESTADO.md).

## Desglose del hilo que dibuja

Hecho sin arrancar el juego, con las dos grabaciones de Java (JFR) que dejó Couchcraft el 29 de diciembre. Escena de 120 criaturas, dos jugadores, 4K, distancia 12, Iris y Complementary, sin Cadencia. 1876 muestras en dos ventanas de 12 segundos, 929 y 947. Cada muestra se asigna a la primera fila que coincide. Las dos grabaciones difieren como mucho 1,8 puntos en cada parte. El reparto está en el [plan](PLAN.md#dónde-está-el-coste).

| Dato | Grabación 1 | Grabación 2 |
| --- | ---: | ---: |
| Fotograma medio | 11,22 ms | 10,94 ms |
| Pausas de Java de más de 1 ms | 9, de 5,6 a 11,7 ms | 9, de 4,1 a 12,9 ms |
| Tiempo total en pausas | 79 ms | 64 ms |
| Memoria creada por el hilo que dibuja, estimada | 5,7 GB | 5,8 GB |

- **Las pausas pesan en el p99.** Son 9 en unos 1080 fotogramas, casi el 1 % que mide. Falta comprobar que coinciden con los más lentos.
- **Java aún compila al empezar a medir.** Entre 1 y 2 núcleos los primeros tres segundos y unos 0,3 después. La escena sale algo peor que en una partida larga. Cuánto, sin medir.
- **Se siguen reconstruyendo secciones de terreno** con los dos quietos. Es un mundo recién creado, y puede ser lo que queda por cargar.

## Con los mods principales

30 de diciembre de 2026, sin Cadencia instalada. Es el montaje con el que se juega: [los principales de Couchcraft](../../Couchcraft/docs/MODS.md#los-principales), con Complementary Unbound r5.10.1 en *Very High*, rotrBLOCKS de 128x con hojas 3D y las criaturas de ModernArch animadas con EMF. Dos jugadores a 3840 × 2160, Vulkan, distancia 16 y simulación 12.

Partida `performance` de Couchcraft, doce segundos por escena. Cambia una sola cosa cada vez. Una pasada de cada una, dos de la referencia, todas seguidas y sin nada más abierto.

| | Entre criaturas | p95 | GPU | Al volver a verlas | p95 | GPU |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Referencia, primera | 40,9 | 30,37 | 58 % | 48,4 | 23,87 | 67 % |
| Referencia, segunda | 43,2 | 28,84 | 60 % | 48,3 | 24,57 | 68 % |
| rotrBLOCKS sin sus texturas de objetos | 56,3 | 23,60 | 76 % | 66,7 | 17,60 | 91 % |
| Sin EMF ni ETF | 59,7 | 21,26 | 80 % | 64,1 | 18,45 | 88 % |
| Sombras a 128 bloques, en vez de 192 | 46,8 | 29,88 | 56 % | 55,2 | 20,95 | 67 % |
| Con Entity Culling 1.12.3 | 43,1 | 28,67 | 59 % | 48,8 | 23,04 | 66 % |
| Con ImmediatelyFast 1.18.1 | 40,8 | 29,91 | 58 % | 46,6 | 24,88 | 67 % |

En un bosque, ocho segundos: 65,5 FPS, y 67,0 con las sombras a 128 bloques. La gráfica al 99 % en las dos.

**Caras por objeto**, contadas con el método de `ItemModelGenerator` sobre 60 objetos al azar: 34 de media con las texturas de Minecraft y 297 con las de rotrBLOCKS. Un filete, de 36 a 260. Una espada de diamante, de 66 a 466.

### Desglose con estos mods

Otra pasada de la referencia, grabada con JFR cada 2 ms: 40,6 FPS, 24,6 ms por fotograma y 3968 muestras del hilo que dibuja en los doce segundos de la primera escena. El reparto está en el [plan](PLAN.md#dónde-está-el-coste).

- **Dentro de los objetos**, un 60 % del tiempo es de Iris: orientación, centro de la textura e identificadores de cada cara.
- **Dentro de las animaciones de EMF**, buscar variables por su nombre pesa más que las cuentas.
- **Se crean unos 360 MB por segundo** al dibujar, unos 9 MB por fotograma. Antes eran 5.

## Una casa y una granja

30 de diciembre de 2026, antes de hacer la 0.5.0, para saber si los objetos pesan fuera de la arena. Dos jugadores a 3840 × 2160 con los mods principales, y una pasada con perfil y JFR.

| | Objetos en el hilo que dibuja | Capas por fotograma | Caras por fotograma |
| --- | ---: | ---: | ---: |
| Casa: 16 marcos, 4 soportes de armadura con espada, y pico y espada en la mano | **33 %**, 4,4 ms de 13,2 | 43 en la imagen y 43 en las sombras | 14 100 y 14 200 |
| Granja: 30 animales, 8 objetos en el suelo, 4 marcos, y trigo y tijeras en la mano | **15 %**, 2,2 ms de 14,4 | 28 y 28 | 5700 y 5700 |

Las cuentas suman a los dos jugadores. Pasan de sobra del 5 % que se había puesto como mínimo.

## Objetos más sencillos

Cadencia 0.5.0-beta.1 en todas las pasadas. Tres sin el cambio (`-Dcadencia.fullItems=true`) y tres con él, alternadas, sin perfil y sin nada más abierto. Tiempos en milisegundos.

| Escena | | FPS | Media | p95 | p99 | GPU |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Entre criaturas | Sin | 42,0 | 23,80 | 29,66 | 34,29 | 59 % |
| | **Con** | **51,5** | **19,42** | 24,79 | 28,99 | 70 % |
| Al volver a verlas | Sin | 48,4 | 20,68 | 23,87 | 28,04 | 66 % |
| | **Con** | **62,0** | **16,14** | 19,08 | 21,43 | 85 % |
| Casa | Sin | 80,1 | 12,48 | 16,02 | 18,69 | 85 % |
| | **Con** | **90,0** | **11,11** | 12,46 | 14,58 | 97 % |
| Granja | Sin | 67,7 | 14,77 | 15,47 | 16,58 | 99 % |
| | **Con** | 66,8 | 14,97 | 15,54 | 15,86 | 99 % |

- **Entre criaturas baja 4,4 ms**, y 4,5 al volver a verlas. Se pedían 3. En FPS: 41,9, 42,1 y 42,0 sin el cambio, y 52,0, 50,4 y 52,1 con él.
- **La casa gana 1,4 ms** y ya no puede más: la gráfica está al 97 %.
- **La granja no gana nada**, porque la gráfica está al 99 % en las dos. Un FPS arriba o abajo es lo que varía entre dos pasadas iguales. El procesador sí trabaja menos.
- **Con perfil**, el tiempo de los objetos baja de 4,2 a 1,8 ms en la casa y de 1,7 a 0,7 en la granja. Las caras de la casa, de 28 200 a 11 200.

### La imagen

Galería con el tiempo parado: ocho objetos a ocho distancias, de 2,5 a 34 bloques, fotografiados por turnos sin el cambio y con él en la misma partida.

- **De cerca, sin shaders: cero píxeles distintos.** Con dos jugadores, y con uno sin Sodium ni Iris.
- **De lejos**, cambian unos pocos cientos de píxeles en los bordes, sueltos y de uno en uno.
- **Con shaders no se puede exigir cero**: el ruido de Complementary cambia solo entre dos fotos iguales. De cerca, los píxeles que cambian más de 32 niveles de 255 son 112 y 151 con el cambio, y 110 entre dos fotos iguales. Es ruido.
- Con escalones de 1/32 de bloque en las sombras eran unos 1440: se movía el borde de la sombra que cada objeto se hace a sí mismo. Por eso son de 1/64.
- La primera versión dejaba a puntos el sedal de la caña y la cuerda del arco. Está arreglado, y hay pruebas para que no vuelva.
- Entre dos turnos el juego mueve todo lo que no es terreno una fracción de píxel, también a los jugadores. Por eso solo se comparan las fotos del mismo turno.

## Los experimentos de la 0.4.0

30 de diciembre de 2026. Dos jugadores a 4K con los mods principales. Primera vez que se jugaban encendidos, para decidir si se quedaban. **No ganan nada, y se quitaron.**

**Ordenar transparencias en otro hilo.** En las diez escenas y entre criaturas no se activó ni una vez. En una hecha a su medida, con 384 cristales flotando, el resultado llegó a tiempo en 3 lotes de 3356: el juego lo pide antes de que dé tiempo.

**Adelantar partículas.** Se activa poco: entre criaturas, como mucho en uno de cada cinco lotes. En una nube hecha a su medida, con unas 4400 partículas adelantadas por fotograma:

| Media por fotograma | Sin | Con |
| --- | ---: | ---: |
| Dibujar las dos vistas, con perfil. Dos pasadas sin y tres con | 4,76 ms | 4,74 ms |
| Preparar | 1,35 | 1,30 |
| FPS sin perfil, tres pasadas de cada | 84,8 | 85,6 |

Son dos centésimas, menos de lo que cambian dos pasadas iguales. Aquí la gráfica está al 99 %, así que lo que cuenta es el tiempo de dibujar, no los FPS.

**Y puede que hagan daño.** En la escena de los cristales, 84,4 FPS sin ellos y 81,3 con ellos. En tres de las siete pasadas con ellos hubo un parón de unos 0,3 segundos, y en ninguna de las seis sin ellos. No se buscó la causa.

## La 0.6.0 contra la 0.5.0

30 de diciembre de 2026. Dos jugadores a 3840 × 2160 con los mods principales. Tres pasadas con el archivo de cada versión, alternadas, sin perfil. Tiempos en milisegundos.

| Escena | | FPS | Media | p95 | p99 | GPU |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Entre criaturas | 0.5.0 | 49,9 | 20,05 | 25,17 | 29,79 | 67 % |
| | **0.6.0** | **55,5** | **18,03** | 23,85 | 28,69 | 75 % |
| Al volver a verlas | 0.5.0 | 58,3 | 17,18 | 20,41 | 25,24 | 79 % |
| | **0.6.0** | **66,2** | **15,11** | 17,78 | 21,09 | 92 % |

- **Baja 2,0 y 2,1 ms.** Se pedía 1. Entre criaturas: 49,2, 49,5 y 51,0 FPS con la 0.5.0, y 55,1, 55,0 y 56,4 con la 0.6.0.
- **La 0.5.0 salió aquí algo más lenta** que en su propia tanda, 49,9 en vez de 51,5. Por eso se comparan pasadas alternadas y no números de tandas distintas.
- **Con perfil**, los objetos bajan de 1,8 a 0,6 ms en la casa y de 0,7 a 0,2 en la granja. En FPS no se nota, porque manda la gráfica: 89,5 y 65,1 en una pasada.

### Cada mejora por separado

Escena `turns`: 120 criaturas quietas y 60 objetos, a 1920 × 1080 para que mande el procesador. En la misma partida, 8 turnos de segundo y medio de cada una, de ida y vuelta.

| | Media | Ahorro |
| --- | ---: | ---: |
| Ninguna | 11,23 ms | |
| Las dos de objetos | 10,22 | 1,0 |
| Las animaciones | 10,82 | 0,4 |
| Todas | **9,88** | **1,35** |

El margen de las animaciones, comparando turno con turno, es de ± 0,1 ms.

### La imagen

Galería con todo encendido y todo apagado. Sin shaders y de cerca, cero píxeles distintos. Con shaders, 155 y 132 píxeles cambian más de 32 niveles, y 109 entre dos fotos iguales.

## Con todos los mods

31 de diciembre de 2026. Los 114 mods de `Couchcraft/run/completo`, con sus paquetes y ajustes, en una copia y en un mundo nuevo cada vez. Dos jugadores a 3840 × 2160, Vulkan, distancia 16. Partida `performance`, doce segundos por escena, de una en una y alternadas.

| FPS | Pasadas | Entre criaturas | Al volver a verlas | En una aldea |
| --- | ---: | ---: | ---: | ---: |
| Sin Cadencia | 3 | **27,7** (25,6 a 30,5) | **30,8** (24,5 a 35,1) | **48,8** (dos iguales) |
| Con la 0.6.0 | 5 | **32,2** (28,6 a 35,4) | **42,9** (40,7 a 45,3) | **50,5** (48,2 a 52,6) |
| Milisegundos que baja | | 5,0 | 9,9 | 0,7 |
| Gráfica, sin y con | | 32 y 35 % | 33 y 47 % | 84 y 85 % |

- **Entre criaturas, las pasadas se solapan:** la peor con Cadencia da menos que la mejor sin ella. Al volver a verlas no hay duda.
- **Tres de las cinco llevaban además un ajuste** de los de abajo. No se nota ninguno, así que se cuentan juntas.
- **Dos sin Cadencia y una con ella son sin grabar.** Las demás llevan JFR, que cuesta algo.
- **En la aldea se quitaron dos pasadas**, una de cada: Minecraft baja a 30 FPS al minuto sin tocar nada, y los mandos virtuales quietos no cuentan. Con mandos de verdad no pasa.
- **La primera escena mide también la carga del mundo.** Mientras dura, los hilos que preparan terreno no paran, y va bajando: de 38 a 21 en medio minuto. De ahí tanta diferencia entre pasadas.

El reparto del tiempo está en el [plan](PLAN.md#de-dónde-sale-la-regresión). Sale de dos grabaciones con todos los mods, sin Cadencia (27,1 FPS) y con ella (35,4), y de la del día 30 con los principales.

### Los ajustes, uno a uno

Con Cadencia, una pasada de cada uno, grabada. Cada fila lleva también lo de la anterior, menos la última, que parte de la segunda.

| | Entre criaturas | Al volver a verlas | Aldea | Animar criaturas, en las dos primeras |
| --- | ---: | ---: | ---: | ---: |
| Sin tocar nada, 2 pasadas | 34,3 | 42,4 | 50,9 | 3,3 y 2,8 ms |
| spark sin medir de fondo, y EMF sin `retainDetailOnLowFps` | 29,9 | 43,5 | 50,4 | 3,1 y 2,5 |
| Y animar menos desde 10 bloques | 34,0 | 41,0 | 48,2 | 2,7 y 2,2 |
| `entityDistanceScaling` en 1, en vez de 2 | 28,6 | 45,3 | 52,6 | 3,2 y 2,4 |

**Ninguno se nota en los FPS:** cambian menos que dos pasadas iguales.

### Lo que Java se para

En los doce segundos de la aldea, sin grabar, en tres pasadas:

| | Total | La más larga |
| --- | ---: | ---: |
| Liberar memoria | 256 a 270 ms | 23 a 31 ms |
| El medidor de spark, 100 veces por segundo | 139 a 146 ms | 7 a 11 ms |
| El medidor de spark, apagado | 0 | |

Grabando con JFR, las de spark llegan a 323 ms y 31 ms seguidos: esa cifra no vale para una partida normal.

## La 0.8.0 contra la 0.6.0

31 de diciembre de 2026, con todos los mods. Dos jugadores a 3840 × 2160, tres pasadas de cada una, alternadas y sin grabar. Tiempos en milisegundos.

| Escena | | FPS | Media | p95 | p99 | GPU |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Entre criaturas | 0.6.0 | 33,1 (31 a 36) | 30,2 | 50,5 | 70,5 | 36 % |
| | **0.8.0** | **36,3** (32 a 39) | **27,6** | 42,9 | 61,2 | 39 % |
| Al volver a verlas | 0.6.0 | 43,6 (42 a 45) | 22,9 | 29,0 | 35,4 | 47 % |
| | **0.8.0** | **46,3** (44 a 50) | **21,6** | 28,1 | 35,6 | 50 % |

- **Al volver a verlas baja 1,3 ms**, lo mismo que se ve en las grabaciones: 0,8 de animar y 0,5 de las sombras.
- **Entre criaturas las pasadas se solapan**: esa escena mide también la carga del mundo. No hay que fiarse de los 2,6 ms.

**Cada una por separado**, escena `turns` a 1920 × 1080, 8 turnos de segundo y medio: ninguna, 16,9 ms; todas, 14,0. Sobre lo que ya había en la 0.6.0, animar una vez ahorra 0,50 ± 0,28 y las sombras 0,17 ± 0,23. El margen es grande: con
todos los mods hay más ruido que cuando se midió la 0.6.0.

**Menos de lo que se pedía** en el plan, 0,8 y 1,0 ms. Se quedan porque el ahorro se ve igual en la grabación y en los FPS, no cambian la imagen y son poco código.
