# Plan de Sprints Restantes — TuluApp

> Documento de referencia para el equipo y para Claude Code. Consúltalo antes de empezar cualquier tarea para saber **qué te toca, en qué sprint, en qué branch y qué significa "terminado"**.
>
> Complementa `PLAN_APP_MOVIL_TULUA.md` (plan técnico) y reemplaza `PLAN_EQUIPO_SPRINTS.md` en lo referente a sprints. El Sprint 1 ya está completado.

---

## 0. Estado del proyecto

| Sprint | Semanas | Estado | Objetivo |
|---|---|---|---|
| Sprint 1 — Fundaciones + Capa de datos | 1–2 | ✅ Completado | Modelos, Room, mocks, DTOs, osmdroid, componentes UI |
| **Sprint 2 — Acceso, Dashboard, Mapa y Censo base** | 3–4 | ⏳ Pendiente | Login funcional, dashboard completo, mapa con filtros, censo listable |
| **Sprint 3 — Eventos, Solicitudes, Reportes y Entrega** | 5–6 | ⏳ Pendiente | Calendario, asignaciones, solicitudes, reportes, APK v1.0 |

**Entrega final:** fin de Sprint 3 (semana 6).

### Verificación previa al Sprint 2
Antes de empezar, confirmar que el Sprint 1 cumple la Definición de "Hecho" (sección 7):
- [ ] Existen tests unitarios de mappers y de los repositorios mock.
- [ ] Existen `@Preview` en los componentes de `core/designsystem/components/`.
- [ ] CI pasa (build `mockDebug` + lint + tests).

---

## 1. Equipo

| # | Integrante | GitHub |
|---|---|---|
| 1 | Juan Manuel Pérez | _@username_ |
| 2 | Michael Pérez | _@username_ |
| 3 | Nicolás Restrepo | _@username_ |
| 4 | Juan Vargas | _@username_ |
| 5 | Santiago Sánchez | _@username_ |
| 6 | Julián | _@username_ |
| 7 | Daniel | _@username_ |

---

## 2. Sprint 2 — Acceso, Dashboard, Mapa y Censo base (Semanas 3–4)

> **Objetivo:** El usuario inicia sesión, ve el Dashboard con datos del mock, usa el mapa con filtros y lista/crea censos.

| Integrante | Tarea | Branch | Carga |
|---|---|---|---|
| Juan Manuel | Recuperar contraseña (solicitar email → confirmación) + Splash con escudo de Tuluá y animación sutil | `feat/recover-splash` | 1 |
| Juan Manuel | Mapa — Pines por tipo (formal=verde, informal=ámbar, feria=ícono distinto), clustering al alejar zoom, polígonos por sector con colores semitransparentes, centrado en Parque Boyacá | `feat/map-pins-clusters` | 3 |
| Michael | Login: campos email/cédula + contraseña, selector de rol compacto, validaciones, mostrar/ocultar contraseña, ViewModel con Loading/Error/Success | `feat/login` | 2 |
| Michael | Censo — Lista con búsqueda (cédula, nombre, radicado), chips Todos/Formales/Informales, hoja de filtros avanzados con contador, paginación infinita | `feat/census-list` | 2 |
| Nicolás | Dashboard — Indicadores en cuadrícula 2×2 (`StatCard`): total censados (+delta), formales vs informales (`ProgressBarSegmented`), ocupación hoy, solicitudes pendientes (toque → Trámites) + próximos eventos (máx. 3) | `feat/dashboard-indicators` | 2 |
| Nicolás | Censo — Detalle de módulo/comerciante con secciones colapsables (Datos generales, Ubicación con mini mapa, Permisos, Documentos, Sanciones) y foto con visor ampliable | `feat/module-detail` | 2 |
| Juan Vargas | Sesión: `AuthInterceptor` (JWT), lógica de refresh token, redirección a Login en 401. Reutiliza `SessionManager` (DataStore) ya creado en Sprint 1 | `feat/auth-session` | 2 |
| Juan Vargas | Censo — Wizard "Nuevo censo" en 5 pasos con `HorizontalPager`: (1) Titular, (2) Módulo y categoría, (3) Ubicación GPS + mapa, (4) Foto con CameraX, (5) Resumen y confirmar. Borrador en Room si no hay red | `feat/new-census-wizard` | 3 |
| Santiago | Dashboard — Gráfico de barras horizontales de módulos por sector con Vico, color por nivel de saturación, toque en barra → detalle del sector, pull-to-refresh | `feat/dashboard-charts` | 2 |
| Santiago | Mapa — Bottom sheet al tocar un pin: colapsado (miniatura, titular, ubicación) y expandido (espacio, vigencia, botones Inspeccionar/Reportar), navega al detalle | `feat/map-detail-sheet` | 2 |
| Julián | Dashboard — Banner descartable de pico de ocupación (1 línea) + estados Loading (skeletons), Error y Empty en toda la pantalla | `feat/dashboard-states` | 1 |
| Julián | Mapa — Barra de búsqueda arriba, chips de filtro rápido (tipo, estado), hoja de filtros avanzada (sector, categoría, estado). Filtros actualizan pines sin recargar. Botones de zoom y "mi ubicación" con rationale de permisos | `feat/map-filters` | 2 |
| Daniel | Navegación: Splash → Login → Home (bottom nav) → Logout → Login, protección de rutas, transiciones animadas | `feat/auth-navigation` | 2 |
| Daniel | Censo — Botón exportar CSV en top bar (menú ⋮), genera archivo y abre share sheet. Sincronización de borradores al recuperar conexión | `feat/census-export-sync` | 2 |

### Criterios de aceptación — Sprint 2
- [ ] Flujo Login → Dashboard → Logout → Login funciona sin errores.
- [ ] Token expirado redirige automáticamente al Login.
- [ ] Dashboard muestra 4 indicadores + gráfico de sectores + próximos eventos (máx. 3).
- [ ] Dashboard cabe en ~1.5 pantallas de scroll.
- [ ] Pull-to-refresh actualiza datos; skeletons visibles durante la carga.
- [ ] Filtros del mapa actualizan pines sin recargar el mapa.
- [ ] Desde un pin se navega al detalle completo del módulo.
- [ ] Búsqueda del censo encuentra por cédula, nombre y radicado.
- [ ] Wizard captura foto (CameraX) y coordenadas (GPS).
- [ ] Exportar CSV genera archivo y abre share sheet.

---

## 3. Sprint 3 — Eventos, Solicitudes, Reportes y Entrega (Semanas 5–6)

> **Objetivo:** Calendario de eventos con asignación de espacios, bandeja de solicitudes con aprobación/rechazo, reportes con gráficos y PDF, y APK v1.0 entregable.

| Integrante | Tarea | Branch | Carga |
|---|---|---|---|
| Juan Manuel | Asignación temporal: desde un evento, seleccionar zona en mapa, rango de fechas (DateRangePicker M3), validación de cruces (`validate-overlap`) con mensaje claro, resumen antes de confirmar | `feat/space-assignment` | 3 |
| Juan Manuel | Reportes — 4 gráficos con Vico: módulos por sector (barras), formales vs informales en el tiempo (líneas), ocupación de eventos (dona/barras), solicitudes por estado (dona). Interactivos y sensibles a filtros | `feat/report-charts` | 3 |
| Michael | Solicitudes — Lista con tabs Pendientes/Aprobadas/Rechazadas con contadores, búsqueda por radicado/cédula/nombre, badge de tiempo restante (ámbar < 3 días, rojo < 48 h) | `feat/requests-list` | 2 |
| Michael | PDF nativo con `PdfDocument`: encabezado (escudo + título + periodo), gráficos como bitmap, tablas de datos. Integración con share sheet | `feat/pdf-export` | 2 |
| Nicolás | Eventos — `EventCard` compacta (nombre, fechas, ubicación, barra de ocupación, 1 botón principal + menú ⋮) y lista como bottom sheet arrastrable debajo del calendario, con filtro Todos/En curso/Programadas/Finalizadas | `feat/events-list-sheet` | 2 |
| Nicolás | Accesibilidad en TODAS las pantallas: `contentDescription`, touch targets ≥ 48dp, contraste AA, soporte de escalado de fuente | `feat/accessibility` | 3 |
| Juan Vargas | Eventos — Calendario mensual custom: celdas de 52–56dp, ancho completo, eventos dentro de la celda (barra o punto con inicial), navegación por mes con deslizamiento, día actual resaltado, leyenda de 1 línea. Tocar un día filtra la lista | `feat/events-calendar` | 3 |
| Juan Vargas | Tests UI con Compose Testing (mínimo 8): Login → Dashboard, filtrar censo → detalle, aprobar solicitud, navegar calendario → evento | `feat/ui-tests` | 2 |
| Santiago | Solicitudes — Detalle (resumen, adjuntos, ubicación, concepto) + Aprobar (con confirmación) y Rechazar (motivo obligatorio, mín. 10 caracteres) con estados optimistas y reversión si falla | `feat/request-actions` | 2 |
| Santiago | Reportes — Pantalla con filtros (rango de fechas con atajos mes/trimestre/año + selector de sector) y exportar CSV. Los filtros actualizan los gráficos | `feat/reports-screen` | 2 |
| Julián | Eventos — Formulario crear/editar: nombre, fechas (DateRangePicker), ubicación (selector en mapa), organizador, comuna, total de puestos. Validaciones y guardado | `feat/create-event` | 2 |
| Julián | Revisión transversal: estados vacíos, errores de red y modo offline (banner "Sin conexión") en TODAS las pantallas, reintentos con botón | `feat/offline-states` | 3 |
| Daniel | Asignación de puestos — Disponibilidad por zona/fechas (grilla libres/ocupados), asignar comerciante (buscar → elegir), desasignar. Actualiza contador de ocupación del evento | `feat/assignment-spots` | 2 |
| Daniel | Documentación final: README completo (setup, arquitectura, screenshots), guía mock → prod (BASE_URL), ícono adaptativo con escudo de Tuluá, APK firmado release v1.0 | `feat/docs-release` | 2 |

### Criterios de aceptación — Sprint 3 (entrega final)
- [ ] Calendario ocupa ~45–50% del alto visible con eventos dentro de las celdas.
- [ ] Cambiar de mes y tocar un día filtra la lista de eventos.
- [ ] No se puede confirmar una asignación con cruces temporales.
- [ ] Aprobar/rechazar una solicitud mueve la tarjeta de tab y actualiza el contador del Dashboard.
- [ ] Rechazo requiere motivo de mínimo 10 caracteres.
- [ ] Los filtros de reportes cambian los gráficos.
- [ ] PDF y CSV se generan correctamente y se pueden abrir/compartir.
- [ ] Todas las pantallas tienen `contentDescription` y touch targets ≥ 48dp.
- [ ] 8+ tests UI pasan en CI.
- [ ] Ninguna pantalla queda en blanco (siempre hay loading, empty, error u offline).
- [ ] APK firmado release compila y funciona en dispositivo real.
- [ ] README tiene instrucciones claras para clonar y ejecutar.

---

## 4. Carga total por integrante

| Integrante | Sprint 1 | Sprint 2 | Sprint 3 | Total restante |
|---|---|---|---|---|
| Juan Manuel | ✅ osmdroid | 4 | 6 | **10** |
| Michael | ✅ Modelos + interfaces | 4 | 4 | **8** |
| Nicolás | ✅ DTOs + mappers | 4 | 5 | **9** |
| Juan Vargas | ✅ Room + DataStore | 5 | 5 | **10** |
| Santiago | ✅ Mocks de módulos | 4 | 4 | **8** |
| Julián | ✅ Mocks de eventos | 3 | 5 | **8** |
| Daniel | ✅ Componentes UI | 4 | 4 | **8** |

*Escala de carga: 1 = pequeña, 2 = media, 3 = grande.*

---

## 5. Dependencias entre tareas

```
Sprint 2
  Login (Michael) ──────────────→ Navegación (Daniel)
  Auth sesión (Juan Vargas) ────→ Login (Michael), Recuperar (Juan Manuel)
  Pines del mapa (Juan Manuel) ─→ Bottom sheet (Santiago), Filtros (Julián)
  Censo lista (Michael) ────────→ Detalle módulo (Nicolás), CSV (Daniel)
  Wizard censo (Juan Vargas) ───→ Sync de borradores (Daniel)

Sprint 3
  Eventos cards (Nicolás) ──────→ Calendario (Juan Vargas), Asignación puestos (Daniel)
  Calendario (Juan Vargas) ─────→ Asignación temporal (Juan Manuel)
  Solicitudes lista (Michael) ──→ Acciones de solicitud (Santiago)
  Reportes pantalla (Santiago) ─→ Gráficos de reportes (Juan Manuel)
  Todas las pantallas ──────────→ Accesibilidad (Nicolás), Offline (Julián), Tests UI (Juan Vargas)
```

**Regla:** si tu tarea depende de otra que aún no está mergeada en `develop`, avisa en el grupo y trabaja con el mock hasta que llegue.

---

## 6. Reglas de trabajo (Git y revisiones)

### Ramas
```
main
  └─ develop                 ← integración continua
       ├─ feat/<nombre-tarea>   ← una rama por tarea, desde develop
```
- Crear la rama desde `develop` actualizado: `git pull origin develop` al inicio de cada sesión.
- Nombre de la rama: exactamente el de la columna **Branch** de este documento.

### Reglas
1. **Nunca hacer push directo a `main` ni a `develop`.** Todo entra por Pull Request.
2. Cada PR requiere **al menos 1 review** de otro integrante.
3. Commits con prefijo: `feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `chore:`.
4. Resolver conflictos **en la rama feature**, no en `develop`.
5. PRs pequeños y frecuentes: máximo 1 PR por tarea asignada.
6. Mergear a `develop` al menos 2 veces por sprint.

### Revisores (rotar por sprint)
Cada integrante revisa el PR de un compañero distinto cada sprint. Propuesta para Sprint 2:
- Juan Manuel ↔ Juan Vargas
- Michael ↔ Nicolás
- Santiago ↔ Julián
- Daniel ↔ Michael

Propuesta para Sprint 3: cambiar de pareja para que todos revisen módulos distintos al suyo.

---

## 7. Definición de "Hecho" (Definition of Done)

Una tarea está terminada cuando:
1. El código compila sin errores ni warnings en CI.
2. Tiene al menos 1 test unitario (ViewModels, repositorios, mappers).
3. Las pantallas tienen `@Preview` en modo claro.
4. El PR fue revisado y aprobado por al menos 1 compañero.
5. Se mergeó a `develop` sin conflictos.
6. Cumple el checklist del profesor (sección 8).

---

## 8. Checklist del profesor (revisar al final de CADA tarea)

- [ ] Ninguna tarjeta muestra más de 3 datos principales.
- [ ] No hay textos descriptivos largos ni subtítulos redundantes.
- [ ] Tipografía y paddings usan la escala compacta (Body 14sp, paddings 12dp, separación 8dp).
- [ ] Imágenes grandes reemplazadas por miniaturas en listas (56–64dp).
- [ ] Acciones secundarias en menú ⋮ o bottom sheet, no como botones grandes.
- [ ] Calendario de Eventos ocupa ~45–50% del alto visible.
- [ ] Barra inferior sin textos cortados (Inicio, Mapa, Censo, Eventos, Trámites con 11sp).
- [ ] Chips con scroll horizontal sin cortes.

---

## 9. Riesgos y recorte de alcance

Con 2 sprints, la carga por sprint se duplica. Si el equipo se atrasa, recortar **en este orden** (de primero a último):

1. **Excel en reportes:** dejar solo CSV.
2. **Accesibilidad:** cambiar la auditoría completa por un checklist de lo crítico (contentDescription y touch targets).
3. **Tests UI:** bajar de 8 a 4 flujos críticos (Login → Dashboard, aprobar solicitud, filtrar censo, navegar calendario).
4. **Offline:** cubrir el banner y los estados de error en pantallas principales; dejar las secundarias para después.

**No se recortan:** login, calendario, asignación temporal, aprobar/rechazar solicitudes, APK firmado v1.0.

| Riesgo | Mitigación |
|---|---|
| Un integrante se atrasa | Buffer de 2–3 días por sprint; otro integrante puede ayudar en la misma rama. |
| Conflictos de merge | PRs pequeños; cada quien trabaja en módulos distintos. |
| Backend web nunca se despliega | La app funciona 100% con mocks. El cambio mock → prod es solo el flavor. |
| Cámara o GPS fallan en emulador | Cámara virtual del emulador; ubicación simulada en los ajustes del emulador. |

---

## 10. Instrucciones para Claude Code

Cuando alguien pida trabajar en una tarea:
1. Identifica al integrante y la tarea en las secciones 2 o 3 de este documento.
2. Crea o cambia a la rama indicada en la columna **Branch**, partiendo de `develop` actualizado.
3. Implementa solo el alcance de esa tarea. No modifiques otras tareas salvo que sea necesario para compilar.
4. Verifica los criterios de aceptación del sprint que correspondan a la tarea y la Definición de "Hecho" (sección 7).
5. Aplica el checklist del profesor (sección 8) antes de dar la tarea por terminada.
6. Usa commits con prefijo (`feat:`, `fix:`, etc.) y abre un PR hacia `develop`.
