# Estado de Cadencia

**0.4.0-beta.1** · Minecraft 26.4.1 · Rama `feat/0.4.0` · 30 de diciembre de 2026

**Meta** · Reducir el tiempo del hilo de renderizado sin cambiar la imagen ni mezclar vistas. [Plan](PLAN.md) · [Cambios](CAMBIOS.md)

## La 0.4.0, cerrada

Jugada con dos jugadores a 4K, con el perfil y sin él. Los dos experimentos siguen apagados de fábrica y no se han jugado encendidos: el perfil del 30 de diciembre dice que
**no van a dar nada**, porque las partículas son un 0,3 % del fotograma y ordenar transparencias no aparece.

- [ ] **Decidir:** quitarlos o dejarlos apagados.

## Hasta aquí

Las tres primeras versiones están en GitHub. Desde la 0.4.0 las pruebas de geometría son opcionales. El envío a la GPU sigue en el hilo del juego.

- [x] 0.1.0 · Tiempo de CPU y fotograma, fases anidadas y vistas.
- [x] 0.2.0 · Reutilización de índices y recorridos de renderizadores.
- [x] 0.3.0 · Tareas con datos aislados, cola limitada y anulación cuando cambia el contexto.
- [x] 0.4.0 · Diagnóstico de fotogramas lentos. Partículas y transparencias, apagadas.
- [ ] 0.5.0 · [Objetos con texturas de 128x](PLAN.md#050--objetos). Es lo siguiente.

[Mediciones de las tres primeras versiones](MEDIDAS.md) · [Ajustes](AJUSTES.md) · [Compatibilidad](MODS.md)

## Decidido

- **Se juega con Sodium, Iris y Complementary Unbound.** Radiante queda aparcado, y con él lo pensado para acompañarlo. El orden nuevo está en el [plan](PLAN.md#versiones).
- **Las criaturas siguen animadas, con EMF.** Quitarlo da FPS, pero las deja con los ojos vacíos.
- **Cadencia sigue.** Entre criaturas, a 4K y con dos jugadores, van a 42 FPS y la gráfica está al 59 %: hay de dónde sacar.

## Pendiente

- [ ] **Medir los objetos en una casa y en una granja normales.** Decide si la 0.5.0 va la primera.
- [ ] Los [ajustes que no piden programar](PLAN.md#sin-versión--ajustes): sombras a 128 bloques, los de EMF y los de Java.
- [ ] Que las partidas de Cadencia usen [los mods principales](../../Couchcraft/docs/MODS.md#los-principales). Hoy usan los de contenido y Complementary Reimagined.
- [ ] Buscar la causa de los picos de 87 y 90 ms con `SLOWEST` y `gc.log`.
- [ ] Comparaciones largas en el salón, con cuatro jugadores y con OpenGL.
