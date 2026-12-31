# Estado de Cadencia

**0.6.0-beta.1** · Minecraft 26.4.1 · Ramas `feat/0.6.1` y `feat/0.7.0` · 31 de diciembre de 2026

**Meta** · Reducir el tiempo del hilo de renderizado sin cambiar la imagen ni mezclar vistas. [Plan](PLAN.md) · [Cambios](CAMBIOS.md)

## Con todos los mods

La combinación completa de Couchcraft, 114 mods, había bajado mucho los FPS. **No lleva Cadencia, y con ella recupera parte.** Dos jugadores a 4K:

| | Sin Cadencia | Con la 0.6.0 |
| --- | ---: | ---: |
| Entre criaturas | 28 FPS | **32** |
| Al volver a verlas | 31 | **43** |
| En una aldea | 49 | 50. Manda la gráfica |

Ningún mod tiene la culpa: se van sumando. [De dónde sale](PLAN.md#de-dónde-sale-la-regresión) y [lo medido](MEDIDAS.md#con-todos-los-mods). El [plan](PLAN.md) está rehecho para este montaje.

La 0.6.0 está instalada en `Couchcraft/run/completo` desde el 31 de diciembre, con el medidor de spark apagado.

**La 0.6.1 y la 0.7.0 están escritas y pasan sus pruebas, pero no se han jugado.** Antes hay que cerrar [lo que cuelga el juego al entrar en el mundo](PORTING-26.4.1.md#losing-the-graphics-card), que no es de Cadencia. Después:

- [ ] 0.6.1: la galería con una barra luminosa, sin el arreglo y con él. `run/trial.sh`.
- [ ] 0.7.0: animar las dos veces y comparar cada pieza, con lo que hay en `run/check-070`. Luego la escena `turns` y mirar las criaturas en movimiento.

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
- [ ] 0.6.1 · [Con todos los mods](PLAN.md#061--con-todos-los-mods). Es lo siguiente.
- [ ] 0.7.0 · [Animar cada criatura una vez](PLAN.md#070--animar-una-vez), y no dos.
- [ ] 0.8.0 · [Sombras](PLAN.md#080--sombras).

[Mediciones de las tres primeras versiones](MEDIDAS.md) · [Ajustes](AJUSTES.md) · [Compatibilidad](MODS.md)

## Decidido

- **Se juega con Sodium, Iris y Complementary Unbound.** Radiante queda aparcado, y con él lo pensado para acompañarlo. El orden nuevo está en el [plan](PLAN.md#versiones).
- **Las sombras de Complementary se quedan a 192 bloques.** Bajarlas a 128 queda como [recurso](PLAN.md#sin-versión--ajustes) si algún día falta fluidez.
- **Fuera los experimentos de partículas y transparencias.** Jugados encendidos, [no ganan nada](MEDIDAS.md#los-experimentos-de-la-040).
- **Las criaturas siguen animadas, con EMF.** Quitarlo da FPS, pero las deja con los ojos vacíos.
- **Cadencia sigue.** Entre criaturas, a 4K y con dos jugadores, iban a 42 FPS con la gráfica al 59 %. Con la 0.6.0, a 55 y al 75 %. Con todos los mods hace todavía más falta: 32 FPS y la gráfica al 35 %.

## Pendiente

- [ ] Las [pausas de Java](PLAN.md#sin-versión--ajustes), que es lo que queda para los tirones. Los ajustes de EMF, medidos: no se notan.
- [ ] `-PmainMods` copia ya de `run/completo`. Comprobado que compila y que copia, sin jugar ninguna partida así.
- [ ] Buscar la causa de los picos de 87 y 90 ms con `SLOWEST` y `gc.log`.
- [ ] Comparaciones largas en el salón, con cuatro jugadores y con OpenGL.
