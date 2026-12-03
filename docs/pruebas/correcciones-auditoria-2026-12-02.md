# Verificación local de correcciones — 2026-12-02

## Resumen de pruebas: qué comprueba cada conjunto — 2026-12-03

**Las 23 pruebas del teléfono no son el total del proyecto.** Las pruebas de lógica, contratos HTTP y seguridad del consumidor se ejecutan también en JVM. El desglose siguiente clasifica los XML de la última ejecución JVM completa mediante `category_classes` de `operaciones.json` (145 + 143 + 126 = 414); no afirma tres nuevas ejecuciones independientes por categoría.

| Conjunto | Qué comprueba | Ejecutadas | Aprobadas | Fallidas / errores / omitidas |
|---|---|---:|---:|---|
| Unitarias JVM | Reglas, validación de entradas, mapeos y estado de presentación; incluye 6 casos ManageViewModelTest y 7 PhotoSelectionTest | 145 | 145 | 0 / 0 / 0 |
| Integración JVM | Consumidor HTTP con servidor simulado: métodos, rutas, headers, cuerpos y respuestas; no equivale a ejecutar todo contra backend real | 143 | 143 | 0 / 0 / 0 |
| Seguridad JVM | Restricciones de sesión, autorización del cliente, validaciones y regresiones de seguridad; no sustituye pruebas del servidor ni pentest | 126 | 126 | 0 / 0 / 0 |
| **Subtotal JVM local** | **Una ejecución completa, clasificada sin duplicar casos** | **414** | **414** | **0 / 0 / 0** |
| Instrumentadas en teléfono físico SM-A346M-16 | Room, sesión cifrada/Keystore, navegación, recreación, controles Android y OCR con imagen sintética local | 23 | 23 | 0 / 0 / 0 |
| **Total de ambos conjuntos registrados** | **414 JVM + 23 instrumentadas físicas** | **437** | **437** | **0 / 0 / 0** |

Fuentes: `app/build/test-results/testDebugUnitTest/TEST-*.xml`, `docs/pruebas/operaciones.json` y `app/build/outputs/androidTest-results/connected/debug/TEST-SM-A346M - 16-_app-.xml` (32,813 segundos de duración física).

La suma reúne dos ejecuciones diferentes: JVM local posterior y teléfono físico anterior, cada una válida para el candidato que probó. **No acredita que las 437 se ejecutaran sobre un mismo APK/commit final ni contra servicios reales.** No se suman otra vez las 401 JVM del CI anterior, las repeticiones del job de cobertura ni las 23 del emulador, porque repetirían conjuntos ya representados. Los conteos no son porcentaje de cobertura ni número de endpoints. La matriz registra 94 operaciones únicas con vínculos de integración y seguridad; no hay correspondencia uno a uno entre endpoint y caso de prueba.

## Rama, commit y cambios locales

- **Rama:** `fix/correcciones-auditoria` (remoto `origin/fix/correcciones-auditoria`, PR #23).
- **Commit base:** `95a1d68ca811f57460797d4e2ff1ea7760f710b3` (ajuste de matriz CI posterior a la base `5cab86a`, merge del PR #21).
- **Cambios locales (sin commit ni push):**
  - Modificado: `docs/pruebas/correcciones-auditoria-2026-12-02.md` (este reporte).
  - Nuevo: `docs/pruebas/inventario-agentes-skills-mcp.md`.
  - Nuevo: `app/src/test/java/com/pactogg/app/feature/manage/ManageViewModelTest.kt` (6 pruebas: 4 ejercitan ManageViewModel y 2 comprueban auxiliares ManageSection/ManageRules).
  - Nuevo: `app/src/test/java/com/pactogg/app/feature/connected/data/PhotoSelectionTest.kt` (7 pruebas JVM de validación de fotos; no ejercitan Photo Picker).

## CI real del SHA revisado (PR #23)

La ejecución remota asociada al SHA `95a1d68ca811f57460797d4e2ff1ea7760f710b3` es el run **47030928376** (evento `pull_request`, estado `completed`, conclusión `success`). Todos sus 13 jobs fueron `SUCCESS`:

| Job | Conclusión | Enlace |
|---|---|---|
| Wrapper and SDD test policy | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143995302473 |
| Android Lint and Detekt | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143995443854 |
| Secret detection / gitleaks | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143995443967 |
| Semgrep SAST / semgrep | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143995444022 |
| SCA and SBOM / trivy | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143995443895 |
| unit tests | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143996794015 |
| integration tests | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143996794535 |
| security tests | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143996794047 |
| Measured JVM coverage | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143996793896 |
| Build Android candidate | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143997955364 |
| Android device tests (Room, Keystore, access) | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143999212482 |
| Android PR quality gate | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143999880740 |
| Validated debug APK (no deployment) | SUCCESS | https://github.com/equipopatogg/Movil/actions/runs/47030928376/job/143999953043 |

Ejecución previa en el SHA `1bd8c36` (run **47029351085**): conclusión `failure` (unit tests falló, `OcrLifetimeTest` faltaba en la matriz). Corregido en `95a1d68`; no se atribuye PASS a la ejecución anterior.

Resultados del run **47030928376** (de los `step summary` del quality gate):
- unit tests: 132 tests, 0 fallos, 0 omitidos, `state=PASS`
- integration tests: 143 tests, 0 fallos, 0 omitidos, `state=PASS`
- security tests: 126 tests, 0 fallos, 0 omitidos, `state=PASS`
- Measured JVM coverage: 401 tests, 0 fallos, 0 omitidos, `state=PASS` (no umbral declarado)
- Android device tests (Room, Keystore, access): 23 tests, 0 fallos, 0 omitidos, `state=PASS`
- Android PR quality gate: `state=PASS`

### JVM (ejecución remota CI, run 47030928376)

| Categoría | Ejecutadas | Aprobadas | Fallidas/errores | Omitidas |
|---|---:|---:|---:|---:|
| Unitarias | 132 | 132 | 0 | 0 |
| Integración | 143 | 143 | 0 | 0 |
| Seguridad | 126 | 126 | 0 | 0 |
| **Total JVM** | **401** | **401** | **0** | **0** |

Nota: el conteo de 401 (no 400) incluye la regresión `OcrLifetimeTest` añadida tras el fallo del run anterior. El directorio temporal `uniforme-*` con los XML locales de esta sesión **no existe** en el equipo; antes de esta conciliación los XML fueron reemplazados por ejecuciones focalizadas. La nueva suite completa de 414 casos se registra al final; no sustituye el resultado remoto de aquel SHA.

### Instrumentadas: emulador aislado (ejecución anterior)

| Conjunto | Ejecutadas | Aprobadas | Fallidas | Omitidas | Fuente |
|---|---:|---:|---:|---:|---|
| 22 offline + SyntheticOcrTest | 23 | 23 | 0 | 0 | `app/build/outputs/instrumented-offline/TEST-AndroidOffline.xml` + `run.json` (`state=PASS`, `missing=[]`, SHA `ff501b02...` APK anterior) |

Los hashes de `run.json` corresponden al APK debug **anterior** (`ff501b02ed4d64e722e871c25279dd6bcdc7f3a65fbb3eeee7acd0302d639061`), no al binario tras el ajuste Retry-After (`30333783789cd8d749727fe6e39bb904cd2425810bc1c407e10d4870fdc396f8`).

### Instrumentadas: teléfono físico (SM-A346M-16)

| Conjunto | Ejecutadas | Aprobadas | Fallidas | Errores | Omitidas | Fuente |
|---|---:|---:|---:|---:|---:|---|
| Instrumentadas teléfono físico | 23 | 23 | 0 | 0 | 0 | `app/build/outputs/androidTest-results/connected/debug/TEST-SM-A346M - 16-_app-.xml`, exit-code `0`, 2026-12-03T04:26:26 |

Ejecución desde Gradle (`:app:connectedDebugAndroidTest`), teléfono conectado por depuración inalámbrica. Duración del resumen: **32.813 segundos**. Incluye `SyntheticOcrTest.readsLocallyDrawnFinalScore`. Desglose por suites: base de datos 1; assist/OCR 1; preparación de fotos 4; presentación conectada 9; navegación 5; seguridad 3.

Reporte HTML: `app/build/reports/androidTests/connected/debug/index.html`.

**No se atribuyen al teléfono las condiciones de aislamiento del runner de emulador ni los hashes del `run.json` del emulador.** Tampoco acredita instalación desde Play, llamadas live, entrega FCM, moderación desplegada ni todas las funciones del producto. El 100 % corresponde únicamente a los 23 casos seleccionados.

## 1. Seguridad con evidencia actual (reporte de cierre)

Base `5cab86a`, rama `fix/correcciones-auditoria`, HEAD `95a1d68ca811f57460797d4e2ff1ea7760f710b3`. El cálculo de la rúbrica local se conserva tal como está documentado y **no se recalcula** para no alterar su denominador ni sus pesos.

### 1.1 Rúbrica local (resultado histórico, conservado por separado)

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

**% seguridad = (28 + 0,5) ÷ 31 = 91,9 %.** Fecha: 2026-11-26. Versión de app: 1.1.0. Fuente: `docs/seguridad/porcentaje-seguridad.md`. Este resultado mide el cumplimiento de la rúbrica local con evidencia automática en su momento; **no acredita seguridad bancaria, ausencia de vulnerabilidades ni "100 % seguro"**.

### 1.2 Clasificación de controles sobre el árbol local

| ID | Control | Implementación | Evidencia de ejecución | Resultado | Fecha/commit o árbol local | Límites |
|---|---|---|---|---|---|---|
| S1 | Sesión cifrada AES-GCM + Keystore | `EncryptedSessionStore`, `SessionManager` | `EncryptedSessionStoreTest`: 3 tests en dispositivo físico SM-A346M-16, 0 fallos, 0 omitidos (`TEST-SM-A346M - 16-_app-.xml`, 2026-12-03T04:26:26) | Ejecutado y aprobado | Árbol local `fix/correcciones-auditoria`, HEAD `95a1d68` | Solo custodia de sesión; no cubre red ni backend |
| S2 | `allowBackup=false` y reglas de extracción vacías | `AndroidManifest.xml` | Configuración estática del manifiesto; sin test de ejecución dedicado | Implementado | Árbol local | No se verifica en tiempo de ejecución |
| S3 | Copia offline por cuenta, sin tokens, borrada al logout | `OfflineCache`, `RoomSnapshotStore` | `OfflineCacheTest` no aparece en los XML de ejecución de este corte | Implementado, sin ejecución evidenciada | Árbol local | No hay resultado de prueba en este corte |
| S4 | Sin datos sensibles en logs | Regla Semgrep `pactogg-no-log-sensitive` | Regla configurada en `.semgrep.yml` y referenciada en `android-security.yml`; sin salida de escáner evidenciada | Configurado | Árbol local | No hay reporte de ejecución del escáner |
| S5 | Bytes de foto borrados tras subir o al salir | `ConnectedFlowTest`, `PhotoPreparer` | `ConnectedFlowTest.photoBytesAreErasedEvenWhenUploadFails` dentro de `ConnectedFlowTest` (44 tests, JVM, 0 fallos) | Ejecutado y aprobado | Árbol local, 2026-12-03 | Prueba unitaria JVM; no dispositivo real |
| C1 | Solo primitivas de plataforma (Keystore, AES-GCM) | `EncryptedSessionStore` | `EncryptedSessionStoreTest.corruptedOrMissingKeyDoesNotRestoreAnAccount` (dispositivo físico, 0 fallos) | Ejecutado y aprobado | Árbol local, 2026-12-03 | Cobertura limitada a custodia de sesión |
| C2 | Sin llaves ni secretos en el APK | `FirebaseIdeaGenerator` (sin llave hardcodeada) | Gitleaks configurado en `android-security.yml`; run remoto SUCCESS en run 47030928376 | Configurado, ejecutado en CI | Árbol local, CI run 47030928376 | Run remoto acreditado; sin salida de escáner local |
| A1 | Token corto y renovación rotativa serializada | `SessionManager.usarable()` | CI run 47030928376, job security tests SUCCESS | Implementado, ejecutado en CI | Árbol local, CI run 47030928376 | Contrato simulado; no revocación real en backend |
| A2 | Logout revoca en el servidor y da de baja el push | `SessionManager.logout()`, `DeviceApiTest` | CI run 47030928376, job security tests SUCCESS | Implementado, ejecutado en CI | Árbol local, CI run 47030928376 | Sin salida de prueba local |
| A3 | Sesión revocada/401 borra sesión y no repite escrituras | `SessionManager.autorizada()` | CI run 47030928376, job security tests SUCCESS | Implementado, ejecutado en CI | Árbol local, CI run 47030928376 | Contrato simulado; no revocación real en backend |
| A4 | Eliminar cuenta exige contraseña y confirmación | `PlayApiTest.PL_09_deleteAccountSendsConfirmationInDeleteBody` | `PlayApiTest` (17 tests JVM, 0 fallos; incluye `PL_09_deleteAccountSendsConfirmationInDeleteBody`) | Ejecutado y aprobado | Árbol local, 2026-12-03 | Contrato simulado (MockWebServer); no revocación real en backend |
| N1 | Solo HTTPS | `NetworkSecurityConfig` (`cleartextTrafficPermitted=false`) | CI run 47030928376, job security tests SUCCESS | Implementado, ejecutado en CI | Árbol local, CI run 47030928376 | Sin salida de prueba local |
| N2 | Certificados fijados para la API con expiración | `NetworkSecurityConfigTest` | CI run 47030928376, job security tests SUCCESS | Implementado, ejecutado en CI | Árbol local, CI run 47030928376 | Sin salida de prueba local |
| N3 | Sin `TrustManager`/`HostnameVerifier` permisivos | Semgrep (2 reglas) + `ApiClientFactoryTest` | Semgrep SUCCESS en CI run 47030928376; `ApiClientFactoryTest` no aparece en XML locales de este corte | Configurado, ejecutado en CI | Árbol local, CI run 47030928376 | Sin salida de ejecución local |
| P1 | Permisos mínimos y en tiempo de ejecución | `AndroidManifest.xml` (`INTERNET`, `POST_NOTIFICATIONS`) | Configuración estática del manifiesto | Implementado | Árbol local | No se verifica en runtime ni el manifiesto fusionado del AAB |
| P2 | Sin WebView ni puentes JavaScript | Semgrep `pactogg-no-javascript-interface`, `pactogg-no-webview-file-access` | Semgrep SUCCESS en CI run 47030928376; reglas en `.semgrep.yml` | Configurado, ejecutado en CI | Árbol local, CI run 47030928376 | Sin salida de ejecución local |
| P3 | Deep links validan el token antes de la red | `PasswordRecoveryApiTest.PL_11_badEmailTokenOrShortPasswordNeverReachTheNetwork` | No aparece en los XML JVM de este corte | Implementado, sin ejecución evidenciada | Árbol local | No verificable desde este corte |
| P4 | Photo Picker sin permisos generales de cámara/almacenamiento | `ConnectedEvidence.kt`, `MatchScreen.kt`, `AccountScreens.kt` con PickVisualMedia; manifiesto fuente y fusionado debug inspeccionados | `PhotoPreparerTest.cancellingNativePickerProducesNoSelection` prueba parseResult cancelado; PhotoSelectionTest solo valida MIME/tamaño/sesión | Implementación inspeccionada; evidencia Android histórica separada | 2026-12-03 | No hay recorrido automatizado del selector externo real. Manifiesto fusionado sin CAMERA/READ_MEDIA/READ_EXTERNAL_STORAGE; sí incluye permisos adicionales de dependencias |
| K1 | Validación de entradas antes de la red | `PlayRulesTest`, `InputRulesTest`, `*ValidationTest` | CI run 47030928376, job security tests SUCCESS | Implementado, ejecutado en CI | Árbol local, CI run 47030928376 | Sin salida de prueba local |
| K2 | SCA con Trivy y SBOM CycloneDX | `android-security.yml` (job `dependencies`) | Trivy SUCCESS en CI run 47030928376; sin salida de escáner local | Configurado, ejecutado en CI | Árbol local, CI run 47030928376 | Sin reporte de ejecución local |
| K3 | SAST: Detekt, Lint (advertencias como error) y Semgrep | Job `static-analysis` en `android-ci.yml` | Detekt y Lint SUCCESS en CI run 47030928376; Semgrep SUCCESS | Configurado, ejecutado en CI | Árbol local, CI run 47030928376 | Ejecución remota acreditada para este candidato |
| K4 | Dependencias con versión fija y Wrapper verificado | `libs.versions.toml`, job `integrity` | Wrapper validation SUCCESS en CI run 47030928376 | Configurado, ejecutado en CI | Árbol local, CI run 47030928376 | Ejecución remota acreditada |
| K5 | IA: entrada mínima y salida filtrada | `IdeaPromptTest` | No aparece en los XML JVM de este corte | Implementado, sin ejecución evidenciada | Árbol local | No verificable desde este corte |
| R1 | R8 con ofuscación y reducción en release | `app/build.gradle.kts` (`buildTypes.release.optimization.enable = true`) | Configuración de compilación release; sin verificación del AAB ofuscado | Implementado | Árbol local | Solo aplica a release; no se verifica el binario ofuscado |
| R2 | Detección de root (aviso, no bloqueo) | `DeviceIntegrityTest` | No aparece en los XML JVM de este corte | Parcial | Árbol local | Ya clasificado como parcial en la rúbrica |
| R3 | Play Integrity verificada en el servidor | — (ninguna implementación en APK) | No aplica al cliente móvil | Riesgo aceptado documentado | `porcentaje-seguridad.md` (2026-11-26) | Justificado: app no maneja dinero; reglas en el servidor |
| R4 | Antitampering / antidepuración | — (ninguna implementación en APK) | No aplica al cliente móvil | Riesgo aceptado documentado | `porcentaje-seguridad.md` (2026-11-26) | Justificado: app no maneja dinero; reglas en el servidor |
| V1 | Aviso de privacidad en app y landing (misma versión) | `PrivacyConsent.kt`, `privacy.xml`; landing en repositorio aparte | `AccessNavigationTest.registerDisplaysProvisionalPrivacyBeforeAnySubmission` (dispositivo físico, 0 fallos). Landing no verificable desde móvil | Ejecutado y aprobado (app) / No verificable (landing) | Árbol local, 2026-12-03 | El landing pertenece a otro repositorio/entorno |
| V2 | Consentimiento explícito al registrarse | `AccessNavigationTest` | `AccessNavigationTest.registerDisplaysProvisionalPrivacyBeforeAnySubmission` (dispositivo físico, 0 fallos) | Ejecutado y aprobado | Árbol local, 2026-12-03 | Solo pantalla de registro móvil |
| V3 | Datos mínimos a terceros (Gemini solo recibe el juego; ML Kit en el teléfono) | `IdeaPromptTest`, `MlKitScoreReader`, `SyntheticOcrTest` | `SyntheticOcrTest.readsLocallyDrawnFinalScore` (dispositivo físico, 0 fallos). `IdeaPromptTest` no aparece en JVM de este corte | Parcial | Árbol local, 2026-12-03 | ML Kit ejecutado en físico; filtro de prompt de Gemini no ejecutado en este corte |
| V4 | Eliminar cuenta y datos desde el perfil | `PlayApiTest.PL_09_deleteAccountSendsConfirmationInDeleteBody` | `PlayApiTest` (17 tests JVM, 0 fallos) | Ejecutado y aprobado | Árbol local, 2026-12-03 | Contrato simulado; purga efectiva y retención son del backend |

### 1.3 Controles con evidencia de ejecución en este corte

| Conjunto | Ejecutadas | Aprobadas | Fallidas/omitidas | Fuente |
|---|---:|---:|---:|---|
| JVM remota CI (unit + integration + security) | 401 | 401 | 0/0 | Run 47030928376, jobs unit/integration/security |
| JVM focalizadas local (ConnectedFlowTest + PlayApiTest) | 61 | 61 | 0/0 | `app/build/test-results/testDebugUnitTest/TEST-*.xml` (2026-12-03T03:30) |
| Instrumentadas emulador aislado (API 37 x86_64) | 23 | 23 | 0/0 | `app/build/outputs/instrumented-offline/TEST-AndroidOffline.xml` + `run.json` |
| Instrumentadas dispositivo físico (SM-A346M-16) | 23 | 23 | 0/0 | `app/build/outputs/androidTest-results/connected/debug/TEST-SM-A346M - 16-_app-.xml`, exit-code `0` |

### 1.3b Ejecución local de pruebas nuevas (este corte)

| Conjunto | Ejecutadas | Aprobadas | Fallidas/omitidas | Fuente |
|---|---:|---:|---:|---|
| ManageViewModelTest (unit, PL-16) | 6 | 6 | 0/0 | `app/build/test-results/testDebugUnitTest/TEST-com.pactogg.app.feature.manage.ManageViewModelTest.xml` |
| PhotoSelectionTest (unit, validación de fotos) | 7 | 7 | 0/0 | `app/build/test-results/testDebugUnitTest/TEST-com.pactogg.app.feature.connected.data.PhotoSelectionTest.xml` |
| Suite JVM completa nueva (todas las categorías) | 414 | 414 | 0/0 | XML completos regenerados el 2026-12-03; detalle al final |
| Lint + Detekt | 0 advertencias | 0 errores | BUILD SUCCESSFUL | `./gradlew :app:lintDebug :app:detekt` |

### 1.4 Dictamen de seguridad

- La rúbrica local declara **91,9 %** (28 completos, 1 parcial a 0,5, 2 riesgos aceptados a 0, de 31). Fórmula: **(28 + 0,5) ÷ 31 × 100**. Ese resultado mide el cumplimiento de la rúbrica local en su fecha (2026-11-26); **no es una reevaluación completa del candidato actual**, no garantiza ausencia de vulnerabilidades y no acredita nivel bancario/fintech.
- **Mitigación documentada (OWASP Mobile Top 10 / MASVS):** cada riesgo tiene un control asociado y, donde aplica, una prueba. Algunos controles están mitigados con prueba automática; otros están configurados o implementados pero sin ejecución evidenciada en este corte; M7 (protección del binario) es parcial por falta de Play Integrity y antitampering; R3 y R4 son riesgos aceptados documentados porque la app no maneja dinero y las reglas de negocio residen en el servidor. Root parcial, Play Integrity y antimanipulación limitan esa puntuación.
- **Vulnerabilidades:** No se identificaron vulnerabilidades críticas en el alcance revisado. Un pentest tampoco garantiza ausencia de vulnerabilidades.
- No se declara un porcentaje nuevo sin reevaluar y justificar cada control.
- No se añaden herramientas, pinning nuevo ni cifrado adicional por esta tarea. No se presentan resultados de emulador como físicos ni pruebas del cliente como pruebas del backend.

### 1.5 Documentos relacionados

- Inventario de agentes, skills y MCP: [`docs/pruebas/inventario-agentes-skills-mcp.md`](inventario-agentes-skills-mcp.md)
- Matriz de operaciones: [`docs/pruebas/matriz-endpoints.md`](matriz-endpoints.md)
- Revisión de operaciones sin vínculo unitario: [`docs/pruebas/revision-unitarias-auditoria.md`](revision-unitarias-auditoria.md)

## Inventario frente a resultados

[Matriz](matriz-endpoints.md): 97 declaraciones, 94 pares únicos verbo+ruta. De las 94 operaciones, 19 tienen vínculo canónico en `operaciones.json` (todas las 19 con unit, integration y security). Se cruzaron las identificaciones clase+método con JUnit: las presentes y aprobadas. La tabla no acredita que el proveedor haya recibido esas operaciones.

## Prueba física (ejecutada)

La suite de instrumentación ya se ejecutó en el teléfono físico **SM-A346M-16**: **23 aprobadas, 0 fallos, 0 omitidas, 0 errores**. Fuente: `app/build/outputs/androidTest-results/connected/debug/TEST-SM-A346M - 16-_app-.xml`, exit-code `0`, 2026-12-03T04:26:26. No se vuelve a listar como pendiente.

**Play y servicios reales:** son demostraciones distintas y no forman parte de este cierre documental.

## Conciliación final de pruebas nuevas — 2026-12-03

Se inspeccionaron los métodos y se ejecutó de nuevo la suite completa porque solo quedaban dos XML focalizados. Comando correcto en PowerShell: `.\gradlew.bat :app:testDebugUnitTest "-Ppactogg.testSuite=all" --console=plain`. El primer intento sin comillas interpretó incorrectamente la propiedad y terminó antes de ejecutar pruebas; el segundo terminó **BUILD SUCCESSFUL in 1m 15s**.

| Clase | Qué comprueba | Escritos | Ejecutados | Resultado | Límite |
|---|---|---:|---:|---|---|
| ManageViewModelTest | 4 métodos de validación/estado del ViewModel (contraseña, consentimiento y descarte de mensajes), 2 de enum/reglas auxiliares | 6 | 6 | PASS | No son 8; no prueba pantalla completa ni enlace no HTTPS |
| PhotoSelectionTest | MIME, tamaño, rechazo de entrada inválida y ausencia de HTTP sin sesión | 7 | 7 | PASS | No ejercita permisos ni Photo Picker visual; no demuestra carga exitosa con sesión |

Resultado completo obtenido de todos los XML de una única ejecución: **414 ejecutadas, 414 aprobadas, 0 fallos, 0 errores y 0 omitidas**. Son 13 casos locales adicionales frente al inventario remoto de 401. Los casos nuevos tienen `@Category(UnitChecks::class)`; no se ejecutaron categorías separadas en esta sesión, por lo que no se presenta un desglose por categoría como ejecución independiente.

`python .github/scripts/android-ci-checks.py all`: **PASS**, tests=414, missing=[], failures=0, skipped=0. Se añadieron ambas clases a `category_classes.unit` en operaciones.json; no se relajó el verificador. XML: `app/build/test-results/testDebugUnitTest/TEST-*.xml`. Marcas UTC de las nuevas clases: PhotoSelectionTest 18:31:29.527 y ManageViewModelTest 18:31:35.667. Log completo: archivo temporal local `pactogg-conciliacion-jvm.log` (no versionado).

P4: el código usa PickVisualMedia en evidencia, partida y avatar. Se inspeccionó `app/build/intermediates/merged_manifest/debug/processDebugMainManifest/AndroidManifest.xml`: no contiene CAMERA, READ_EXTERNAL_STORAGE ni READ_MEDIA_IMAGES/VIDEO. Sí declara permisos adicionales de dependencias (red, wake lock, recepción FCM y biometría); no se afirma que el manifiesto fusionado tenga solo los dos permisos del manifiesto propio. `PhotoPreparerTest.cancellingNativePickerProducesNoSelection` prueba parseResult cancelado, no interacción con el selector externo. El PASS físico y Android anterior se conserva separado; no se ejecutó nueva instrumentación en esta tarea.

No se encontró un defecto de aplicación adicional dentro de este encargo. Se corrigió una omisión de registro CI para las dos clases nuevas y la atribución documental de cobertura. Las advertencias del compilador de tests (cast genérico en los proxies y opt-in de corrutinas) no fueron fallos; el informe no las presenta como cero advertencias de esta compilación. Lint y Detekt no se repitieron: sus resultados previos quedan históricos y no se inventa una ejecución nueva.

Root y antimanipulación tienen componentes móviles; Play Integrity requiere coordinación Android/backend/consola. No se implementaron porque quedan fuera del alcance autorizado. Deep links, WorkManager y Offline-First completos siguen pospuestos, no son defectos nuevos. Los resultados anteriores de CI y teléfono mantienen valor para sus propios candidatos.
## Revisión local de seguridad, asistentes y Play — 2026-12-03

Se conciliaron `docs/seguridad/porcentaje-seguridad.md`, `docs/pruebas/inventario-agentes-skills-mcp.md` y `docs/entrega/google-play.md`. El 91,9 % permanece histórico, sin excluir resiliencia ni declarar seguridad universal. Se separaron controles del cliente de revocación/purga del servidor y privacidad de la landing.

La consulta real del CI `47030928376` enumera **13 jobs**, todos aprobados; corrige la mención previa a 14. Los 401 JVM remotos no se mezclan con los 414 JVM del árbol local posterior. El PR #23 ya aparece fusionado por una acción externa; esta revisión no sincronizó ni publicó cambios.

OpenCode acredita tres llamadas completadas a `repo-audit`, `code-review` y `documentation` en una sesión de auditoría Android. No se atribuyen a las 14 skills locales ni prueban uso de los 13 perfiles o de Figma MCP. El manifiesto `integridad-agentes-inicial.json` contiene hashes, no sesiones.

Play: instalación anterior 0.1.1 (3) acreditada, correspondencia con las correcciones actuales no determinada. Sin ejecuciones encontradas del workflow de CD. No se modificaron funciones, backend, secretos ni configuración de publicación. La comprobación de esta edición es documental (`git diff --check`), sin repetición innecesaria de suites.
