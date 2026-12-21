# Coleccion de peticiones HTTP

Los archivos `.http` de este directorio cubren los flujos principales de la API. Se pueden ejecutar con la extension REST Client de VS Code. La base URL incluye el context path `/api`.

## Preparacion

1. Inicia la aplicacion con Docker Compose y configura las cuentas semilla en `.env`.
2. Reemplaza los valores `REPLACE_...` por tokens, identificadores y CUIs validos. No pegues secretos reales en los archivos que se compartiran.
3. Ejecuta el login correspondiente y copia el campo `token` de la respuesta en la variable `@...Token` del archivo que vas a usar.
4. Copia IDs desde las respuestas de creacion a `@electionId`, `@stationId`, `@partyId` y las variables de candidaturas.
5. Ejecuta las solicitudes de cada archivo en el orden indicado por sus comentarios. Los flujos usan fechas simuladas enviadas en los cuerpos o parametros.

## Flujos

- `flujo-usuarios.http`: registrar un usuario con CUI validado por RENAP, iniciar sesion y consultar el perfil.
- `flujo-autorizacion.http`: login y demostracion de respuestas 200, 401 y 403.
- `flujo-elecciones.http`: crear y actualizar el calendario, consultar catalogo y avanzar los estados.
- `flujo-infraestructura-electoral.http`: administrar centros de votacion y mesas.
- `flujo-partidos-candidaturas.http`: registrar, observar, corregir y aprobar partidos y candidaturas. Incluye archivos de ejemplo en `assets/`.
- `flujo-empadronamiento-votacion.http`: empadronar un ciudadano, consultar papeleta, emitir voto y consultar participacion.
- `flujo-resultados-notificaciones-archivos.http`: publicar y consultar resultados, revisar notificaciones y descargar archivos.

## Secuencia sugerida

1. Registra un usuario normal y ejecuta `flujo-autorizacion.http` para obtener tokens.
2. Crea la eleccion y la infraestructura electoral.
3. Registra y aprueba partidos y candidaturas antes de sus fechas limite.
4. Avanza la eleccion a `PROGRAMADA`, empadrona votantes y despues avanza a `ABIERTA`.
5. Emite votos, cierra la eleccion, publica resultados preliminares y finalmente cambia el estado a `PUBLICADA`.

Las solicitudes de correccion requieren que un revisor haya marcado antes la solicitud como `OBSERVAR`. Las solicitudes DELETE se incluyen para mantenimiento y requieren que no existan dependencias activas.
