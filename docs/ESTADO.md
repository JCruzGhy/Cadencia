# Estado de Cadencia

**0.3.0-beta.1** · Minecraft 26.4.1 · Rama `feat/0.3.0` · 30 de diciembre de 2026

**Meta** · Reducir el tiempo del hilo de renderizado sin cambiar la imagen ni mezclar vistas. [Plan](PLAN.md) · [Cambios](CAMBIOS.md)

## Hasta aquí

Las tres primeras versiones son locales y acumulativas. La 0.3.0 termina la fase 2. El trabajo enviado a otros hilos en esta entrega se limita al análisis de los tiempos. La geometría sigue en el hilo del juego.

- [x] 0.1.0 · Tiempo de CPU y fotograma, fases anidadas y vistas.
- [x] 0.2.0 · Reutilización de índices y recorridos de renderizadores.
- [x] 0.3.0 · Tareas con datos aislados, cola limitada y anulación cuando cambia el contexto.

[Mediciones de las tres versiones](MEDIDAS.md) · [Ajustes](AJUSTES.md) · [Compatibilidad](MODS.md)

## Pendiente

- [ ] Investigar los dos picos de 87 y 90 ms en la arena con reutilización. Las seis pasadas cortas no demuestran una mejora estable.
- [ ] Repetir las mediciones en mundos de juego representativos. Comparar durante cinco minutos por escena tras dos de calentamiento. Registrar pausas de Java, colas de terreno y uso de memoria.
- [ ] Comparaciones largas en el salón, cuatro jugadores, OpenGL y Radiante. Las fases 3 a 7 quedan fuera del alcance actual.
