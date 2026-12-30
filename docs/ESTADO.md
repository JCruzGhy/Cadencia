# Estado de Cadencia

**0.5.0-beta.1** · Minecraft 26.4.1 · Rama `feat/0.5.0` · 30 de diciembre de 2026

**Meta** · Reducir el tiempo del hilo de renderizado sin cambiar la imagen ni mezclar vistas. [Plan](PLAN.md) · [Cambios](CAMBIOS.md)

## La 0.5.0, hecha

Los objetos con texturas de 128x cuestan menos. Con dos jugadores a 4K y los mods con los que se juega, media de tres pasadas con el cambio y tres sin él, alternadas:

| | Sin | Con | Gráfica |
| --- | ---: | ---: | --- |
| Entre criaturas | 42 FPS | **52** | Del 59 al 70 % |
| Al volver a verlas | 48 | **62** | Del 66 al 85 % |
| En una casa, con 16 marcos y 4 soportes | 80 | **90** | Del 85 al 97 % |
| En una granja con 30 animales | 68 | 67 | Al 99 % en las dos: manda ella |

De cerca, ni un píxel distinto. De lejos cambian algunos bordes, un píxel como mucho. [Cómo funciona](CAMBIOS.md#050-beta1--objetos) · [Medidas](MEDIDAS.md#objetos-más-sencillos)

**Sin probar:** en la tele y con los mandos, con el inventario abierto, con cuatro jugadores, con OpenGL, cambiando de dimensión y en una partida larga.

## Por decidir

- [ ] **Los experimentos de partículas y transparencias de la 0.4.0:** quitarlos o dejarlos apagados. Nunca se han jugado encendidos, y el perfil dice que no van a dar nada: las
  partículas son un 0,3 % del fotograma y ordenar transparencias no aparece. Quitarlos deja menos código que mantener.

## Hasta aquí

Las tres primeras versiones están en GitHub. La 0.4.0 y la 0.5.0, en sus ramas y sin subir. Desde la 0.4.0 las pruebas de geometría son opcionales. El envío a la GPU sigue en el hilo del juego.

- [x] 0.1.0 · Tiempo de CPU y fotograma, fases anidadas y vistas.
- [x] 0.2.0 · Reutilización de índices y recorridos de renderizadores.
- [x] 0.3.0 · Tareas con datos aislados, cola limitada y anulación cuando cambia el contexto.
- [x] 0.4.0 · Diagnóstico de fotogramas lentos. Partículas y transparencias, apagadas.
- [x] 0.5.0 · Objetos con texturas de 128x.
- [ ] 0.6.0 · [No recalcular](PLAN.md#060--no-recalcular). Es lo siguiente.

[Mediciones de las tres primeras versiones](MEDIDAS.md) · [Ajustes](AJUSTES.md) · [Compatibilidad](MODS.md)

## Decidido

- **Se juega con Sodium, Iris y Complementary Unbound.** Radiante queda aparcado, y con él lo pensado para acompañarlo. El orden nuevo está en el [plan](PLAN.md#versiones).
- **Las criaturas siguen animadas, con EMF.** Quitarlo da FPS, pero las deja con los ojos vacíos.
- **Cadencia sigue.** Entre criaturas, a 4K y con dos jugadores, iban a 42 FPS con la gráfica al 59 %. Con la 0.5.0, a 52 y al 70 %: aún hay de dónde sacar.

## Pendiente

- [ ] Los [ajustes que no piden programar](PLAN.md#sin-versión--ajustes): sombras a 128 bloques, los de EMF y los de Java.
- [ ] Buscar la causa de los picos de 87 y 90 ms con `SLOWEST` y `gc.log`.
- [ ] Comparaciones largas en el salón, con cuatro jugadores y con OpenGL.
