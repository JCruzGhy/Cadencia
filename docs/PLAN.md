# Cadencia · Repartir el trabajo de cada fotograma

30 de diciembre de 2026 · Minecraft Java 26.4.1 · Fabric · Windows

## En corto

**Se juega con Sodium, Iris y Complementary Unbound**, y Radiante queda aparcado. El plan anterior estaba pensado para Radiante, así que este lo sustituye entero.

Con vuestros mods y texturas, a 4K y con dos jugadores, entre 120 criaturas vais a **42 FPS con la gráfica al 59 %**: el límite es el procesador, que es lo que Cadencia puede
aliviar. En un bosque vais a 66 con la gráfica al 99 %, y ahí no puede hacer nada.

| Qué hacer | Cuánto podría dar entre criaturas | Dónde |
| --- | --- | --- |
| 1. **Objetos con texturas de 128x**: menos caras donde no se ven | Hasta 6 ms de 24. De 42 a 56 FPS | Cadencia 0.5.0 |
| 2. **Animaciones de criaturas**, de EMF, sin quitarlas | Una parte de sus 7 ms | Primero sus ajustes. Luego, Cadencia |
| 3. **Sombras**: un tercio del fotograma | 2,4 ms solo con acercarlas a 128 bloques | Ajuste del shader. Luego, Cadencia |
| 4. Tirones y pausas de Java | Sin medir con este montaje | Ajustes |

Los topes están medidos quitando cada cosa, solo para saber cuánto pesa. **EMF no se quita:** sin él, las criaturas animadas se quedan con los ojos vacíos, y el usuario no lo quiere.
Lo que se consiga será menos. Se mantiene lo de siempre: el hilo que dibuja lee el mundo y habla con la gráfica, y **no se baja la
calidad**. La situación está en [ESTADO](ESTADO.md), lo comprobado en [CAMBIOS](CAMBIOS.md) y los números en [MEDIDAS](MEDIDAS.md#con-los-mods-principales).

## El equipo y la meta

i7-13700KF, RTX 5080, 32 GB DDR4. Dos personas, una instancia y la tele del salón, una TCL 65C8L de 120 Hz a 3840 × 2160. Los mods, texturas y ajustes son
[los principales de Couchcraft](../../Couchcraft/docs/MODS.md#los-principales).

| Meta | Tiempo por fotograma | Prioridad |
| --- | ---: | --- |
| 60 FPS | 16,67 ms | Mantenerlos también entre criaturas. Hoy faltan 7 ms |
| 90 FPS | 11,11 ms | Solo si la gráfica deja. En el bosque ya no deja |

Los 120 FPS dejan de ser una meta con estas texturas a 4K: sin objetos detallados, la misma escena ya pone la gráfica al 91 % con 67 FPS.

## Dónde está el coste

Partida `performance` de Couchcraft a 4K, 120 criaturas y la arena, con los mods principales. 24,6 ms por fotograma. Cada muestra cuenta en una sola fila.

| Trabajo | Imagen | Sombras | Total | Parte |
| --- | ---: | ---: | ---: | ---: |
| **Objetos** tirados, en marcos o en la mano | 2,4 ms | 2,4 ms | **4,8 ms** | 20 % |
| **Animar criaturas**, EMF | 2,3 | 0,5 | **2,9** | 12 % |
| Modelos de criaturas, los de EMF y los normales | 2,2 | 1,6 | 3,8 | 15 % |
| Textos, bloques y resto de lo que se prepara | 1,1 | 0,5 | 1,6 | 6 % |
| Apuntar criaturas | 0,8 | 0,4 | 1,2 | 5 % |
| Elegir y extraer criaturas | 1,1 | 0,9 | 2,0 | 8 % |
| Elegir terreno | 1,5 | 1,0 | 2,5 | 10 % |
| Órdenes a la gráfica | 1,4 | 0,6 | 2,0 | 8 % |
| Iris, interfaz, partículas y resto | 2,2 | 0,2 | 2,4 | 10 % |
| Ticks de los jugadores | | | 1,4 | 6 % |

**Las sombras suman 8,1 ms, el 33 %.** Las partículas, 0,07 ms. Ordenar transparencias no aparece.

La grabación anterior daba 11,1 ms en una escena parecida, con las texturas de Minecraft, sin EMF, otro shader y menos distancia. El trabajo se ha doblado.

### Por qué pesan tanto los objetos

Un objeto plano, como un filete, lleva una cara delante, otra detrás y una por cada trozo de borde. Con la textura normal son unas 34. Con la de 128x de rotrBLOCKS, unas 300, y
alguno pasa de 3000. Cada objeto a la vista se escribe cuatro veces por fotograma: imagen y sombra, por dos jugadores.

De ese tiempo, más de la mitad es de Iris, que por cada cara vuelve a calcular hacia dónde mira y el centro de su textura. En un objeto plano solo hay seis orientaciones.

**Falta saber cuántos objetos se ven en una casa de verdad.** La arena está llena a propósito, y tampoco se han contado los suyos. Marcos, soportes de armadura, granjas y cofres reventados se le parecen; un paseo, no.

## Versiones

| Versión | Propósito | Se queda si… |
| --- | --- | --- |
| 0.4.0 | Cerrar lo que hay: el diagnóstico de fotogramas lentos. Los experimentos de partículas y transparencias, apagados | Pasa `build`, que ya pasa |
| Sin versión | Ajustes que no piden programar | Lo dice la tabla de [MEDIDAS](MEDIDAS.md#con-los-mods-principales) |
| **0.5.0** | **Objetos.** Lados sencillos en las sombras y de lejos | Baja al menos 3 ms en la arena y las capturas de cerca no cambian |
| 0.6.0 | Escribir objetos y modelos sin recalcular lo que no cambia | Baja al menos 1 ms más, con Iris y sin él |
| 0.7.0 | Sombras: no elegir ni extraer dos veces lo mismo | Baja al menos 1 ms, con las mismas sombras |
| Después | Repartir entre hilos lo que quede de objetos y modelos | Sigue mandando el procesador |

Quitar trabajo va antes que repartirlo: no necesita copias, esperas ni otro hilo.

### 0.4.0 · Cerrarla

Con el perfil nuevo, sus dos experimentos **no merecen más tiempo**: las partículas son un 0,3 % del fotograma y las transparencias no salen. Lo útil es el diagnóstico (`LATE`,
`SLOWEST`, `gc.log` y `warm-creatures`).

- [x] `build`, con y sin Couchcraft 0.8.1-beta.1.
- [x] Jugarla con dos jugadores, y mirar las capturas.
- [ ] Decidir si los experimentos se quitan o se quedan apagados. Quitarlos deja menos código que mantener en cada versión.

### Sin versión · Ajustes

- [ ] **Sombras a 128 bloques** en Complementary: de 42 a 47 FPS entre criaturas. Se pierden las de lo que está más lejos. Mirarlo en la tele y decidir.
- [ ] **Ajustes de EMF.** `animationLODDistance`, hoy en 20 bloques: a partir de ahí anima menos a menudo. Probar 8 y 12, y mirar si se nota.
- [ ] **Animar menos especies**, solo si hace falta y preguntando cuáles. Las elige `config/packs/creatures.py`, en Couchcraft. La que se deje de animar tiene que volver a la textura
  original de ModernArch: con la de ahora se quedaría sin ojos.
- [ ] **Pausas de Java** con este montaje: `-XX:+UseCompactObjectHeaders`, y ZGC con los FPS limitados a los de la tele.
- [x] **Entity Culling e ImmediatelyFast**: no se notan. Descartados.

### 0.5.0 · Objetos

- [ ] **Medir en un sitio normal:** una casa con marcos y soportes, y una granja con treinta animales. Si ahí los objetos no llegan al 5 %, esta versión baja de prioridad.
- [ ] **Lados sencillos.** Al crear el modelo, guardar otro con los lados sacados de la misma silueta a menos detalle, 16 o 32 divisiones. Delante y detrás no cambian: la textura
  sigue siendo la de 128x.
- [ ] **Usarlos en todas las sombras.** El mapa de sombras no llega a distinguir un escalón de 1/128 de bloque. Es la mitad del gasto.
- [ ] **Usarlos de lejos en la imagen.** A 4K y pantalla partida, el escalón de un objeto tirado baja de un píxel a unos 3 bloques, y el del modelo de 32 a unos 12. La distancia sale
  del tamaño en pantalla, no de un número fijo.
- [ ] **De cerca, en la mano y en los menús, siempre el completo.**
- [ ] Comparar capturas píxel a píxel de cerca, y a la distancia del cambio.

Se engancha en `ItemModelGenerator.getSideFaces` y al preparar cada objeto en `ItemFeatureRenderer`. No toca Sodium ni Iris, y sirve igual sin ellos y con un solo jugador.

### 0.6.0 · No recalcular

- [ ] Para cada cara, calcular una vez su orientación y su centro de textura, y girar solo las que hagan falta. Hay que respetar el formato de Iris, que cambia entre versiones: va en
  `compat/iris`, y si no lo reconoce, el camino normal.
- [ ] Ver si la imagen y la sombra de un jugador escriben los mismos vértices. Si es así, escribirlos una vez.
- [ ] Lo mismo con los modelos de EMF, con las mismas animaciones y los mismos ojos. Es LGPL: se lee, no se copia.

### 0.7.0 · Sombras

- [ ] Elegir y extraer criaturas cuesta 0,9 ms en las sombras, y ya se había hecho para la imagen. Reutilizar las que salen en las dos.
- [ ] Elegir terreno, 1,0 ms. Con el sol y el jugador quietos la lista no cambia.
- [ ] **Nunca** quitar la sombra de algo que se ve.

## Lo que se descarta

| Idea | Por qué |
| --- | --- |
| Lo pensado para Radiante | Aparcado. Lo que se aprendió sigue en [RADIANTE](RADIANTE.md) |
| Más trabajo en partículas y transparencias | 0,3 % del fotograma |
| Ayudar en bosques y volando | Manda la gráfica. Las hojas planas de rotrBLOCKS dan mucho más que cualquier mod |
| DLSS con Complementary | Ganaría poco en el bosque y nada entre criaturas. Está en [el estado de los dos proyectos](../../Docs/ESTADO.md) |
| Dibujar los dos jugadores a la vez en hilos distintos | Minecraft, Sodium e Iris guardan estado común. Rompería lo que separa a un jugador del otro |

## Cómo encaja con Couchcraft

Cada jugador tiene cámara, nivel cliente, partículas, interfaz y renderizadores propios. Couchcraft cambia el jugador activo en el único Minecraft. Los modelos de los objetos son
los mismos para los dos y no cambian mientras no se recarguen los recursos: por eso guardar su versión sencilla no puede mezclar jugadores.

Todo lo que dependa de la vista, como la distancia, se decide al preparar cada objeto y no se guarda. Al recargar recursos se tira lo guardado. Si un modelo no se reconoce, se
dibuja como siempre.

No se copia código de Sodium, Iris, EMF ni Radiante. Los detalles de cada versión se revisan en [PORTING](PORTING-26.4.1.md).

## Cómo decidir si compensa

**Medir con el montaje de verdad**, no con el de contenido y Complementary Reimagined de las primeras versiones: da la mitad de trabajo y otro reparto. Los paquetes y ajustes se
copian de `Couchcraft/run/iris`, y `Couchcraft/run/iris-measures/perf.sh` juega la partida cambiando una sola cosa.

Primero comprobar la imagen y el aislamiento de cada jugador. Después alternar al menos tres veces con y sin el cambio: entre dos pasadas iguales hay hasta 2 FPS de diferencia.

**La medida principal es cuántos fotogramas llegan tarde** a 60 Hz, la línea `LATE`. Es lo que se ve en la tele. Después, p95, p99 y la media. Una media mejor con más tirones, errores
de luz o cambios en P2 no basta.

## Procedencia

- [Estudio inicial](../../Docs/PLAN-MOD-CRIATURAS.md) y [plan del salón](../../Docs/Plan-Minecraft-Cooperativo.md).
- [Los mods principales y lo que cuestan](../../Couchcraft/docs/MODS.md#los-principales), en Couchcraft.
- Grabaciones, registros y capturas en `Couchcraft/run/iris-measures`. Las herramientas para leerlas, en `Couchcraft/run/radiante/measures/tools`: `Split` hace la tabla de arriba.

Estos enlaces externos al repositorio corresponden al espacio de trabajo original.
