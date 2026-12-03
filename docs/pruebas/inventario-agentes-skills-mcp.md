# Inventario de agentes, skills y MCP — PactoGG Android

Fecha: 2026-12-03. Rama: `fix/correcciones-auditoria`. Commit base: `95a1d68ca811f57460797d4e2ff1ea7760f710b3`. Este documento es de solo registro; no invoca agentes, skills ni MCP, y no duplica informes de ejecución.

## Perfiles de agente definidos (`.opencode/agents/`)

Se enumeran 13 perfiles locales, todos con prefijo `pactogg-`. Son perfiles de preparación de solo lectura: edición, bash y delegación están denegados. No hay evidencia de invocación concreta de ningún perfil sobre este repositorio.

| Elemento | Tipo | Tarea realizada | Evidencia/localizador saneado | Fecha | Clasificación | Límite |
|---|---|---|---|---|---|---|
| pactogg-api-contract-reviewer | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-api-contract-reviewer.md`; `.opencode/README.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-backend-architect | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-backend-architect.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-docs-keeper | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-docs-keeper.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-layer-guardian | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-layer-guardian.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-plan-architect | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-plan-architect.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-release-reviewer | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-release-reviewer.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-sdd-coordinator | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-sdd-coordinator.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-security-reviewer | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-security-reviewer.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-spec-drafter | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-spec-drafter.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-task-decomposer | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-task-decomposer.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-test-designer | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-test-designer.md` | 2026-10-30 | Definido/configurado | Diseña pruebas; no las escribe ni ejecuta |
| pactogg-traceability-reviewer | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-traceability-reviewer.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-ui-reviewer | Perfil de agente | No determinada con la evidencia accesible | `.opencode/agents/pactogg-ui-reviewer.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |

## Skills locales definidas (`.opencode/skills/`)

Se enumeran 14 skills locales, todas con prefijo `pactogg-`. Son guías reutilizables cargadas según contexto. No hay evidencia de carga en runtime ni de ejecución sobre este repositorio.

| Elemento | Tipo | Tarea realizada | Evidencia/localizador saneado | Fecha | Clasificación | Límite |
|---|---|---|---|---|---|---|
| pactogg-android-architecture | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-android-architecture/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-android-test-plan | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-android-test-plan/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-api-contracts | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-api-contracts/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-backend-api-review | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-backend-api-review/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-coherencia | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-coherencia/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-compose-state | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-compose-state/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-devsecops-plan | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-devsecops-plan/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-hilt-di-review | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-hilt-di-review/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-local-storage | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-local-storage/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-mobile-ui-review | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-mobile-ui-review/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-sdd-base | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-sdd-base/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-session-design | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-session-design/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-skill-discovery | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-skill-discovery/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |
| pactogg-traceability-evidence | Skill local | No determinada con la evidencia accesible | `.opencode/skills/pactogg-traceability-evidence/SKILL.md` | 2026-10-30 | Definido/configurado | Uso no determinado con la evidencia accesible |

## Servidor MCP configurado (`.mcp.json`)

Un servidor MCP configurado, sin evidencia de que se haya ejecutado una llamada sobre este repositorio.

| Elemento | Tipo | Tarea realizada | Evidencia/localizador sano | Fecha | Clasificación | Límite |
|---|---|---|---|---|---|---|
| figma | Servidor MCP | No determinada con la evidencia accesible | `.mcp.json` (`mcpServers.figma`, `https://mcp.figma.com/mcp`) | 2026-10-30 | Configurado | Configuración sin ejecución acreditada |

## Conteo y clasificación resumida

| Categoría | Definido/configurado | Uso declarado | Uso de perfiles/skills locales | No determinado con la evidencia accesible |
|---|---:|---:|---|---:|
| Perfiles de agente | 13 | 0 | No determinado | 13 |
| Skills locales | 14 | 0 | No determinado | 14 |
| Servidores MCP | 1 | 0 | No determinado | 1 |

## Límites y notas

- **Uso de perfiles/skills locales:** No determinado con la evidencia accesible. Los perfiles de agente y las skills locales están definidos como archivos de configuración en `.opencode/`, pero no hay registro de invocación concreta de ninguno de ellos sobre este repositorio.
- **Participación de asistentes de IA:** `.opencode/README.md` declara: "El código se escribió con agentes de IA (OpenCode, Codex y Claude Code)" y "La detección/carga efectiva no se ha probado con OpenCode en ejecución." Eso es una declaración de intención a nivel general, no evidencia de invocación de perfiles o skills específicos. El historial de commits (con `Co-Authored-By: Claude Opus 5.5`) indica participación de asistentes. `docs/preparacion/integridad-agentes-inicial.json` es un manifiesto de hashes de archivos: no contiene sesiones ni acredita invocaciones. La evidencia de sesiones consultada se describe a continuación; **no acredita el uso de los 13 perfiles o las 14 skills locales**.
- **Herramientas vs. perfiles invocados:** No confundir las herramientas de desarrollo utilizadas (OpenCode, Codex, Claude Code) con los perfiles y skills definidos localmente en `.opencode/`. Una herramienta de desarrollo no es un perfil invocado.
- `docs/preparacion/repositorios-moviles-y-agentes.md` declara: "Los 13 perfiles locales son propuestas de solo lectura... No se lanzaron procesos de agentes."
- La matriz de skills (`docs/preparacion/matriz-skills-por-spec.md`) dice explícitamente: "Esta tabla prepara el uso; no registra ejecución ni aprobación funcional."
- No se leyeron almacenes de credenciales, archivos de autenticación ni historiales de proyectos ajenos para este inventario.
- No se ejecutaron agentes, skills ni MCP para fabricar historial.

## Vinculación

Este documento se enlaza desde `docs/pruebas/correcciones-auditoria-2026-12-02.md` (reporte de cierre de correcciones de auditoría).

## Uso real contrastado el 3 de diciembre de 2026

Se consultó en modo de solo lectura la base local de OpenCode (`~/.local/share/opencode/opencode.db`), limitando las sesiones a directorios cuyo nombre contiene PactoGG. No se copiaron conversaciones, credenciales ni contenidos de otros proyectos al repositorio.

| Sesión / tarea | Skill invocada | Resultado registrado |
|---|---|---|
| `ses_dc8c516a8ffeBaNGcNdeVXyCpz` — Auditoría de PactoGG Android para la evaluación | `repo-audit` | `completed` |
| Misma sesión Android | `code-review` | `completed` |
| Misma sesión Android | `documentation` | `completed` |
| `ses_e5ceb6398ffe222yZHPLIufJIi` — Finalizar base técnica BE-00–BE-03 | `documentation` | `completed`; corresponde a backend |

Android tiene tres llamadas completadas a tres skills distintas en esa sesión. Incluyendo backend, la consulta encontró cuatro llamadas a esas mismas tres skills. Son nombres del entorno de ejecución de OpenCode, distintos de las 14 skills `pactogg-*` locales; no se suman como uso de ellas. `completed` acredita la llamada, no la aprobación independiente del resultado de la auditoría.

Los metadatos también contienen agentes `build`, `plan`, `compaction` y perfiles de preparación backend (`pactogg-sdd`, `pactogg-sdd-directo`, `pactogg-estructura`, `pactogg-base-tecnica`). No corresponden a los 13 perfiles inventariados. En el conjunto consultado no apareció una llamada al MCP Figma; su uso histórico sigue no determinado. La ausencia en este conjunto acotado no demuestra que nunca se haya utilizado.
