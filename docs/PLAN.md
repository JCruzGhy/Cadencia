# Cadencia · Repartir el trabajo de cada fotograma

30 de diciembre de 2026 · Minecraft Java 26.4.1 · Fabric · Windows

## En corto

**Se juega con Sodium, Iris y Complementary Unbound**, y Radiante queda aparcado. El plan anterior estaba pensado para Radiante, así que este lo sustituye entero.

Con vuestros mods y texturas, a 4K y con dos jugadores, entre 120 criaturas vais a **42 FPS con la gráfica al 59 %**: el límite es el procesador, que es lo que Cadencia puede
aliviar. En un bosque vais a 66 con la gráfica al 99 %, y ahí no puede hacer nada.

| Qué hacer | Cuánto podría dar entre criaturas | Dónde |
| --- | --- | --- |
| 1. **Objetos con texturas de 128x**: menos caras donde no se ven | **Hecho: 4,4 ms de 24. De 42 a 52 FPS** | Cadencia 0.5.0 |
| 2. **Escribir objetos y animar criaturas** sin repetir trabajo | **Hecho: 2,0 ms de 20. De 50 a 55 FPS** | Cadencia 0.6.0 |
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

**En una casa con marcos y soportes eran el 33 % del hilo que dibuja, y en una granja, el 15 %.** [Medidas](MEDIDAS.md#una-casa-y-una-granja). En un paseo no se notan.

## Versiones

| Versión | Propósito | Se queda si… |
| --- | --- | --- |
| 0.4.0 | El diagnóstico de fotogramas lentos | Hecha |
| Sin versión | Ajustes que no piden programar | Lo dice la tabla de [MEDIDAS](MEDIDAS.md#con-los-mods-principales) |
| 0.5.0 | Objetos. Lados sencillos en las sombras y de lejos, y sin las caras de atrás | Hecha: baja 4,4 ms en la arena, y de cerca no cambia ningún píxel |
| 0.6.0 | Escribir objetos y animar criaturas sin repetir trabajo | Hecha: baja 2,0 ms en la arena, con la misma imagen |
| **0.7.0** | Sombras: no elegir ni extraer dos veces lo mismo | Baja al menos 1 ms, con las mismas sombras |
| Después | Repartir entre hilos lo que quede de objetos y modelos | Sigue mandando el procesador |

Quitar trabajo va antes que repartirlo: no necesita copias, esperas ni otro hilo.

### 0.4.0 · Cerrarla

Con el perfil nuevo, sus dos experimentos **no merecen más tiempo**: las partículas son un 0,3 % del fotograma y las transparencias no salen. Lo útil es el diagnóstico (`LATE`,
`SLOWEST`, `gc.log` y `warm-creatures`).

- [x] `build`, con y sin Couchcraft 0.8.1-beta.1.
- [x] Jugarla con dos jugadores, y mirar las capturas.
- [x] Los experimentos, jugados encendidos y quitados en la 0.5.0: [no ganan nada](MEDIDAS.md#los-experimentos-de-la-040).

### Sin versión · Ajustes

- [x] **Sombras a 128 bloques: se quedan a 192**, visto en fotos el 30 de diciembre. **Es el recurso si falta fluidez entre criaturas.** Medido antes de la 0.5.0, de 42 a 47 FPS; ahora serían de 52 a
  unos 59, calculado y sin medir. En un bosque no da nada. A mediodía casi no se nota, y entre árboles, poco. Con el sol bajo se pierden las sombras largas sobre arena, nieve y suelos lisos. Se
  cambia en los ajustes del shader. Las fotos, en `run/Shadows01` y `run/Shadows02`.
- [ ] **Ajustes de EMF.** `animationLODDistance`, hoy en 20 bloques: a partir de ahí anima menos a menudo. Probar 8 y 12, y mirar si se nota.
- [ ] **Animar menos especies**, solo si hace falta y preguntando cuáles. Las elige `config/packs/creatures.py`, en Couchcraft. La que se deje de animar tiene que volver a la textura
  original de ModernArch: con la de ahora se quedaría sin ojos.
- [ ] **Pausas de Java** con este montaje: `-XX:+UseCompactObjectHeaders`, y ZGC con los FPS limitados a los de la tele.
- [x] **Entity Culling e ImmediatelyFast**: no se notan. Descartados.

### 0.5.0 · Objetos

Hecha. Qué hace y qué cambió respecto a lo pensado, en [CAMBIOS](CAMBIOS.md#050-beta1--objetos).

- [x] **Medir en un sitio normal:** una casa y una granja.
- [x] **Lados sencillos** de la misma silueta, en todas las sombras y de lejos en la imagen, según el tamaño en pantalla.
- [x] **No escribir las caras de atrás** en la imagen. No estaba en el plan.
- [x] **De cerca, en la mano y en los menús, como siempre.**
- [x] Capturas píxel a píxel de cerca, y a la distancia del cambio.
- [ ] Verla en la tele, en una partida de verdad.

### 0.6.0 · No recalcular

Hecha. Qué hace y en qué cambió, en [CAMBIOS](CAMBIOS.md#060-beta1--no-recalcular).

- [x] Objetos por el camino rápido con shaders, y juntos los del mismo material.
- [x] Las variables de las animaciones de EMF, una vez por animación.
- [x] Ver si la imagen y la sombra escriben lo mismo: no. Iris gira las posiciones antes.
- [ ] Los modelos de las criaturas, unos 3,8 ms: ya van por el camino rápido y con un cuaderno por dibujo. Lo que queda es calcular cada pieza, y no se ha encontrado nada que sobre.

### 0.7.0 · Sombras

- [ ] Elegir y extraer criaturas cuesta 0,9 ms en las sombras, y ya se había hecho para la imagen. Reutilizar las que salen en las dos.
- [ ] Elegir terreno, 1,0 ms. Con el sol y el jugador quietos la lista no cambia.
- [ ] **Nunca** quitar la sombra de algo que se ve.

## Lo que se descarta

| Idea | Por qué |
| --- | --- |
| Lo pensado para Radiante | Aparcado. Lo que se aprendió sigue en [RADIANTE](RADIANTE.md) |
| Partículas y transparencias en otros hilos | Hecho, medido y quitado: [no gana nada](MEDIDAS.md#los-experimentos-de-la-040) |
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
