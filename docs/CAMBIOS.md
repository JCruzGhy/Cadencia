# Cambios de Cadencia

Qué se ha ido resolviendo en cada versión, cómo funciona y cómo se comprobó. Lo que falta está en [ESTADO.md](ESTADO.md).

## 0.8.0-beta.1 · Sombras

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Criaturas para la sombra | Iris volvía a preparar cada criatura para su sombra, en el mismo instante en que Minecraft ya lo había hecho para la imagen. Ahora usa lo mismo. Las que solo proyectan sombra, sin verse, se preparan como siempre | [ExtractedCreaturesTest](../src/test/java/dev/cadencia/render/ExtractedCreaturesTest.java). La galería `creatures`, siete tandas: las diferencias son las de dos fotos iguales |

De 0,93 a 0,43 ms. **Distinto del plan:** no se reutiliza la lista de terreno de las sombras. Depende de hacia dónde mira el jugador, así que solo valdría estando quieto y sin girar la cámara.

## 0.7.0-beta.1 · Animar una vez

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Una animación por vista | EMF anima cada criatura al apuntarla, para colocar lo que lleva puesto, y otra vez al dibujarla. La primera se guarda en el estado de esa criatura, que es nuevo en cada vista, sombra y fotograma, y la segunda vez solo se coloca | [AnimationResultsTest](../src/test/java/dev/cadencia/compat/entity_model_features/AnimationResultsTest.java). Diez escenas animando las dos veces y comparando cada pieza: iguales en 327.273 de 327.552 |

De 2,83 a 2,01 ms. No cambia la velocidad de las animaciones: el paquete Fresh Animations ya se protege de ejecutarse dos veces en un fotograma. Solo unas quince fórmulas suyas no lo hacen, de ranas, slimes, pandas y el sniffer. Esas
iban al doble y ahora van como las escribió su autor. **No se han mirado esas criaturas una por una.**

Se apaga, como lo demás que se reutiliza, con `-Dcadencia.disableReuse=true`.

## 0.6.1-beta.1 · Con todos los mods

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| La luz de Re:Animal | Tiñe los objetos cerca de sus medusas y barras luminosas, dentro del método que Cadencia sustituye con shaders. Los que toca esa luz se escriben por el camino de siempre | [GlowLightTest](../src/test/java/dev/cadencia/compat/reanimal/GlowLightTest.java). La galería de noche, antes y después |
| Manchas oscuras en los cantos | Iris completa cada cara con sus cuatro esquinas, y tiene que saltarse el último vértice cuando Sodium escribe muchos de golpe. Lo buscaba por un nombre viejo. Un objeto escrito esquina a esquina tras otro escrito de golpe salía mal iluminado, y los siguientes también. **Ya pasaba en la 0.6.0** con los objetos reflejados | [FacesAfterSodiumTest](../src/test/java/dev/cadencia/compat/iris/FacesAfterSodiumTest.java), que falla sin el arreglo, y la galería de noche |
| Pruebas | Las escenas esperan a que el terreno esté hecho, y `-PmainMods` copia los 114 mods de `run/completo` | Jugado |

## 0.6.0-beta.1 · No recalcular

Nada de esto cambia la imagen: se escribe lo mismo con menos trabajo.

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Objetos con shaders | Iris cambia el formato antes de que Sodium lo mire, y Sodium deja los objetos en el camino más lento, valor a valor. Ahora cada objeto se escribe de una vez por la API pública de Sodium, con el traductor que Iris ya pone ahí para las criaturas | [ItemWriterTest](../src/test/java/dev/cadencia/compat/ItemWriterTest.java): los mismos bytes que Minecraft |
| Objetos del mismo material, juntos | Minecraft ya lo hace con las criaturas. Los objetos llegaban mezclados, y entre criaturas se empezaba a escribir 80 veces por fotograma para 8 dibujos | [ItemGroupsTest](../src/test/java/dev/cadencia/item/ItemGroupsTest.java). `BUILDERS`: ahora, una por dibujo |
| Variables de las animaciones, con EMF | Cada animación lee y escribe decenas de variables, y EMF pedía la tabla entera a la criatura en cada una. Ahora, una vez por animación | [AnimationVariablesTest](../src/test/java/dev/cadencia/compat/entity_model_features/AnimationVariablesTest.java), y 58,7 millones de consultas en una partida, todas iguales |
| Medir por turnos | La escena `turns` enciende y apaga cada mejora en la misma partida, para ver décimas | [Medidas](MEDIDAS.md#la-060-contra-la-050) |

**Distinto del plan.** Se pensaba recordar la orientación de cada cara. No hizo falta: el coste estaba en el camino lento, y no en la cuenta. Y la imagen y la sombra no se pueden escribir una sola vez, porque Iris gira las posiciones de la sombra antes de escribirlas.

Se apagan con `-Dcadencia.disableFastItems=true` y `-Dcadencia.disableReuse=true`. Si Sodium, Iris o EMF no están, o EMF es otra versión, cada cosa va como siempre.

Jugado el 30 de diciembre de 2026: la arena de Couchcraft, la casa, la granja, la galería y los turnos, con dos jugadores. La galería también con uno y sin Sodium ni Iris, antes y después de recargar los recursos.

## 0.5.0-beta.1 · Objetos

Minecraft le pone a un objeto plano una cara por cada trozo de borde: unas 300 con texturas de 128x. Cadencia escribe solo las que hacen falta. Delante y detrás no cambian nunca.

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Lados sencillos | De la misma silueta, en celdas de 1/16, 1/32 o 1/64 del objeto. Lo más estrecho que una celda, como la cuerda de un arco, se conserva | [OutlineTest](../src/test/java/dev/cadencia/item/OutlineTest.java) |
| En las sombras | Siempre, con escalones de 1/64 de bloque como mucho: el borde se mueve menos que un punto del mapa de sombras | Capturas con el sol bajo |
| En la imagen | Solo cuando el escalón ocupa menos de un píxel en la vista de ese jugador. Con dos jugadores a 4K, un objeto tirado empieza a unos 6 bloques | Galería con ocho distancias |
| Caras que miran hacia atrás | No se escriben en la imagen. La gráfica ya las descartaba, así que no cambia ningún píxel, y sirve también de cerca | [DetailedQuadsTest](../src/test/java/dev/cadencia/item/DetailedQuadsTest.java) |
| En la mano y en los menús | Como siempre, con todas sus caras | Solo se activa al preparar el mundo |
| Diagnóstico | `ITEMS` cuenta objetos y caras, y la fase ITEMS, su tiempo | Partidas con perfil |

**Dos cosas distintas del plan.** No se engancha en `getSideFaces`, porque Sodium pone los lados por su cuenta y no lo llama: se reconoce el objeto ya hecho, por sus medidas, y vale con Sodium y sin él. Y lo de no escribir las caras de atrás no estaba previsto: hacía falta porque en una casa casi todo está a menos de 12 bloques.

**Quitado: los experimentos de partículas y transparencias de la 0.4.0.** Se jugaron encendidos por primera vez y [no ganan nada](MEDIDAS.md#los-experimentos-de-la-040). El código sigue en la rama `feat/0.4.0`.

Lo guardado va dentro de la lista de caras del modelo, así que se tira con él al recargar los recursos. Si un objeto no se reconoce, se dibuja como siempre. Se apaga con `-Dcadencia.fullItems=true`.

Jugado el 30 de diciembre de 2026: la arena de Couchcraft, una casa, una granja y la galería, con dos jugadores a 4K y [los mods principales](../../Couchcraft/docs/MODS.md#los-principales). La galería también con un jugador y sin Sodium ni Iris, antes y después de recargar los recursos.

## 0.4.0-beta.1 · Partículas y transparencias

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Partículas | Se rotan cuatro esquinas por partícula en una copia de la segunda mitad de la capa. La primera mitad usa el renderizador habitual | Comparar posición, orden, UV, luz y color con Minecraft en GeometryTest |
| Objetos y bloques | Se calculan índices a partir de distancias copiadas. El hilo del juego comprueba las distancias antes de usarlos | Empates, ceros con signo, NaN, pasadas anidadas y cambios de distancia |
| Plazo de entrega | Se intenta recoger el resultado una vez. Si falta, el juego sigue por su ruta normal | JobTest con cola ocupada y tarea fallida |
| Fotogramas lentos | `LATE` cuenta los que llegan tarde a 60 y 120 Hz. `SLOWEST` guarda las fases del peor. Las partidas con perfil escriben las pausas de Java en `gc.log` | [FramesTest](../src/test/java/dev/cadencia/profile/FramesTest.java) y la partida Close040: 106 pausas de más de 5 ms en `gc.log`, contando la carga |
| Criaturas en caliente | La escena `warm-creatures` repite las 120 criaturas de Couchcraft tras las otras ocho | Close040: 103,6 FPS, p95 de 12,16 ms y ningún fotograma tarde a 60 Hz |

Partículas y transparencias estaban apagadas de fábrica, y se quitaron en la 0.5.0. El trabajo sobre objetos se limita a ordenar transparencias.

Close040, 30 de diciembre de 2026: las diez escenas con dos jugadores a 4K, Sodium, Iris, Complementary Reimagined y perfil. Pasan `verifyTrial` y las cuatro comprobaciones, y las dos vistas están bien en las diez capturas. También se jugó la arena de Couchcraft con [los mods principales](../../Couchcraft/docs/MODS.md#los-principales): 39,1 FPS, frente a 40,9 y 43,2 sin Cadencia. Es una sola pasada y con el equipo en uso, así que no dice si instalarla cuesta algo.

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
