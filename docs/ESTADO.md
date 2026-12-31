# Estado de Cadencia

**0.8.0-beta.1** · Minecraft 26.4.1 · Rama `feat/0.8.0`, sobre `feat/0.7.0` y `feat/0.6.1` · 31 de diciembre de 2026

**Meta** · Reducir el tiempo del hilo de renderizado sin cambiar la imagen ni mezclar vistas. [Plan](PLAN.md) · [Cambios](CAMBIOS.md)

## Con todos los mods

La combinación completa de Couchcraft, 114 mods, había bajado mucho los FPS. **Con Cadencia recupera parte.** Dos jugadores a 4K:

| | Sin Cadencia | 0.6.0 | **0.8.0** |
| --- | ---: | ---: | ---: |
| Entre criaturas | 28 FPS | 33 | **36** |
| Al volver a verlas | 31 | 44 | **46** |
| En una aldea | 49 | 50 | Sin medir. Manda la gráfica |

Ningún mod tiene la culpa: se van sumando. [De dónde sale](PLAN.md#de-dónde-sale-la-regresión) y [lo medido](MEDIDAS.md#la-080-contra-la-060).

**La 0.6.1, la 0.7.0 y la 0.8.0, hechas** y jugadas con el guion: [qué hacen](CAMBIOS.md#080-beta1--sombras). En `Couchcraft/run/completo` está instalada la 0.6.0. **Por decidir:** cambiarla por la 0.8.0.

**Sin probar:** en la tele y con los mandos, con cuatro jugadores, con OpenGL y en una partida larga. Tampoco se han mirado una por una las criaturas que cambian de velocidad con la 0.7.0.

## La 0.6.0, hecha

Los objetos y las animaciones cuestan menos, y se ven igual. Con dos jugadores a 4K y los mods con los que se juega, media de tres pasadas de cada versión, alternadas:

| | Sin esas mejoras | 0.5.0 | 0.6.0 | Gráfica, con la 0.6.0 |
| --- | ---: | ---: | ---: | ---: |
| Entre criaturas | 42 FPS | 50 | **55** | 75 % |
| Al volver a verlas | 48 | 58 | **66** | 92 % |

La primera columna es de otra tanda del mismo día. En una casa (90 FPS), en una granja (67) y en un bosque manda la gráfica, y ahí ya no se gana.

[Cómo funciona](CAMBIOS.md#060-beta1--no-recalcular) · [Medidas](MEDIDAS.md#la-060-contra-la-050)

**Sin probar, ni la 0.5.0 ni la 0.6.0:** en la tele y con los mandos, con el inventario abierto, con cuatro jugadores, con OpenGL, cambiando de dimensión y en una partida larga.

## Hasta aquí

Las seis primeras versiones están en GitHub, cada una en su rama y con su tag. El envío a la GPU sigue en el hilo del juego.

- [x] 0.1.0 · Tiempo de CPU y fotograma, fases anidadas y vistas.
- [x] 0.2.0 · Reutilización de índices y recorridos de renderizadores.
- [x] 0.3.0 · Tareas con datos aislados, cola limitada y anulación cuando cambia el contexto.
- [x] 0.4.0 · Diagnóstico de fotogramas lentos.
- [x] 0.5.0 · Objetos con texturas de 128x.
- [x] 0.6.0 · Escribir objetos y animar criaturas sin repetir trabajo.
- [x] 0.6.1 · Que se vea igual con todos los mods. Sin subir.
- [x] 0.7.0 · Animar cada criatura una vez, y no dos. Sin subir.
- [x] 0.8.0 · No preparar dos veces las criaturas para su sombra. Sin subir.

[Mediciones de las tres primeras versiones](MEDIDAS.md) · [Ajustes](AJUSTES.md) · [Compatibilidad](MODS.md)

## Decidido

- **Se juega con Sodium, Iris y Complementary Unbound.** Radiante queda aparcado, y con él lo pensado para acompañarlo. El orden nuevo está en el [plan](PLAN.md#versiones).
- **Las sombras de Complementary se quedan a 192 bloques.** Bajarlas a 128 queda como [recurso](PLAN.md#sin-versión--ajustes) si algún día falta fluidez.
- **Fuera los experimentos de partículas y transparencias.** Jugados encendidos, [no ganan nada](MEDIDAS.md#los-experimentos-de-la-040).
- **Las criaturas siguen animadas, con EMF.** Quitarlo da FPS, pero las deja con los ojos vacíos.
- **Cadencia sigue.** Entre criaturas, a 4K y con dos jugadores, iban a 42 FPS con la gráfica al 59 %. Con la 0.6.0, a 55 y al 75 %. Con todos los mods hace todavía más falta: 32 FPS y la gráfica al 35 %.

## Pendiente

- [ ] Las [pausas de Java](PLAN.md#sin-versión--ajustes), que es lo que queda para los tirones. Los ajustes de EMF, medidos: no se notan.
- [ ] Buscar la causa de los picos de 87 y 90 ms con `SLOWEST` y `gc.log`.
- [ ] Comparaciones largas en el salón, con cuatro jugadores y con OpenGL.
