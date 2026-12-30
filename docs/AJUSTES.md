# Ajustes de Cadencia

Los ajustes se pasan como argumentos de Java antes de arrancar. No hay menú ni cambios en los perfiles.

| Argumento | Por defecto | Para qué sirve |
| --- | --- | --- |
| `-Dcadencia.profile=true` | Apagado | Escribe los tiempos en `logs/latest.log` |
| `-Dcadencia.disableReuse=true` | Apagado | Vuelve al recorrido y ordenación originales para comparar |
| `-Dcadencia.fullItems=true` | Apagado | Dibuja los objetos con todas sus caras, como Minecraft, para comparar |
| `-Dcadencia.workers=2` | 2 | Hilos compartidos entre diagnóstico y geometría, de 0 a 6. Con 0 se omiten los cálculos de geometría en paralelo y se resumen los tiempos localmente |
| `-Dcadencia.particles=true` | Apagado | Adelanta las esquinas de la segunda mitad de capas con 256 a 32 768 partículas |
| `-Dcadencia.items=true` | Apagado | Adelanta el orden de bloques y objetos transparentes con 256 a 65 536 entradas sin OIT |

## Leer el registro

`FRAME` cubre hasta 4096 intervalos o unos cinco segundos. Cuenta de comienzo a comienzo del fotograma, con límites de FPS, pausas, ticks y esperas. `cpuUs` mide el hilo actual, vale −1 si Java no lo proporciona. La diferencia con el tiempo total incluye esperas y tiempo sin ejecutar. No mide la GPU.

`STAGES` indica medias por fotograma en microsegundos. Divide por 1000 para obtener milisegundos. La vista 0 recoge el trabajo general, como los ticks de todos y la presentación. Las vistas 1 a 4 siguen al renderizador por orden de aparición. No identifican cuentas. Al cambiar el conjunto de vistas comienza otra muestra.

| Campo | Qué incluye |
| --- | --- |
| TICK | Actualizaciones del cliente |
| EXTRACT | Extracción completa de una vista |
| ENTITIES y BLOCK_ENTITIES | Partes de EXTRACT para entidades y bloques especiales |
| RENDER | Dibujo completo de la vista, incluidas esperas |
| PREPARE | Preparaciones de Minecraft dentro de RENDER, incluidas las que solicita Iris |
| PRESENT | Llamada a presentar la superficie |

Los tiempos anidados ya están incluidos en sus padres. La composición y el resto de llamadas también cuentan en FRAME. Las ventanas pueden cruzar escenas. Para compararlas usa las líneas PERF de la partida. El perfil tiene coste propio.

`LATE` dice cuántos fotogramas de cada mil pasan de 16,67 ms (`over60Hz`) y de 8,33 ms (`over120Hz`). Es lo que se nota en una tele de 60 o de 120 Hz.

`SLOWEST` es el fotograma más lento de la ventana, con sus fases sumadas para todas las vistas. `msAgo` dice cuánto hace que terminó, contando desde la hora de la línea. En las partidas de desarrollo, `run/automated/gc.log` guarda la hora de cada pausa de Java. Si coinciden, la causa es la memoria. Una pausa alarga la fase en la que cae.

`ITEMS` dice cuántas capas de objetos se escriben por fotograma y con cuántas caras, en la imagen (`PICTURE`) y en las sombras (`SHADOWS`), sumando a todos los jugadores. Una capa es una textura: un objeto normal tiene una y una poción, dos. Su tiempo es la fase ITEMS, que ya está dentro de PREPARE.

`REUSE` cuenta los lotes transparentes que ya estaban ordenados y cuántos índices reutilizaron en la ventana. No mide tiempo ahorrado.

`VIEW` mide por vista la suma de EXTRACT y RENDER en cada fotograma. Incluye ceros si la vista existe pero se oculta. No cuenta la espera entre ambas fases.

`JOBS` informa del número de trabajadores configurados, de cuántas tareas acabaron a tiempo (`completed`) y de cuántas resolvió el hilo del juego (`fallback`). Los cálculos de diagnóstico usan un solo grupo para toda la pantalla. Las opciones de geometría funcionan también sin perfil. Si todas las opciones y el perfil están apagados, no se abren hilos.

`GEOMETRY` cuenta lotes candidatos (`offered`), lotes aprovechados (`used`) y partículas o índices realmente usados (`elements`). Se suma toda la pantalla por ventana de perfil. Las diferencias pueden indicar saturación, trabajo tardío o datos modificados. Los contadores no miden el ahorro de tiempo.
