# ADR-0001: límites del monolito modular

- **Estado:** aceptado
- **Fecha:** 2026-12-20, revisado el 2026-12-21

## Contexto

El enunciado pide:
- un backend Spring Boot organizado como monolito modular, con contextos delimitados representados
  como módulos;
- VSA y REPR dentro de los módulos;
- una API pública por módulo, dependencias acíclicas y la prohibición de acceder a los repositorios
  internos de otro módulo;
- una base de datos con propiedad por módulo y transacciones locales verificables.

Hay flujos que necesitan consistencia fuerte entre conceptos de distintos contextos:
- empadronamiento y capacidad de mesa;
- participación y papeleta;
- cierre de la elección y escrutinio.

## Alternativas consideradas

| Alternativa | Ventajas | Desventajas |
|---|---|---|
| Monolito en capas (controller/service/repository globales) | Simple de empezar | Los límites de dominio no existen en el código, cualquier servicio accede a cualquier repositorio y las dependencias tienden a volverse circulares |
| Microservicios por contexto | Despliegue y escalado independientes | Exigen consistencia distribuida (sagas) para empadronamiento y voto, varias bases y más infraestructura. Desproporcionado para el alcance y el plazo |
| **Monolito modular con un esquema por módulo** | Límites explícitos y verificables, transacciones locales de PostgreSQL para los invariantes críticos, un solo despliegue | Despliegue y escalado del backend completo; los límites se mantienen por disciplina y revisión, no por la red |

## Decisión

### Módulos y responsabilidades

| Módulo | Contexto | Dueño de |
|---|---|---|
| `users` | Identidad y cuentas | Registro validado con RENAP, login, perfil, roles |
| `elections` | Organización electoral | Elección y calendario, transiciones, centros y mesas (con su capacidad), partidos, candidaturas, revisión e historial, archivos de las solicitudes |
| `votaciones` | Jornada y resultados | Empadronamiento, papeleta, voto, participación, escrutinio y publicación |
| `territories` | Catálogo territorial | Departamentos y municipios sincronizados con RENAP |
| `notifications` | Comunicación | Plantillas, envío SMTP y bitácora |
| `integrations` | Técnico (sin dominio) | Adaptador de RENAP (`IRenap`) |
| `shared` | Técnico (sin dominio) | Seguridad JWT, `@RequireRole`, Problem Details, configuración |

### Organización interna de cada módulo

```text
<modulo>/
├── application/api/        contrato público que consumen otros módulos (interfaces y DTO)
├── application/model/      modelos de datos publicados
├── application/port/out/   puertos compartidos por varios casos de uso
├── domain/                 reglas y enumeraciones del dominio
├── features/<caso-de-uso>/
│   ├── web/                Request · Endpoint · Response (sin lógica de negocio)
│   └── application/        UseCase · Command · Result · port/out propio del caso de uso
└── infrastructure/         JPA, adaptadores, manejadores de errores (privado del módulo)
```

### Reglas de dependencia

1. **API pública.** Un módulo solo importa de otro lo que está en `application/api` y
   `application/model`, más las enumeraciones de dominio publicadas (`ElectionState` y
   `PublicOffice` de elections). Nunca importa `infrastructure`: entidades JPA, repositorios y
   adaptadores son privados.
2. **Sin repositorios ajenos.** Cada módulo lee y escribe sus tablas solo a través de sus propios
   repositorios. Por ejemplo, Votaciones obtiene las mesas de un municipio con la API pública de
   Elections, no con su repositorio.
3. **Dependencias acíclicas.** El grafo de dependencias entre módulos (verificado por imports) es:

```mermaid
flowchart LR
  votaciones --> elections
  votaciones --> users
  votaciones --> notifications
  elections --> users
  elections --> territories
  elections --> notifications
  notifications --> users
  users --> integrations
  elections --> integrations
  votaciones --> integrations
  territories --> integrations
```

   Ningún módulo depende de `votaciones`. Cuando Elections necesita que Votaciones haga algo (el
   escrutinio al cerrar), aplica inversión de dependencias:
   - Elections define el puerto `IElectionResultsPort`.
   - Votaciones lo implementa.
   - Spring inyecta la implementación en tiempo de ejecución, sin crear una dependencia de código de
     Elections hacia Votaciones.
4. **Repositorios por caso de uso.** Un método que usan varios casos de uso va en el puerto general
   `<modulo>/application/port/out`. Un método de un solo caso de uso va en
   `features/<caso>/application/port/out`.
5. **Integraciones detrás de interfaces.** RENAP (`IRenap`), el almacenamiento (`IFileStorage`) y el
   correo (`INotificationService` y el `IEmailSender` interno de notifications) son interfaces. Los
   casos de uso nunca dependen de un cliente HTTP, de un SDK ni de JavaMail.

### Persistencia y transacciones

- Hay un esquema de PostgreSQL por módulo: `users`, `elections`, `votaciones`, `territories` y
  `notifications`. Las FK solo existen dentro de un esquema. Entre esquemas se guardan identificadores
  lógicos (detalle en [data-model.md](../data-model.md)).
- Los invariantes críticos se resuelven con transacciones locales de PostgreSQL:
  - Empadronamiento y reserva de capacidad: `UPDATE` condicional, en una sola transacción.
  - Participación y papeleta: se insertan juntas, con la elección bloqueada `FOR UPDATE`.
  - Cierre y escrutinio: se confirman juntos.
- Los efectos externos (correo) se ejecutan después del commit (`@TransactionalEventListener(AFTER_COMMIT)`),
  así que un fallo externo no revierte un trámite confirmado.

## Consecuencias

- **Positivas:**
  - Los límites se pueden comprobar con una búsqueda de imports: ningún módulo importa la
    `infrastructure` de otro.
  - Cada caso de uso se prueba con dobles de sus puertos.
  - Los invariantes se garantizan con restricciones y transacciones de PostgreSQL, no con
    coordinación distribuida.
- **Negativas:**
  - El backend se despliega y escala como una unidad.
  - Un error de un módulo puede afectar al proceso completo.
  - Los límites dependen de disciplina y revisión de código.
- **Evolución:** como cada módulo ya tiene esquema propio y API pública, extraerlo como servicio
  implicaría reemplazar las llamadas a su API por llamadas remotas y mover su esquema, sin tocar las
  tablas de los demás.
