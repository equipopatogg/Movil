# Entrega en Google Play

| Dato | Valor |
|---|---|
| Paquete | `com.pactogg.app` |
| Ficha | https://play.google.com/store/apps/details?id=com.pactogg.app |
| Responsable | Diego Salinas (cuenta de desarrollador del equipo) |
| Estado | Prueba cerrada con testers (subida el 12-nov-2026). Google pide 12 testers durante 14 días seguidos antes de abrir producción |
| Firma | Firma de la app administrada por Google Play; el equipo sube con su llave de subida |
| Versión | `versionName` 1.1.0; `versionCode` = número de ejecución de CI + 100 (`docs/versiones.md`) |
| Aviso de privacidad | https://black-river-065cb1710.6.azurestaticapps.net/privacidad |
| Eliminar cuenta (formulario de Play) | https://black-river-065cb1710.6.azurestaticapps.net/privacidad#eliminar-cuenta |

## Cómo se instala para la evaluación

1. El docente entra con su cuenta de Google a la liga de prueba que comparte el equipo (o se agrega a la lista de testers).
2. Descarga PactoGG desde la ficha de Google Play.

## Entrega continua desde GitHub (requisito 16)

El workflow ya está en `.github/workflows/android-release.yml`; no requiere copiarse desde la guía histórica. Al publicar una etiqueta `v*` corre pruebas, Lint y Detekt, firma el AAB y lo sube a la pista interna con `scripts/play-upload.py`. Secretos: `PACTOGG_UPLOAD_KEYSTORE_BASE64`, `PACTOGG_UPLOAD_STORE_PASSWORD`, `PACTOGG_UPLOAD_KEY_ALIAS`, `PACTOGG_UPLOAD_KEY_PASSWORD`, `PLAY_SERVICE_ACCOUNT_JSON` y `GOOGLE_SERVICES_JSON_BASE64` (el `google-services.json` de Firebase en base64; el workflow lo escribe antes de compilar, valida que sea de `com.pactogg.app` y lo borra al terminar).

## Contraste de distribución — 2026-12-03

- La inspección previa del teléfono acreditó paquete `com.pactogg.app`, instalador `com.android.vending`, versión **0.1.1 (3)** y APK no depurable con firma válida. Es evidencia de instalación desde Play de esa versión; no de todas las versiones posteriores.
- La versión **1.1.0** de la tabla inicial corresponde a la declaración de fuentes, no a una versión confirmada en la pista de Play. No se ha relacionado el APK instalado con SHA `95a1d68` ni con los cambios locales posteriores.
- La consulta de GitHub no encontró ejecuciones de `android-release.yml`, etiquetas ni releases. Esto limita la evidencia de publicación mediante ese workflow; no contradice una subida manual a Play.
- CI `47030928376` aprobó el candidato de SHA `95a1d68`. Su job de paquete entrega un APK debug, sin despliegue: no acredita publicación de AAB.
- El workflow de CD contempla firma y subida condicionales a secretos disponibles. Su configuración no prueba que se hayan ejecutado ni que la versión distribuida incluya este candidato.
- Para cerrar la correspondencia basta obtener de Play Console versión/código, pista y publicación del AAB que incorpora el commit presentado, y contrastarlos con la app instalada. No se publica una nueva versión por esta revisión.

El PR #23 fue fusionado externamente el `2026-12-03T07:12:24Z`. No se hizo pull, merge ni publicación desde esta revisión; el árbol local conserva sus cambios pendientes.
