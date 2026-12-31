# Cadencia · Repartir el trabajo de cada fotograma

31 de diciembre de 2026 · Minecraft Java 26.4.1 · Fabric · Windows

## En corto

**Se juega con la combinación completa de Couchcraft: 114 mods**, más Sodium, Iris y Complementary Unbound. El plan anterior estaba hecho con los siete principales. Con todos, entre 120 criaturas, a 4K y con dos
jugadores, se va a **28 FPS con la gráfica al 32 %**: manda el procesador, y es lo que Cadencia puede aliviar.

**`run/completo` no lleva Cadencia.** Con la 0.6.0 sube a 32, y al volver a ver las criaturas, de 31 a 43. Se puede instalar ya, con [un defecto pequeño](#061--con-todos-los-mods) que arregla la 0.6.1.

| Qué hacer | Cuánto podría dar entre criaturas | Dónde |
| --- | --- | --- |
| 1. **Instalar lo que ya había** | **Hecho: 5 ms de 36. De 28 a 32 FPS** | Cadencia 0.6.1 |
| 2. **Animar cada criatura una vez**, y no dos | **Hecho: 0,8 ms** | Cadencia 0.7.0 |
| 3. **Cambiar de jugador más barato** | 1,0 a 1,3 ms. Más en una aldea | [Couchcraft](#fuera-de-cadencia) |
| 4. **Sombras**: no preparar dos veces las criaturas | **Hecho: 0,5 ms** | Cadencia 0.8.0 |
| 5. Repartir los modelos entre hilos | 2 a 3 ms, si sale bien | Después, y solo si hace falta |
| 6. Tirones: pausas de Java | No sube la media. Quita parones de hasta 31 ms | Ajustes |

**Adónde se llegaría**, sumando: **medido con la 0.8.0, 36 FPS entre criaturas y 46 al volver a verlas.** Con lo de Couchcraft, unos 37 y 49; con el quinto, unos 40 y 54, **estimados**. En una aldea, de 50 a poco más: la gráfica ya va al
85 %.

Se mantiene lo de siempre: el hilo que dibuja lee el mundo y habla con la gráfica, y **no se baja la calidad**. **EMF no se quita.** La situación está en [ESTADO](ESTADO.md), lo comprobado en [CAMBIOS](CAMBIOS.md) y
los números en [MEDIDAS](MEDIDAS.md#con-todos-los-mods).

## El equipo y la meta

i7-13700KF, RTX 5080, 32 GB DDR4. Dos personas, una instancia y la tele del salón, una TCL 65C8L de 120 Hz a 3840 × 2160. Los mods, texturas y ajustes son los de `Couchcraft/run/completo`:
[qué lleva](../../Couchcraft/docs/COMBINACION.md).

| Meta | Tiempo por fotograma | Prioridad |
| --- | ---: | --- |
| 60 FPS paseando y volando | 16,67 ms | Ya se pasa volando. En una aldea, 50 |
| 40 FPS entre 120 criaturas | 25 ms | La nueva. Hoy son 36 sin Cadencia y 31 con ella |
| Sin parones de más de 30 ms | | Es lo que más se nota en la tele |

**60 FPS entre 120 criaturas deja de ser una meta** con todos los mods: habría que quitar la mitad del trabajo.

## De dónde sale la regresión

La misma escena y la misma forma de medir, sin Cadencia. De 24,7 a 36,9 ms por fotograma. **Ningún mod tiene la culpa:** se van sumando.

| Trabajo | Principales | Todos | Diferencia |
| --- | ---: | ---: | ---: |
| **Ticks de los jugadores** | 1,4 ms | 4,1 ms | **+2,7** |
| Objetos | 4,8 | 6,5 | +1,7 |
| Animar criaturas, EMF | 2,9 | 4,4 | +1,5 |
| **Preparar la vista:** casi todo, los mapas de Xaero | 0,2 | 1,6 | **+1,4** |
| **Fuera de las vistas:** casi todo, cambiar de jugador en Couchcraft | 0,8 | 2,0 | **+1,2** |
| Elegir, extraer y apuntar criaturas | 3,2 | 4,4 | +1,2 |
| Elegir terreno | 2,5 | 3,2 | +0,7 |
| Modelos, textos, interfaz y resto | 8,9 | 10,7 | +1,8 |

Los ticks están muy repartidos: criaturas, bloques con vida propia, el radar de Xaero, partículas y avisos de una docena de mods. No hay ninguno que valga la pena atacar solo.

## Dónde está el coste

Con Cadencia 0.6.0 y todos los mods: 28,2 ms por fotograma. Cada muestra cuenta en una sola fila.

| Trabajo | Imagen | Sombras | Total | Parte |
| --- | ---: | ---: | ---: | ---: |
| Modelos de criaturas, los de EMF y los normales | 2,7 ms | 1,8 ms | 4,5 ms | 16 % |
| **Animar criaturas**, EMF | 2,6 | 0,6 | **3,2** | 11 % |
| Ticks de los jugadores | | | 3,0 | 11 % |
| Elegir terreno | 1,9 | 1,1 | 3,0 | 11 % |
| **Elegir y extraer criaturas** | 1,5 | 1,1 | **2,6** | 9 % |
| Apuntar criaturas | 1,1 | 0,8 | 1,8 | 6 % |
| Órdenes a la gráfica | 1,3 | 0,5 | 1,8 | 6 % |
| Textos, bloques y resto de lo que se prepara | 1,3 | 0,5 | 1,8 | 6 % |
| **Cambiar de jugador**, en Couchcraft | | | **1,5** | 5 % |
| Escribir los mapas de Xaero | | | 1,0 | 3 % |
| Objetos | 0,4 | 0,3 | 0,7 | 2 % |
| Iris, interfaz, partículas y resto | | | 3,3 | 12 % |

**Las sombras suman 6,9 ms, el 25 %.** Los objetos, que eran lo primero, ya casi no cuentan.

## Versiones

| Versión | Propósito | Se queda si… |
| --- | --- | --- |
| 0.4.0 | El diagnóstico de fotogramas lentos | Hecha |
| 0.5.0 | Objetos: lados sencillos, y sin las caras de atrás | Hecha: 4,4 ms |
| 0.6.0 | Escribir objetos y animar criaturas sin repetir trabajo | Hecha: 2,0 ms |
| 0.6.1 | Que se vea igual con todos los mods | Hecha |
| 0.7.0 | Animar cada criatura una vez | Hecha: 0,8 ms |
| 0.8.0 | Sombras: no preparar dos veces las criaturas | Hecha: 0,5 ms. Se pedía 1, y [se queda igual](MEDIDAS.md#la-080-contra-la-060) |
| Después | Repartir los modelos entre hilos | Sigue mandando el procesador, y una prueba corta sube al menos un 10 % |

Quitar trabajo va antes que repartirlo: no necesita copias, esperas ni otro hilo.

### 0.6.1, 0.7.0 y 0.8.0

Hechas y jugadas con el guion. Qué hacen y en qué cambiaron, en [CAMBIOS](CAMBIOS.md). Queda:

- [ ] Verlas en la tele, en una partida de verdad.
- [ ] Mirar ranas, slimes, pandas y el sniffer, que ahora se animan a la velocidad que escribió su autor.
- [ ] **Idea, sin decidir:** con los dos jugadores juntos, animar una vez para las dos vistas. Quedan 2,0 ms, y EMF ya comparte entre ellos las criaturas de más de 20 bloques.
- [ ] **Las caídas al entrar en el mundo no son de Cadencia:** pasan también sin ella. [Lo que se sabe](PORTING-26.4.1.md#losing-the-graphics-card).
- [x] **Mipmaps:** una textura de 17 × 17 de Skniro's Furniture se los quita a todos los bloques. Devolverlos **no da FPS**, y las texturas pasan de 0,8 a unos 4 GB en la gráfica. Se deja así.
- [x] **La lista de terreno de las sombras**, 1,0 ms: no se reutiliza, porque cambia en cuanto se gira la cámara.

### Después · Modelos entre hilos

4,5 ms, lo mayor que queda. Sodium e Iris dan por hecho que lo hace un solo hilo: [los obstáculos](../../Docs/PLAN-MOD-CRIATURAS.md#los-obstáculos). Primero una prueba corta y con fecha límite.

### Sin versión · Ajustes

Medidos con Cadencia y todos los mods, una pasada de cada uno. **Ninguno se nota en los FPS.** [Los números](MEDIDAS.md#los-ajustes-uno-a-uno).

- [ ] **Apagar el medidor de spark:** `"backgroundProfiler": false` en `config/spark/config.json`. De fábrica para todo Java 100 veces por segundo. Quita un 1 % de tiempo parado y no cambia nada más. **Recomendado.**
- [ ] **EMF, `retainDetailOnLowFps` en `false`.** Encendido, por debajo de 59 FPS anima más las criaturas lejanas, no menos. Da 0,2 a 0,3 ms. Falta mirar si se nota.
- [ ] **Pausas de Java.** Es lo que queda para los tirones: en la aldea, 270 ms de cada 12 s y hasta 31 ms seguidos. Probar `-XX:+UseCompactObjectHeaders`, y ZGC con los FPS limitados.
- [x] **Animar menos desde 10 bloques, en vez de 20:** 0,3 ms más. No compensa.
- [x] **Distancia de las criaturas**, `entityDistanceScaling`: está en 2, el doble de lo normal. En estas escenas da igual. Podría importar en un campo abierto, sin medir.
- [x] **Sombras a 128 bloques: se quedan a 192.** Es el recurso si falta fluidez. Medido antes de la 0.5.0, 5 FPS entre criaturas. Con el sol bajo se pierden las sombras largas.
- [x] **Entity Culling e ImmediatelyFast**: no se notan. Descartados.

## Fuera de Cadencia

- **Couchcraft: cambiar de jugador, 1,5 ms.** Cada vez que atiende a un jugador, guarda y pone lo que una docena de mods tiene apuntado de él. Más de la mitad de las veces es por un paquete que recibe el invitado. Dos arreglos que se
  suman: atender juntos los paquetes seguidos del mismo, y leer esos campos de forma directa, porque ahora Java usa su camino lento.
- **Xaero: 1,6 ms entre los dos mapas.** 1,0 es escribir el terreno nuevo, y baja en cuanto la zona está vista. Más el radar de criaturas, 0,2. No se toca.

## Lo que se descarta

| Idea | Por qué |
| --- | --- |
| Quitar mods para ganar FPS | Ninguno pesa bastante por sí solo |
| Lo pensado para Radiante | Aparcado. Lo que se aprendió sigue en [RADIANTE](RADIANTE.md) |
| Partículas y transparencias en otros hilos | Hecho, medido y quitado: [no gana nada](MEDIDAS.md#los-experimentos-de-la-040) |
| Ayudar en bosques y volando | Manda la gráfica. Las hojas planas de rotrBLOCKS dan mucho más que cualquier mod |
| DLSS con Complementary | Ganaría poco en el bosque y nada entre criaturas. Está en [el estado de los dos proyectos](../../Docs/ESTADO.md) |
| Dibujar los dos jugadores a la vez en hilos distintos | Minecraft, Sodium e Iris guardan estado común. Rompería lo que separa a un jugador del otro |

## Cómo encaja con Couchcraft

Cada jugador tiene cámara, nivel cliente, partículas, interfaz y renderizadores propios. Couchcraft cambia el jugador activo en el único Minecraft. Los modelos de los objetos son
los mismos para los dos y no cambian mientras no se recarguen los recursos: por eso guardar su versión sencilla no puede mezclar jugadores.

Todo lo que dependa de la vista, como la distancia o una animación, no se guarda de un fotograma a otro. Al recargar recursos se tira lo guardado. Si un modelo no se reconoce, se
dibuja como siempre.

No se copia código de Sodium, Iris, EMF ni Radiante. Los detalles de cada versión se revisan en [PORTING](PORTING-26.4.1.md).

## Cómo decidir si compensa

**Medir con todos los mods.** `Couchcraft/run/completo-measures/perf.sh` juega la partida en una copia de `run/completo`, con Cadencia o sin ella, y puede grabarla. Se quita sola si alguien abre su partida.

Primero comprobar la imagen y el aislamiento de cada jugador. Después alternar al menos tres veces con y sin el cambio. Lo que ahorre menos de un milisegundo, con la escena `turns` o mirando la grabación.

**La medida principal es cuántos fotogramas llegan tarde**, la línea `LATE`. Es lo que se ve en la tele. Después, p95, p99 y la media. Una media mejor con más tirones, errores
de luz o cambios en P2 no basta.

## Procedencia

- [Estudio inicial](../../Docs/PLAN-MOD-CRIATURAS.md) y [plan del salón](../../Docs/Plan-Minecraft-Cooperativo.md).
- Grabaciones, registros y capturas de todos los mods en `Couchcraft/run/completo-measures`, y sus herramientas en `tools`: `ByMod` reparte el tiempo por mod, `Tree` enseña qué hay dentro de un método y `pauses.py` suma las
  pausas de Java. `Split`, que hace las tablas de arriba, está en `Couchcraft/run/radiante/measures/tools`.
- Las de los mods principales, en `Couchcraft/run/iris-measures`.

Estos enlaces externos al repositorio corresponden al espacio de trabajo original.
