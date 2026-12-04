# Carpeta de Evidencias (Entregable E4) — RUTAPAYA

Esta carpeta organiza todas las evidencias verificables por código de ítem de la **Lista de Chequeo de Aplicabilidad y Documentación**.
s

## Estructura de carpetas

- `A_Fundamentos/`
  - Capturas de elementos citados en **A1** (usabilidad vs. accesibilidad) y vista de la Declaración de Accesibilidad **E5 / A5** dentro de la app.
- `B_Diseno/`
  - **B5_zoom_150_200.png**: Captura de la aplicación con escala de texto aumentada (150% / 200%).
  - **B6_multimedia_subtitulos.png**: Captura de la pestaña **Guía** mostrando el reproductor de audio-guía con subtítulos sincronizados y transcripción.
  - **B7_validacion_errores.png**: Captura del formulario de reportes mostrando los mensajes de error accesibles (`isError` + `supportingText`).
  - **B8_personalizacion.png**: Captura del **Centro de Accesibilidad** (Alto Contraste, Daltonismo, Tamaño de texto, Reducir animaciones).
- `C1_Auditoria_Automatizada/`
  - Reportes exportados de herramientas automatizadas (Android Lint / Accessibility Scanner / Lighthouse o WAVE sobre la vista web/documentación) con fecha y URL/paquete, en estado **antes** y **después**.
- `C3_Teclado_Foco/`
  - **C3_teclado_foco.mp4**: Grabación corta recorriendo la app con teclado externo / Tab / Shift+Tab / Enter / Esc verificando foco visible y orden lógico.
- `C4_Lector_Pantalla/`
  - **C4_talkback_tareas.mp4** (o transcripción): Grabación de 2 tareas críticas recorridas con **TalkBack** activado en Android.
- `C5_Contraste/`
  - [Calculo_Contraste_WCAG_C5.md](./C5_Contraste/Calculo_Contraste_WCAG_C5.md): Anexo C5 con la fórmula de luminancia relativa, sustitución paso a paso de 5 pares de colores reales de `Theme.kt` y comparación contra umbrales AA/AAA.
  - **C5_cca_captura.png**: Captura de pantalla del **Colour Contrast Analyser (CCA)** validando los pares medidos.
- `C6_Pruebas_Usuarios/`
  - Protocolo, consentimientos informados firmados y tabla de resultados de las pruebas con mínimo 3 participantes reales.
- `C8_Antes_Despues/`
  - Capturas comparativas **antes / después** de las 2 secciones más críticas rediseñadas y enlaces a los commits correspondientes.

## Capturas base ya existentes en el repositorio raíz

- `../captura_emulador.png`
- `../current_map.png`
- `../current_screen_clean.png`
- `../screen_final_map.png`
