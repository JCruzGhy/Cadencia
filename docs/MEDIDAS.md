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
