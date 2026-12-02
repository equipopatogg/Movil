# PL-16 — Gestión completa: la app usa todas las operaciones de la API

Fecha: 2026-12-01. Estado: implementada en `feature/manage`.

## Objetivo
Que la app consuma las 94 operaciones de negocio del backend (antes 59 rutas). Solo quedan fuera `GET /`, `/health` y `/health/ready`, que son de infraestructura (Caddy y monitoreo), no de la app.

## Pantalla "Gestión" (ruta `MANAGE`)
| Desde | Sección | Operaciones |
|---|---|---|
| Perfil · Cuenta y seguridad | Cuenta | cambiar contraseña (guarda la sesión nueva), avisos push por tipo (DEV-03), aceptar aviso de privacidad (USR-07), perfil público y logros (USR-05, ACH-04) |
| Tu squad · Administrar grupo | Grupo | membresía (MEM-06), puntos y movimientos (PTS-01..03), ranking por puntos, torneos del grupo, detalle de compromiso (COM-02); para admins: editar reglas (GRP-04), código nuevo/pausar (GRP-06/07), roles y expulsar (MEM-03/04), reportes (REP-02..04), historial (AUD-01); salir (MEM-05) y eliminar grupo (GRP-05) |
| Contrato · Gestionar reto | Reto | editar y cancelar antes de que lo acepten (CON-04/05), cancelar como admin con motivo (CON-09), reemplazar/borrar evidencia (EVI-04/05), guardar en la Fama (EVI-06), repetir reto por la ruta anidada `POST /groups/{gid}/contracts` |
| Torneo · Gestionar torneo | Torneo | bracket completo (MAT-01); organizador: editar (TOR-04), invitar grupos (TOR-09), cancelar (TOR-05) |

## Reglas de seguridad
- Todo identificador se valida con `[a-f0-9]{24}` en el teléfono; un id manipulado no sale a la red.
- Valores cerrados iguales a la API: roles `admin|member`, acciones `dismiss|remove_content`, contenido `evidence|comment`, torneos de 4, 8 o 16, motivo de 5 a 140, enlaces solo `https`.
- Las escrituras no se repiten solas tras renovar la sesión. El token solo viaja en la cabecera.
- Las contraseñas del formulario usan `remember` (no se guardan en el estado del sistema).

## Pruebas
`ManageRulesTest` (unitarias), `ManageApiTest` (integración con MockWebServer), `ManageSecurityTest` (31 operaciones sin sesión, con ids manipulados y con valores fuera de contrato).
