# Porcentaje de seguridad — PactoGG Android

Fecha: 2026-11-26. Versión: 1.1.0.

**Cómo se calcula:** % seguridad = controles que **cumplen** con evidencia automática ÷ controles aplicables × 100. Un control **parcial** cuenta como 0.5 y un **riesgo aceptado** cuenta como 0, aunque esté justificado. Los controles salen de los 8 grupos de [OWASP MASVS](https://mas.owasp.org/MASVS/) y cada uno se relaciona con el [OWASP Mobile Top 10](owasp-mobile-top10.md).

## Resultado

| Grupo MASVS | Controles | Cumple | Parcial | Riesgo aceptado |
|---|---|---|---|---|
| STORAGE | 5 | 5 | 0 | 0 |
| CRYPTO | 2 | 2 | 0 | 0 |
| AUTH | 4 | 4 | 0 | 0 |
| NETWORK | 3 | 3 | 0 | 0 |
| PLATFORM | 4 | 4 | 0 | 0 |
| CODE | 5 | 5 | 0 | 0 |
| RESILIENCE | 4 | 1 | 1 | 2 |
| PRIVACY | 4 | 4 | 0 | 0 |
| **Total** | **31** | **28** | **1** | **2** |

**% seguridad = (28 + 0.5) ÷ 31 = 91.9 %.** No se excluye resiliencia del denominador: que no haya dinero real no elimina estos riesgos.

**Alcance de vulnerabilidades:** no se identificaron vulnerabilidades críticas en el alcance revisado. Las compuertas de CI son controles automatizados; su aprobación no garantiza ausencia de vulnerabilidades. El resultado depende de reglas, bases de vulnerabilidades y fuentes examinadas en cada ejecución.

## Detalle de controles

| ID | Control | Evidencia | Estado |
|---|---|---|---|
| S1 | Sesión cifrada con AES-GCM y llave en Android Keystore | `EncryptedSessionStoreTest` | Cumple |
| S2 | `allowBackup=false` y reglas de extracción vacías | `AndroidManifest.xml` | Cumple |
| S3 | Copia sin conexión por cuenta, sin tokens ni escrituras, borrada al cerrar sesión | `OfflineCacheTest` | Cumple |
| S4 | Sin datos sensibles en logs | Semgrep `pactogg-no-log-sensitive` | Cumple |
| S5 | Bytes de fotos borrados de memoria después de subir o al salir | `ConnectedFlowTest.photoBytesAreErasedEvenWhenUploadFails` | Cumple |
| C1 | Solo primitivas de la plataforma | `EncryptedSessionStoreTest.corruptedOrMissingKeyDoesNotRestoreAnAccount` | Cumple |
| C2 | Sin llaves ni secretos en el APK (IA sin llave en la app) | Gitleaks, `FirebaseIdeaGenerator` | Cumple |
| A1 | Token corto y renovación rotativa serializada | `RefreshSessionSecurityTest` | Cumple |
| A2 | Logout revoca en el servidor y da de baja el push | `LogoutSecurityTest`, `DeviceApiTest` | Cumple |
| A3 | Sesión revocada o 401 borra la sesión y no repite escrituras | `PlaySecurityTest`, `AccountSecurityTest` | Cumple |
| A4 | Eliminar cuenta exige contraseña y confirmación | `PlayApiTest.PL_09_deleteAccountSendsConfirmationInDeleteBody` | Cumple |
| N1 | Solo HTTPS | `NetworkSecurityConfigTest` | Cumple |
| N2 | Certificados fijados para la API con expiración | `NetworkSecurityConfigTest` | Cumple |
| N3 | Sin `TrustManager`/`HostnameVerifier` permisivos | Semgrep (2 reglas), `ApiClientFactoryTest` | Cumple |
| P1 | Permisos mínimos y en tiempo de ejecución | `AndroidManifest.xml` | Cumple |
| P2 | Sin WebView ni puentes JavaScript | Semgrep `pactogg-no-javascript-interface`, `pactogg-no-webview-file-access` | Cumple |
| P3 | Deep links validan el token antes de la red | `PasswordRecoveryApiTest.PL_11_badEmailTokenOrShortPasswordNeverReachTheNetwork` | Cumple |
| P4 | Fotos por Photo Picker (sin permiso de almacenamiento ni cámara) | `MatchScreen.kt`, `ConnectedEvidence.kt` | Cumple |
| K1 | Validación de entradas antes de la red | `PlayRulesTest`, `InputRulesTest`, `*ValidationTest` | Cumple |
| K2 | SCA con Trivy y SBOM CycloneDX | `android-security.yml` | Cumple |
| K3 | SAST: Detekt, Lint (advertencias como error) y Semgrep | job `static-analysis` | Cumple |
| K4 | Dependencias con versión fija y Wrapper verificado | `libs.versions.toml`, job `integrity` | Cumple |
| K5 | IA: entrada mínima y salida filtrada | `IdeaPromptTest` | Cumple |
| R1 | R8 con ofuscación y reducción en release | `app/build.gradle.kts` | Cumple |
| R2 | Detección de root (aviso, no bloqueo) | `DeviceIntegrityTest` | Parcial |
| R3 | Play Integrity verificada en el servidor | — | Riesgo aceptado: sin dinero; reglas en el servidor |
| R4 | Antitampering / antidepuración | — | Riesgo aceptado: mismo motivo |
| V1 | Aviso de privacidad en la app y la landing (misma versión) | `AccessNavigationTest`, landing `tests/landing.test.js` | Cumple |
| V2 | Consentimiento explícito al registrarse | `AccessNavigationTest.registerDisplaysProvisionalPrivacyBeforeAnySubmission` | Cumple |
| V3 | Datos mínimos a terceros (Gemini solo recibe el juego; ML Kit en el teléfono) | `IdeaPromptTest`, `MlKitScoreReader` | Cumple |
| V4 | Eliminar cuenta y datos desde el perfil | `PlayApiTest.PL_09_deleteAccountSendsConfirmationInDeleteBody` | Cumple |

## DAST

La API que usa la app se prueba dinámicamente con OWASP ZAP después de cada despliegue del backend (job `zap-dast` del repositorio `backend`). El APK no tiene una prueba dinámica automática propia; la verificación en teléfono está en las pruebas instrumentadas (`connectedDebugAndroidTest`).

## Contraste de evidencia actual — 2026-12-03

La tabla anterior conserva la valoración del 26 de noviembre; no representa una nueva certificación ni un porcentaje de cobertura de pruebas. Se contrastó con el cierre de auditoría y los siguientes límites:

| Controles | Evidencia actual y alcance |
|---|---|
| S1–S5, C1, A1, A3, A4, N1–N3, P1–P4, K1, K5, V2–V3 | Código, pruebas del cliente y controles estáticos. El cierre local registra 414 JVM aprobadas; CI de SHA `95a1d68` registra 401 JVM y 23 instrumentadas. Son árboles y ejecuciones distintos. No prueban por sí solos el comportamiento del servidor. |
| C2, K2–K4 | CI `47030928376`: secretos, SAST y dependencias aprobados, además de análisis estático e integridad. No equivale a inspección exhaustiva de todos los secretos posibles del APK ni a pentest. |
| A2, V4 | Se comprueba el comportamiento del consumidor. Revocación efectiva de FCM y purga de datos en nube requieren evidencia del proveedor. No se atribuye esa verificación al test de la petición HTTP. |
| R1 | Optimización de release configurada. La configuración no acredita por sí sola la resistencia del binario de Play actual. |
| R2 | Detección local por indicadores de root y aviso; es evadible y sigue parcial. |
| R3 | No se acreditó validación Play Integrity del lado servidor. Sigue sin puntuación adicional. |
| R4 | La inspección previa verificó firma del APK instalado por Play y rechazo criptográfico de una copia alterada. Prueba integridad de firma de Android, no un detector propio de manipulación o depuración. Sigue sin puntuación adicional. |
| V1 | La landing pertenece a otro repositorio/entorno. No se revalidó aquí su equivalencia con el aviso incluido en el candidato actual. |

**Resultado:** se conserva **91,9 % como valoración histórica**; no se presenta como reevaluación completa del candidato actual. No hay fundamento para elevarlo con la sola firma de Play o con un mayor número de tests. Tampoco se ocultan los límites nuevos: antes de emitir un porcentaje actualizado hay que reevaluar los 31 controles con evidencia comparable, incluida la parte del servidor y la privacidad externa.

La descripción de DAST de la sección anterior es una referencia al proceso backend documentado; en esta revisión móvil no se verificó una ejecución ZAP desplegada por cada despliegue.
