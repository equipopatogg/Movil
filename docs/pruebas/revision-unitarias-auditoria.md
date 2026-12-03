# Revisión de las 61 operaciones sin vínculo UnitChecks inicial

La [matriz por método y ruta](matriz-endpoints.md) conserva cada decisión positiva con su clase y método. De las 61 filas, 36 ahora tienen vínculo: validación compartida de identificadores en Play, reglas de voto, torneo, evidencia, reportes, avisos, correo, dispositivo y mapeos que sí usa cada operación. La prueba nueva de consentimiento cubre versión vacía y mayor de 20 sin HTTP. No se acredita una prueba de UI por verificar el cuerpo de una petición. Las 25 restantes se revisaron así (prefijo `/api/v1`):

| Operación | Por qué no se necesita otra prueba unitaria exclusiva |
|---|---|
| DELETE contracts/{} | Versión positiva ya ejercitada por ManageSecurityTest; el envío como query se comprueba en ManageApiTest. |
| DELETE evidence/{} | ID y sesión compartidos; la regresión de confirmación mide cero/una escritura de esa evidencia. |
| DELETE groups/{} | No decide propiedad ni devolución de fianzas. El cliente valida ID y espera 204. |
| DELETE groups/{}/content/{}/{} | Tipo cerrado evidence/comment y IDs probados como negativos en ManageSecurityTest; confirmación y ruta concreta en integración. |
| DELETE groups/{}/members/me | La baja es del usuario autenticado; no hay cálculo local de membresía. |
| DELETE groups/{}/members/{} | Sólo identifica grupo y miembro; el permiso efectivo de expulsión es del servidor. |
| GET commitments/{} | Mapeo de detalle deudor/acreedor comprobado con respuesta de fixture. No calcula deuda. |
| GET devices/me/preferences | Lee cuatro banderas del servidor; lectura y cambio de preferencias se comprueban en el mismo contrato. |
| GET groups/{}/audit | Proyecta filas de auditoría; no reconstruye el historial. |
| GET groups/{}/members/me | Rol y puntos proceden del proveedor. La separación de estado A/B tiene prueba de presentación compartida en ManageRulesTest. |
| GET groups/{}/points/me | Saldo y movimientos leídos, no recalculados; fixture comprueba valor negativo. |
| GET groups/{}/points/ranking | Usa posición recibida, no ordena ni calcula puntos. |
| GET groups/{}/reports | Lista recursos reportados; no decide si son inapropiados. |
| GET groups/{}/tournaments | Proyecta datos de torneo por grupo; sin selección local del ganador. |
| GET points/movements/{} | Presenta importe y referencia devueltos; contrato ejercitado con detalle de movimiento. |
| GET tournaments/{}/bracket | Convierte rondas y participantes, no genera emparejamientos; fixtures y TournamentBracketTest cubren contrato y presentación. |
| GET users/{} | Nombre y estadísticas recibidas; no hay fórmula de puntuación en la consulta. |
| GET users/{}/achievements | Proyecta logros; no decide su concesión. |
| PATCH devices/me/preferences | Serializa las banderas elegidas, sin cálculo adicional. El fixture lee el cuerpo transmitido. |
| PATCH groups/{}/invite-code | Envía el estado elegido; no genera ni valida códigos nuevos. |
| POST evidence/{}/save-fame | Solicita guardar una evidencia por ID; elegibilidad definitiva en servidor. |
| POST groups/{}/invite-code/regenerate | Usa el código devuelto, no lo genera el cliente. |
| POST tournaments/{}/cancel | Mutación por ID; devolución de puntos no se calcula en Android. |
| POST tournaments/{}/invite | Sí hay límites de lista y validación de IDs: pruebas negativas de ManageSecurityTest y respuesta con invitados/omitidos en ManageApiTest. No duplicarlas bajo otra categoría. |
| PUT contracts/{}/evidence/{} | URL segura o MIME/tamaño de foto se validan en ManageSecurityTest. ManageApiTest verifica ambos cuerpos de esta misma ruta. |

Una celda sin vínculo UnitChecks indica ausencia de caso en **esa categoría**; esta revisión no exime de integración o seguridad. El inventario registra vínculos en ambas para las 94 operaciones.
