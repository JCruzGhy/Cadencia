# Ajustes de Cadencia

Los ajustes se pasan como argumentos de Java antes de arrancar. No hay menú ni cambios en los perfiles.

| Argumento | Por defecto | Para qué sirve |
| --- | --- | --- |
| `-Dcadencia.profile=true` | Apagado | Escribe los tiempos en `logs/latest.log` |
| `-Dcadencia.disableReuse=true` | Apagado | Vuelve al recorrido y ordenación originales para comparar |
| `-Dcadencia.workers=2` | 2 | Hilos para resumir los tiempos, entre 0 y 6. Con 0 lo hace el hilo del juego |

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

`REUSE` cuenta los lotes transparentes que ya estaban ordenados y cuántos índices reutilizaron en la ventana. No mide tiempo ahorrado.

`VIEW` mide por vista la suma de EXTRACT y RENDER en cada fotograma. Incluye ceros si la vista existe pero se oculta. No cuenta la espera entre ambas fases.

`JOBS` informa del número de trabajadores configurados, de cuántas tareas acabaron a tiempo (`completed`) y de cuántas resolvió el hilo del juego (`fallback`). Los cálculos de diagnóstico usan un solo grupo para toda la pantalla. Sin perfil no se abren hilos. Esta versión no cambia de hilo la geometría.
