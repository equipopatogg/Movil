# PL-15 — Tutorial de primer uso

Fecha: 2026-11-26. Estado: **PEDIDA POR EL PO E IMPLEMENTADA en `feat/ml-ia-en-app`; pendiente de compilar en CI y revisar en teléfono.**

## Alcance
Actualización 2026-12-07 (pedido del PO): el recorrido ya no es una pantalla aparte. Se dibuja **encima de Inicio** al estilo "coach mark" (como `tutorial_coach_mark` de Flutter): oscurece la app, abre un círculo de luz sobre el botón del paso que se mueve animado al siguiente, y el texto en blanco va junto al círculo. Tocar en cualquier parte avanza, "SALTAR" arriba a la derecha lo cierra y Atrás del sistema regresa un paso. Son 12 pasos sobre botones reales (grupo, Nuevo pacto, Por voz, Ranking, Tablero, Jurado, campana, perfil, Explorar, Torneos y Grupos). Si un botón no existe en ese momento (por ejemplo el Tablero sin grupo), la tarjeta queda al centro y dice dónde está. Si está más abajo, Inicio se desplaza hasta él.

Versión anterior: recorrido de 10 pasos a pantalla completa que explica para qué sirve cada botón principal: grupos, crear reto (rival o todo el grupo, recompensa, fianza), por voz, aceptar y subir evidencia, jurado (mínimo 3 personas), Explorar e Ideas con IA, torneos (lectura del marcador), avisos y ranking, y perfil.

## Requisitos
- RF1: Se abre solo la primera vez que alguien entra en este teléfono (bandera `tutorial_v1_seen` en DataStore, no sensible).
- RF2: "Saltar tutorial" o "¡Listo, a jugar!" lo cierran y no vuelve a abrirse solo.
- RF3: Perfil · "Cómo usar PactoGG" lo abre de nuevo desde el primer paso.
- RF6: Mientras el recorrido está abierto, los toques no llegan a la app; se abre siempre sobre Inicio.
- RF4: Cada paso dice dónde está el botón ("Barra de abajo · Crear", "Inicio · Jurado"…) y su explicación cabe en 240 caracteres.
- RF5: Atrás del sistema regresa un paso; en el primero cierra el tutorial.

## Criterios
| ID | Resultado | Prueba |
|---|---|---|
| PL-15-AC1 | Pasos completos y breves | `TutorialTest.PL_15_stepsExplainEveryMainButtonBriefly` |
| PL-15-AC2 | La navegación no se sale de los pasos | `TutorialTest.PL_15_pagerStaysInsideTheSteps` |
| PL-15-AC3 | Se abre una vez y luego solo desde Perfil | `TutorialTest.PL_15_opensOnceOnFirstUseAndAgainOnlyWhenAsked` |
