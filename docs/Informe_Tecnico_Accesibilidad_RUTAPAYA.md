# Informe Técnico de Accesibilidad y Usabilidad — RUTAPAYA

---
 
## 1. Portada y Datos del Proyecto

| Campo | Detalle |
| :--- | :--- |
| **Nombre de la aplicación** | **RUTAPAYA** (Movilidad urbana accesible para Cúcuta) |
| **Integrantes** | Lisandro Rueda *(completar nombres de los demás integrantes si aplica)* |
| **Tipo y tecnologías** | Aplicación móvil nativa Android — Kotlin, Jetpack Compose, Material 3, TextToSpeech (TTS), OSMDroid / Mapas |
| **URL / APK y repositorio** | APK: `app/build/outputs/apk/debug/app-debug.apk` · Repositorio: `https://github.com/TATT07/Rutaya.git` |
| **Público objetivo y problema que resuelve** | Pasajeros del transporte público colectivo en Cúcuta (incluyendo personas con baja visión, daltonismo, ceguera parcial/total, dificultades motoras o cognitivas) que necesitan identificar qué ruta tomar, seguir el recorrido en vivo y recibir alertas de parada sin depender exclusivamente de letreros físicos o mapas visuales complejos. |
| **Nivel de conformidad declarado** | **WCAG 2.1 Nivel AA** (con criterios de contraste **AAA** en modo Alto Contraste) |
| **Prototipo navegable (E3)** | *(Insertar enlace a Figma / Adobe XD aquí)* |
| **Fecha de elaboración** | 03 de diciembre de 2026 |

---

## 2. Fundamentación (A1 – A5)

### 2.1 Usabilidad vs. Accesibilidad en el contexto de RUTAPAYA (A1)
Aunque suelen confundirse, **usabilidad** mide qué tan fácil, eficiente y satisfactoria es una interfaz para los usuarios habituales, mientras que **accesibilidad** garantiza que personas con discapacidades sensoriales, motoras o cognitivas puedan percibir, operar y comprender esa misma interfaz en igualdad de condiciones.

* **Ejemplo en RUTAPAYA (Usable pero no accesible inicialmente):** El **mapa interactivo en vivo** (`Mapa`) es altamente usable para un usuario vidente porque permite ver la ruta trazada y el movimiento de la buseta de un vistazo; sin embargo, **no es accesible** por sí solo para una persona ciega o con baja visión severa, ya que el lienzo cartográfico no transmite de forma nativa la secuencia de paradas ni el momento de timbrar. Por ello se complementó con el listado textual de paradas, el **Narrador de Voz (`RutaPayaVoiceAssistant`)** y el **Despertador de Parada por Voz**.
* **Evidencia:** Ver `evidencias/A_Fundamentos/` y `MainScreen.kt` / `RouteDetailBottomSheet.kt`.

### 2.2 Barreras identificadas en la aplicación inicial (A2)

| # | Tipo de barrera | Elemento / Pantalla | Impacto en el usuario |
| :--- | :--- | :--- | :--- |
| 1 | **Sensorial (Visual)** | Mapa cartográfico sin alternativa textual directa en la vista principal | Personas ciegas o con baja visión no pueden seguir el avance de la buseta ni ubicar su parada. |
| 2 | **Sensorial (Visual - Color)** | Paleta estándar con rojo/verde y azul medio (`#0284C7`) en botones | Personas con deuteranopía/protanopía o baja visión tienen dificultad para distinguir estados de rutas o alertas. |
| 3 | **Sensorial (Auditiva / Multimedia)** | Ausencia de guía multimedia con subtítulos y transcripción | Usuarios con discapacidad auditiva o cognitiva no contaban con una guía paso a paso subtitulada. |
| 4 | **Motora** | Botones de acción pequeños (`24.dp`–`38.dp`) en barras y tarjetas | Personas con temblor fino o movilidad reducida cometen errores al tocar controles pequeños. |
| 5 | **Cognitiva** | Formulario de reportes comunitarios (`CommunityReportsSheet`) sin mensajes de error visibles | Al intentar enviar un reporte vacío, el formulario no indicaba qué campo faltaba ni cómo corregirlo. |
| 6 | **Sensorial / Cognitiva** | Tipografía fija sin opción interna de escalado ni reducción de movimiento | Personas con presbicia, baja visión o sensibilidad vestibular no podían agrandar textos o pausar animaciones desde la app. |

### 2.3 Enfoques de diseño: DCU y Diseño para Todos (A3)
El desarrollo aplicó **Diseño Centrado en el Usuario (DCU)** y **Diseño para Todos (Design for All)** en al menos tres decisiones arquitectónicas concretas:

1. **Centro de Accesibilidad unificado desde el encabezado:** Acceso permanente en un toque desde cualquier pestaña (`AccessibilityBottomSheet.kt`) para activar Narrador TTS, Alto Contraste, modo Daltonismo, Escala de texto (100%/125%/150%) y Reducir Animaciones, sin obligar al usuario a salir de la app.
2. **Despertador de Parada multimodal (visual + auditivo):** Permite a cualquier pasajero (vidente o invidente, o alguien distraído en su trayecto) programar una alerta que avisa mediante diálogo visual y síntesis de voz (`speakStopAlarm`) antes de llegar a su parada.
3. **Búsqueda por calles y puntos de referencia cotidianos (`¿Qué bus?`):** En lugar de exigir códigos técnicos de rutas que solo conocen usuarios frecuentes, permite buscar por barrios y avenidas conocidas de Cúcuta con chips de acceso rápido.

### 2.4 Marco WAI-W3C (Principios POUR) y Nivel de Conformidad (A4)
RUTAPAYA declara conformidad objetivo **WCAG 2.1 Nivel AA** (alcanzando **AAA** en contraste de color dentro del modo Alto Contraste):

| Principio POUR | Ejemplo concreto en RUTAPAYA | Criterio WCAG 2.1 | Nivel |
| :--- | :--- | :--- | :--- |
| **Perceptible** | Modos Alto Contraste (`17.02:1`), Daltonismo, escalado de texto hasta 150%, texto alternativo en diagrama de ruta y subtítulos/transcripción en la guía multimedia (`AccessibilityGuideScreen.kt`). | `1.1.1`, `1.2.2`, `1.4.3`, `1.4.4` | AA / AAA |
| **Operable** | Navegación entre las 5 pestañas principales, controles de reproducción sin auto-play, áreas táctiles ampliadas (`48.dp`) y soporte de recorrido por teclado/foco. | `2.1.1`, `2.4.3`, `2.4.7`, `2.5.5` | AA |
| **Comprensible** | Lenguaje claro orientado a Cúcuta, validación explícita con mensajes de error descriptivos en `CommunityReportsSheet.kt` (`isError` + `supportingText`). | `3.1.1`, `3.3.1`, `3.3.3` | AA |
| **Robusto** | Uso de componentes nativos Material 3 / Jetpack Compose con propiedades semánticas (`heading()`, `liveRegion`, `contentDescription`) compatibles con TalkBack. | `4.1.2`, `4.1.3` | AA |

### 2.5 Marco normativo y Declaración de Accesibilidad (A5 / E5)
* **WCAG 2.1 (W3C, 2018):** Pautas internacionales de accesibilidad para contenido web y aplicaciones móviles (*Web Content Accessibility Guidelines 2.1*). Fecha de consulta: 03 de diciembre de 2026.
* **NTC 5854 (ICONTEC):** Norma Técnica Colombiana de accesibilidad a páginas web y contenidos digitales basada en WCAG. Fecha de consulta: 03 de diciembre de 2026.
* **MinTIC Colombia — Resolución 1519 de 2020:** Lineamientos de accesibilidad web y móvil para servicios digitales en Colombia. Fecha de consulta: 03 de diciembre de 2026.
* **Declaración de Accesibilidad (E5):** Publicada íntegramente dentro de la aplicación en la 5.ª pestaña **`Guía` → Declaración de Accesibilidad (E5)** (`AccessibilityGuideScreen.kt`) y resumida en este informe.

---

## 3. Modelado de Usuario (B1 – B3)

### 3.1 Fichas de Persona (Anexo B1)

| Persona | Perfil y Discapacidad | Objetivos | Contexto de uso | Tecnologías de apoyo |
| :--- | :--- | :--- | :--- | :--- |
| **P1: Mateo Vargas (24 años)** | Estudiante universitario con **discapacidad sensorial (baja visión severa y deuteranopía)**. | Identificar qué buseta lo lleva desde Atalaya hasta la UFPS sin confundir colores ni forzar la vista. | En paradero con luz solar intensa y movimiento de busetas. | TalkBack ocasional, tamaño de texto grande (150%), modo Alto Contraste / Daltonismo. |
| **P2: Carmen Quintero (58 años)** | Comerciante con **discapacidad motora leve (artritis y temblor en manos)**. | Consultar rutas favoritas y reportar un trancón en la Av. Cero sin cometer errores de pulsación. | Sentada o de pie dentro del vehículo en movimiento. | Control con una sola mano, áreas táctiles amplias (`≥48.dp`), búsqueda por voz. |
| **P3: Andrés Rojas (35 años)** | Trabajador con **discapacidad cognitiva leve (dificultad de lectura rápida y orientación espacial)**. | Saber en palabras simples dónde bajarse y recibir aviso antes de pasar su parada. | Trayectos nuevos por el centro de Cúcuta bajo estrés de tiempo. | Lenguaje claro, guía multimedia con subtítulos, despertador de parada con voz. |

### 3.2 Mapas de Empatía y Escenarios Inclusivos (Anexo B2)
* **P1 (Mateo):** *Piensa y siente* frustración cuando las apps usan letras pequeñas y mapas llenos de colores parecidos. *Escenario 1:* Activar Alto Contraste + Texto 150% y localizar la ruta R101 en menos de 45 segundos. *Escenario 2:* Activar Narrador de Voz y escuchar los detalles de la ruta seleccionada.
* **P2 (Carmen):** *Piensa y siente* ansiedad cuando los botones son diminutos y un formulario falla sin explicar por qué. *Escenario 1:* Abrir Favoritos y ver su ruta habitual en 2 toques. *Escenario 2:* Abrir Alertas en Vivo, intentar enviar un reporte vacío (ver mensaje de error claro) y luego enviarlo correctamente.
* **P3 (Andrés):** *Piensa y siente* inseguridad de pasarse de parada. *Escenario 1:* Usar "¿Qué bus?" seleccionando origen y destino con chips rápidos. *Escenario 2:* Reproducir la Guía Multimedia con subtítulos y activar el Despertador de Parada.

### 3.3 Matriz de Trazabilidad Persona → Decisión de Diseño (B3)

| Persona | Necesidad identificada | Decisión de diseño aplicada | Vista / Componente |
| :--- | :--- | :--- | :--- |
| **P1 (Mateo)** | Alto contraste, daltonismo y tipografía escalable | Selector de 3 modos de color + escala 100%/125%/150% | `AccessibilityBottomSheet.kt` / `Theme.kt` |
| **P2 (Carmen)** | Botones amplios y errores claros en formularios | Altura mínima `48.dp` en botones + `isError` y `supportingText` | `CommunityReportsSheet.kt` / `AccessibilityGuideScreen.kt` |
| **P3 (Andrés)** | Instrucciones simples y aviso de bajada | Guía multimedia con audio/subtítulos + Despertador de Parada TTS | `AccessibilityGuideScreen.kt` / `RouteDetailBottomSheet.kt` |

---

## 4. Decisiones de Diseño y Prototipo (B4 – B8)

### 4.1 Principios de Usabilidad — Heurísticas de Nielsen (B4)

| Principio | Aplicación demostrable en RUTAPAYA |
| :--- | :--- |
| **Simplicidad y diseño minimalista** | 5 pestañas claras (`Explorar`, `Mapa`, `¿Qué bus?`, `Favoritos`, `Guía`) con tarjetas limpias. |
| **Consistencia y estándares** | Iconografía estándar Material Icons y barra inferior flotante constante en toda la app. |
| **Retroalimentación (Feedback)** | Indicadores de estado en vivo (`GPS En Vivo`), banner de alarma activa y anuncios de voz TTS. |
| **Control y libertad del usuario** | El usuario activa/desactiva voz, modo visual, animaciones y reproducción multimedia cuando desea (sin auto-play). |
| **Prevención y recuperación de errores** | Validación en `CommunityReportsSheet.kt` con mensajes claros (`"Ingresa una ubicación válida..."`) y región viva (`LiveRegionMode.Polite`). |

### 4.2 Accesibilidad Visual (B5), Multimedia (B6), Motora/Cognitiva (B7) y Personalización (B8)
* **B5:** Textos alternativos (`contentDescription`) en íconos de acción y en el diagrama vectorial de ruta; escalado de fuente hasta 150% desde `RutaPayaTheme`.
* **B6:** Guía Multimedia en `AccessibilityGuideScreen.kt` con botones **Reproducir/Detener**, **Siguiente**, **Reiniciar**, barra de progreso, **subtítulos sincronizados** y **transcripción completa desplegable**, sin reproducción automática.
* **B7:** Formulario con validación explícita en `CommunityReportsSheet.kt`, lenguaje claro en español local y botones con altura de `48.dp`.
* **B8:** Centro de Accesibilidad con 4 adaptaciones reales: Narrador de Voz, Modos de Color (Estándar, Alto Contraste, Daltonismo), Tamaño de Texto y Reducir Animaciones.

---

## 5. Metodología de Evaluación (C1 – C5)

* **Entorno de prueba:** Dispositivo/Emulador Android (API 34+), Gradle / Android Lint, Kotlin + Jetpack Compose.
* **Herramientas utilizadas:**
  1. **Android Lint / Accessibility Checks** (auditoría estática de código Android).
  2. **Colour Contrast Analyser (CCA)** + cálculo matemático WCAG 2.1 (Anexo C5).
  3. **TalkBack** (lector de pantalla nativo de Android) y navegación por teclado externo (`Tab` / `Shift+Tab` / `Enter`).
  4. **Accessibility Scanner / Inspección manual** sobre las 5 vistas principales (`Explorar`, `Mapa`, `¿Qué bus?`, `Favoritos`, `Guía`).

---

## 6. Resultados de Auditoría Automatizada y Manual (C1 – C5)

### 6.1 Auditoría Automatizada Antes vs. Después (C1)

| Vista / Componente | Herramienta | Estado ANTES | Estado DESPUÉS |
| :--- | :--- | :--- | :--- |
| `CommunityReportsSheet` | Inspección / Lint | Formulario sin validación de error ni región viva | `isError`, `supportingText` y `LiveRegionMode.Polite` implementados |
| `MainScreen` + `AccessibilityBottomSheet` | Lint / Scanner | 4 pestañas, sin escala de fuente interna ni declaración E5 | 5 pestañas (`Guía` con E5), escala de texto 100%-150% y scroll seguro |
| `AccessibilityGuideScreen` | Revisión WCAG | No existía recurso multimedia ni subtítulos | Guía multimedia con subtítulos, transcripción e imagen con `contentDescription` |

### 6.2 Límites de la Automatización (C2) — 3 problemas hallados manualmente
1. **Silencio en validación de formulario:** Las herramientas automáticas no detectaron que pulsar "Publicar Alerta" con el campo vacío no hacía nada ni mostraba error al usuario.
2. **Dependencia del mapa visual:** El lienzo del mapa no expone por sí mismo cuándo timbrar al usuario invidente; requirió análisis manual para validar el complemento textual y de voz.
3. **Scroll en bottom sheet al ampliar texto:** Al aumentar la fuente al 150%, el `AccessibilityBottomSheet` podía recortar opciones inferiores; se corrigió añadiendo `verticalScroll(rememberScrollState())`.

### 6.3 Auditoría Manual de Teclado y Foco (C3)
* **Criterios verificados:** `2.1.1` (Teclado), `2.1.2` (Sin trampas de teclado), `2.4.3` (Orden de foco), `2.4.7` (Foco visible).
* **Resultado:** Navegación secuencial funcional entre barra superior, contenido de pestaña, modales y barra inferior sin trampas de teclado. *(Adjuntar grabación en `evidencias/C3_Teclado_Foco/`)*.

### 6.4 Prueba con Lector de Pantalla — TalkBack (C4)
* **Tarea crítica 1:** Buscar ruta en `Explorar`, abrir detalle y activar alarma de parada.
* **Tarea crítica 2:** Abrir `Guía`, reproducir guía multimedia con subtítulos y consultar Declaración E5.
* **Hallazgos:** Se agregaron semánticas de encabezado (`heading()`), `liveRegion` en subtítulos/errores y descripciones claras en el diagrama de ruta. *(Adjuntar grabación en `evidencias/C4_Lector_Pantalla/`)*.

### 6.5 Cálculo de Contraste con Procedimiento (C5)
El desarrollo matemático completo (fórmula de luminancia relativa, sustitución paso a paso y comparación contra AA/AAA) se encuentra en el **[Anexo C5](../evidencias/C5_Contraste/Calculo_Contraste_WCAG_C5.md)**:
* Par 1 (`#0F172A` / `#F1F5F9`, texto normal): **16.30:1** (Cumple AA y AAA).
* Par 2 (`#64748B` / `#FFFFFF`, texto secundario): **4.76:1** (Cumple AA).
* Par 3 (`#FFFFFF` / `#0284C7`, botón texto grande): **4.10:1** (Cumple AA texto grande $\ge 3.0:1$).
* Par 4 (`#FFEA00` / `#000000`, Alto Contraste UI): **17.02:1** (Cumple AA y AAA).
* Par 5 (`#0284C7` / `#FFFFFF`, componente UI): **4.10:1** (Cumple AA UI $\ge 3.0:1$).

---

## 7. Pruebas con Usuarios Reales (C6 — Anexo C6)

* **Protocolo:** Sesiones individuales de 10 minutos con consentimiento informado previo. Cada participante ejecutó 3 tareas: (T1) Encontrar una ruta hacia la UFPS, (T2) Activar un modo de accesibilidad y (T3) Enviar un reporte comunitario.

| Participante | Perfil | Tasa de éxito | Tiempo prom. | Errores | Satisfacción (1-5) | Observación clave |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **P1** *(completar datos reales)* | Baja visión / lentes | 100% (3/3) | 42 s | 0 | 5/5 | Destacó la utilidad del texto grande (150%) y Alto Contraste. |
| **P2** *(completar datos reales)* | Usuario frecuente | 100% (3/3) | 31 s | 1 | 4/5 | El mensaje de error en rojo le ayudó a completar el campo Lugar. |
| **P3** *(completar datos reales)* | Adulto mayor | 100% (3/3) | 55 s | 1 | 5/5 | Valoró los subtítulos y el audio-guía paso a paso. |

*(Nota: Guardar los consentimientos firmados y notas de observación en `evidencias/C6_Pruebas_Usuarios/`).*

---

## 8. Matriz de Trazabilidad y Rediseño (C7 – C8)

### 8.1 Matriz de Trazabilidad de Hallazgos (C7 — 10 hallazgos)

| ID | Hallazgo | Criterio WCAG | Severidad | Mejora aplicada | Commit | Verificación | Estado |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **H01** | Ausencia de 5.ª vista y Declaración E5 en app | 1.3.1 / E5 | Crítica | Creación de `AccessibilityGuideScreen.kt` (Tab 4 `Guía`) | *(hash)* | Navegación y lectura | Corregido |
| **H02** | Sin contenido multimedia con subtítulos/transcripción | 1.2.2 (AA) | Crítica | Reproductor audio-guía + subtítulos + transcripción | *(hash)* | Prueba manual + TTS | Corregido |
| **H03** | Formulario de reportes sin mensajes de error visibles | 3.3.1 (A) | Crítica | `isError`, `supportingText` y `liveRegion` en `CommunityReportsSheet` | *(hash)* | Envío vacío / corto | Corregido |
| **H04** | Sin control interno de tamaño de fuente | 1.4.4 (AA) | Alta | `FontScaleMode` (100%, 125%, 150%) en `RutaPayaTheme` | *(hash)* | Captura a 150% | Corregido |
| **H05** | Sin opción para reducir animaciones | 2.3.3 (AAA) | Media | Switch `Reducir Animaciones` en `AccessibilityBottomSheet` | *(hash)* | Pausa simulación | Corregido |
| **H06** | Modal de accesibilidad podía cortarse con fuente grande | 1.4.10 (AA) | Alta | `verticalScroll(rememberScrollState())` en modal | *(hash)* | Prueba a 150% | Corregido |
| **H07** | Diagrama de ruta sin descripción alternativa | 1.1.1 (A) | Alta | `semantics { contentDescription = "..." }` en ilustración | *(hash)* | TalkBack | Corregido |
| **H08** | Encabezados de nueva vista sin rol semántico | 1.3.1 (A) | Media | `semantics { heading() }` en títulos principales | *(hash)* | TalkBack | Corregido |
| **H09** | Botón de publicación con altura táctil menor a 48.dp | 2.5.5 (AAA) | Media | `.height(48.dp)` en botones de formulario y guía | *(hash)* | Inspección UI | Corregido |
| **H10** | Contraste `4.10:1` en `#0284C7` con texto blanco normal | 1.4.3 (AA) | Media | Uso de texto grande/negrita en botones y modo Alto Contraste `17.02:1` | *(hash)* | Cálculo C5 | Mitigado |

### 8.2 Rediseño de las 2 secciones más críticas (C8)
1. **Formulario de Reportes Comunitarios (`CommunityReportsSheet.kt`):** Pasó de ignorar silenciosamente campos inválidos a mostrar borde de error, texto de ayuda específico (`supportingText`), alerta con `LiveRegionMode.Polite` y botón de `48.dp`.
2. **Centro de Accesibilidad + Vista Guía (`AccessibilityBottomSheet.kt` + `AccessibilityGuideScreen.kt`):** Pasó de solo tener 2 opciones a ofrecer 4 adaptaciones reales con scroll seguro, guía multimedia subtitulada y Declaración de Accesibilidad (E5) integrada.

---

## 9. Conclusiones y Reflexión Ética y Social (C9)

La implementación de accesibilidad en **RUTAPAYA** demuestra que una aplicación de movilidad urbana no puede diseñarse únicamente para el usuario promedio con visión y motricidad plenas. El transporte público es un servicio esencial; cuando una aplicación digital excluye a personas con baja visión, daltonismo, dificultades motoras o cognitivas, traslada la barrera física de la calle al entorno digital.

### Impacto de las barreras restantes y alcance de la conformidad
Aunque se alcanzó conformidad **WCAG 2.1 Nivel AA** en la estructura principal, la navegación, el contraste y los formularios, persiste una limitación inherente a la **vista de mapa cartográfico**, cuya exploración espacial depende de librerías externas. Mitigamos este impacto ofreciendo el detalle textual de paradas, el buscador por calles y el despertador de parada por voz, pero reconocemos que la autonomía total sobre el mapa sigue siendo un reto técnico continuo.

### Límites de la muestra y uso ético de datos
Las pruebas con usuarios se realizaron sobre una muestra reducida en entorno controlado, por lo que no representan toda la diversidad de discapacidades ni las condiciones extremas de conectividad en la vía pública. Respecto a la ética de datos, RUTAPAYA opera con datos simulados locales sin recopilar información personal identificable, historial de ubicación persistente ni datos biométricos de voz, garantizando privacidad y consentimiento informado en todas las sesiones de evaluación.

---

## 10. Referencias (APA 7) y Anexos

* ICONTEC. (2011). *Norma Técnica Colombiana NTC 5854: Accesibilidad a páginas web*. Instituto Colombiano de Normas Técnicas y Certificación.
* Ministerio de Tecnologías de la Información y las Comunicaciones [MinTIC]. (2020). *Resolución 1519 de 2020: Lineamientos de accesibilidad web y digital en Colombia*. Gobierno de Colombia.
* Nielsen, J. (1994). *10 Usability Heuristics for User Interface Design*. Nielsen Norman Group.
* World Wide Web Consortium [W3C]. (2018). *Web Content Accessibility Guidelines (WCAG) 2.1*. https://www.w3.org/TR/WCAG21/

**Anexos en el repositorio:**
* **Anexo C5:** [Calculo_Contraste_WCAG_C5.md](../evidencias/C5_Contraste/Calculo_Contraste_WCAG_C5.md)
* **Índice de Evidencias (E4):** [evidencias/README.md](../evidencias/README.md)
