# Cambios de Cadencia

Qué se ha ido resolviendo en cada versión, cómo funciona y cómo se comprobó. Lo que falta está en [ESTADO.md](ESTADO.md).

## 0.3.0-beta.1 · Infraestructura multihilo

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Un grupo para todas las vistas | Admite de 0 a 6 hilos y hasta cuatro tareas en espera por hilo | [BatchTest](../src/test/java/dev/cadencia/work/BatchTest.java) con 0, 2, 4 y 6 trabajadores y cuatro vistas simuladas |
| Resultados en orden | Solo el hilo que envía consume. Si una tarea tarda o falla, se usa el cálculo local | Pruebas de saturación, interrupción, error, cambio de generación, fotograma, pasada y cierre |
| Percentiles por vista | Las copias de tiempos de la ventana anterior se procesan mientras se dibuja el siguiente fotograma | V03 con dos trabajadores. 32 tareas terminadas a tiempo en 11 informes y 0 resueltas localmente |

La prueba adicional Scenes02 cubrió nueve escenas, incluidas dos dimensiones simultáneas. Pasaron las cuatro comprobaciones de mundo y las 68 tareas de diagnóstico llegaron a tiempo. Se revisaron las capturas de las dos vistas.

V03 dio 84,6 FPS en la arena, p95 de 16,59 ms y p99 de 20,60. En vuelo dio 178,8 y 194,1 FPS. Mismos ajustes que V01 y V02. Tres capturas revisadas por versión. Estas pasadas con perfil activo se usan para comprobar el funcionamiento. Ver [mediciones](MEDIDAS.md) para la comparación sin perfil.

## 0.2.0-beta.1 · Menos trabajo repetido

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Orden de transparencias | Reutiliza los índices del 0 al tamaño del lote menos uno cuando las distancias ya van de mayor a menor, hasta 256 elementos | [Pruebas](../src/test/java/dev/cadencia/render/OrderedIndicesTest.java) sobre la clase del juego, empates y vuelta a la ordenación original |
| Recorridos de renderizadores | Conserva la vista iterable de cada mapa hasta el siguiente registro | Prueba de reutilización e invalidación |
| Contadores opcionales | REUSE registra lotes e índices | V02, 2240 lotes y 4032 índices reutilizados en 448 fotogramas |

V02 dio 88,0 FPS con criaturas, p95 de 14,14 ms y p99 de 17,76. En vuelo dio 172,9 y 195,3 FPS. V01 y V02 usaron 16 chunks según el servidor, frente a los 12 del informe anterior. Una pasada por versión, con perfil activo. La media bajó y los percentiles mejoraron en la arena. No se puede atribuir la diferencia al cambio.

## 0.1.0-beta.1 · Medición

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Tiempos por vista | Mide el fotograma y sus fases, con CPU del hilo y percentiles opcionales | Pruebas de percentiles, vistas, mixins y compatibilidad |
| Partida repetible | Usa la prueba de Couchcraft en un mundo nuevo de Cadencia | V01, dos jugadores a 4K con Vulkan, Iris, Complementary y contenido. Tres capturas revisadas |

V01 dio 92,2 FPS con criaturas, p95 de 14,55 ms y p99 de 17,92. En vuelo juntos y separados dio 176,4 y 196,6 FPS. En una ventana de 468 fotogramas, PREPARE ocupó 1,699 y 1,594 ms por vista. Una pasada con perfil activo. La partida mide y captura sin aserciones visuales.
