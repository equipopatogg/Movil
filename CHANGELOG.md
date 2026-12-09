# Cambios de la app PactoGG (Android)

Versión semántica en `app/build.gradle.kts` (`appVersionName`); el `versionCode` lo pone CI. Cada versión publicada lleva una etiqueta `vX.Y.Z` en Git. Política completa en `docs/versiones.md`.

## Sin publicar
- Gestionar grupo no cargaba ("No pudimos comprobar el resultado"): el ranking de puntos llega como lista y la app esperaba `{"items"}`. Ahora acepta las dos formas, y si una lista complementaria falla la pantalla igual carga.
- Pasar liderazgo (MEM-07): botón "Pasar liderazgo" en Zona delicada para el líder; si el servidor responde `OWNER_CANNOT_LEAVE` al salir, se abre el selector de a quién dejarle el grupo en lugar del error.
- Miembros: "Desbloquear" solo aparece con quien bloqueaste (`GET /users/me/blocks`); con los demás sale "Bloquear".
- Grupos (MEM-07): el líder (quien creó el grupo) ya puede salir: "Salir del grupo" le pide a quién dejarle el liderazgo y sale en el mismo paso. En Miembros tiene "Pasar liderazgo" para dárselo a alguien sin salir.
- Retos (CON-10): el administrador ve "Eliminar reto" en cualquier estado, también en votación o en curso; si sigue activo se cancela y la fianza regresa.
- Tutorial (PL-15): onboarding tipo "coach mark" encima de la app. Oscurece Inicio, un círculo de luz se mueve de botón en botón y el texto explica para qué sirve cada uno; se avanza tocando la pantalla y "SALTAR" lo cierra.
- Jurado: en la versión de Play (con R8) votar mostraba "Revisa los datos: están incompletos..." y el voto no se enviaba, porque R8 quitaba la clase de la respuesta del voto que la app nunca leía. Ahora la app lee la respuesta y el voto funciona también en la versión de Play.
- Crear reto: "Revisar reto" dice exactamente qué falta (juego, condición, recompensa, fianza o fecha) y toma la fecha que se ve en pantalla. Antes, al usar una idea sin grupo o al cambiar de grupo, el borrador perdía la fecha aunque se siguiera viendo y salía el error genérico.
- Retos: el administrador del grupo puede eliminar un reto terminado (cumplido, tramposo, vencido o cancelado) desde Gestionar reto; desaparece del tablero, fama y tramposos sin cambiar puntos (backend CON-10).
- Cuentas: al cerrar sesión, eliminar la cuenta o vencer la sesión se olvida también la cuenta de Google elegida; "Continuar con Google" vuelve a mostrar el selector y ya se puede entrar con otra cuenta.
- Torneos: el cuadro se dibuja como bracket de verdad, con columnas por ronda y líneas que unen cada partida con la siguiente (la rama del ganador se resalta). "Iniciar torneo" se habilita con 2 grupos inscritos contando el del organizador (antes pedía 3); salir del torneo solo aparece al administrador de un grupo que no organiza; la partida reconoce tu lado aunque tengas elegido otro de tus grupos; el organizador ya no ve "Resolver" en partidas donde juega su grupo; motivo de cancelación legible; el organizador puede cancelar también con el torneo en curso; mensajes de error de torneos más claros.
- Torneos por equipos (backend 010-R5b): al crear se pide cuántos juegan por equipo (desde 1, uno contra uno) y se eligen los jugadores; para unirse se busca el torneo con el código, se elige con qué grupo y quiénes juegan. Una persona solo puede estar en un equipo por torneo (el error dice quién). El detalle muestra jugadores por equipo y la marca "Juegas"; la partida usa el grupo donde te eligieron.
- Pruebas nuevas: `GoogleSignOutStoreTest`, `BracketGeometryTest`, `TournamentTeamRulesTest` y `PlayApiTest.PL_04_teamSizeAndPlayersTravelWithCreateAndJoin`.
- Gestión completa (PL-16): la app usa 94 de 97 operaciones del backend (las 3 restantes son de infraestructura). Cuenta y seguridad (cambiar contraseña, avisos por tipo, aviso de privacidad, logros), administración del grupo (reglas, código, roles, expulsar, reportes, historial, salir y eliminar), editar/cancelar/repetir retos, reemplazar o borrar evidencias, guardar en la Fama, y editar/invitar/cancelar torneos con bracket completo.
- Pruebas nuevas: `ManageRulesTest`, `ManageApiTest`, `ManageSecurityTest`.
- Mensaje para contraseñas filtradas (`PASSWORD_COMPROMISED`).

## 1.1.0 — 2026-11-26
- ML en la app: al reportar el resultado de una partida, ML Kit lee el marcador de la captura en el teléfono (PL-14).
- IA generativa en la app: "Ideas con IA" en Explorar con Gemini (Firebase AI Logic); solo se envía el nombre del juego (PL-14).
- Tutorial de primer uso: explica para qué sirve cada botón; se vuelve a abrir desde Perfil · Cómo usar PactoGG (PL-15).
- Aviso de root en "Privacidad y seguridad".
- Matriz OWASP Mobile Top 10 y porcentaje de seguridad (`docs/seguridad/`).
- Crear reto: el rival ya no queda en "Todo el grupo" sin querer. Hay que elegir rival o tocar "Abrir a todo el grupo"; si no, "Revisar reto" lo pide (`ConnectedFlowTest.reviewRequiresChoosingRivalOrOpeningToWholeGroup`).

## 1.0.0 — 2026-11-19
- Fijación de certificados para la API y reglas Semgrep nuevas (logs sensibles, archivos públicos, TrustManager vacío, WebView con archivos).
- Pruebas de seguridad de todas las operaciones de juego y cuenta (`PlaySecurityTest`, `AccountSecurityTest`, `NetworkSecurityConfigTest`) e integración de las 62 llamadas a la API, 60 rutas distintas (`docs/pruebas/matriz-endpoints.md`).
- Pruebas instrumentadas sin sesión previa; versión 1.0.0 y entrega a Google Play preparada.

## 0.4.0 — 2026-11-18
- Reto por voz con IA (Groq), botón de Ranking, "Los Tramposos", correo verificado obligatorio, desbloquear, reportar evidencia y aviso de privacidad actualizado.

## 0.3.0 — 2026-11-16/17
- Push (FCM), recuperar contraseña, lectura sin conexión con Room, calendario y reloj, votación explicada, foto de perfil y atajos del inicio.

## 0.2.0 — 2026-11-14/15
- Rediseño según la maqueta: jurado, avisos, palabra y ranking, torneos, voz, Explorar, demo, Google, cuenta y seguridad.

## 0.1.0 — 2026-11-13
- Base SDD: registro, login, sesión, logout, grupos, retos, evidencias, perfil y torneos (19 operaciones con prueba unitaria, de integración y de seguridad).
