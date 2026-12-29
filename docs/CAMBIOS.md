# Cambios de Cadencia

Qué se ha ido resolviendo en cada versión, cómo funciona y cómo se comprobó. Lo que falta está en [ESTADO.md](ESTADO.md).

## 0.1.0-beta.1 · Medición

| Mejora | Cómo funciona | Comprobación |
| --- | --- | --- |
| Tiempos por vista | Mide el fotograma y sus fases, con CPU del hilo y percentiles opcionales | Pruebas de percentiles, vistas, mixins y compatibilidad |
| Partida repetible | Usa la prueba de Couchcraft en un mundo nuevo de Cadencia | V01, dos jugadores a 4K con Vulkan, Iris, Complementary y contenido. Tres capturas revisadas |

V01 dio 92,2 FPS con criaturas, p95 de 14,55 ms y p99 de 17,92. En vuelo juntos y separados dio 176,4 y 196,6 FPS. En una ventana de 468 fotogramas, PREPARE ocupó 1,699 y 1,594 ms por vista. Una pasada con perfil activo. La partida mide y captura sin aserciones visuales.
