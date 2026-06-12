# Policy Service — Microservicio Reactivo de Gestión de Pólizas

Microservicio reactivo de extremo a extremo para la gestión de pólizas de seguros, construido con Spring WebFlux y Spring Data R2DBC sobre H2. Aplica Arquitectura Hexagonal, principios SOLID y programación funcional en todos los flujos.

## Arquitectura

Arquitectura Hexagonal (Ports & Adapters) adaptada al flujo reactivo. El dominio no conoce Spring ni R2DBC; los contratos asíncronos (`Mono`/`Flux`) son parte explícita de los puertos.

```
src/main/java/com/seguros/policy/
├── PolicyServiceApplication.java
├── domain/                        Núcleo de negocio (sin dependencias de infraestructura)
│   ├── model/                     Policy (record), PolicyStatus, CoverageType
│   ├── exception/                 PolicyNotFoundException, PolicyAlreadyExistsException
│   └── port/                      PolicyUseCases (entrada), PolicyRepository (salida)
├── application/                   PolicyService: orquestación de casos de uso
└── infrastructure/
    ├── persistence/               PolicyEntity, PolicyR2dbcRepository, PolicyRepositoryAdapter
    └── web/                       PolicyController, GlobalExceptionHandler, DTOs
```

## Ejecución con Docker (recomendado)

Levanta la solución completa con un solo comando:

```bash
docker compose up --build
```

La API queda disponible en `http://localhost:8080`. Para detener:

```bash
docker compose down
```

Construcción manual de la imagen (multi-stage: Maven para compilar, JRE Alpine con usuario no root para ejecutar):

```bash
docker build -t policy-service:1.0.0 .
docker run -p 8080:8080 policy-service:1.0.0
```

La base H2 en memoria se crea al arrancar ejecutando `schema.sql` y se puebla con 3 pólizas de ejemplo desde `data.sql`.

## Tests y Cobertura

Ejecutar la suite completa (unitarias + integración) y generar el reporte de cobertura:

```bash
mvn clean verify
```

El reporte HTML de JaCoCo queda en:

```
target/site/jacoco/index.html
```

### Evidencia de ejecución

![Resultado de los tests](docs/evidencia-tests.png)

## API

Base path: `/api/v1/policies`

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| GET | `/api/v1/policies` | Lista todas las pólizas (filtro opcional `?status=`) | 200 |
| GET | `/api/v1/policies/stream` | Stream SSE de pólizas (Flux puro, sin envelope) | 200 |
| GET | `/api/v1/policies/{id}` | Obtiene una póliza por id | 200 / 404 |
| POST | `/api/v1/policies` | Crea una póliza | 201 / 400 / 409 |
| PUT | `/api/v1/policies/{id}` | Actualiza una póliza | 200 / 400 / 404 |
| PATCH | `/api/v1/policies/{id}/cancel` | Cancela una póliza (transición de negocio) | 200 / 404 |
| DELETE | `/api/v1/policies/{id}` | Elimina una póliza | 200 / 404 |

Valores permitidos: `coverageType` ∈ LIFE, AUTO, HEALTH, HOME — `status` ∈ ACTIVE, CANCELLED, EXPIRED.

### Formato estandarizado de respuesta

Todas las respuestas (excepto el stream SSE) usan el envelope `ApiResponse<T>`.

Éxito:

```json
{
  "success": true,
  "message": "Póliza encontrada",
  "data": {
    "id": 1,
    "policyNumber": "POL-2026-0001",
    "insuredName": "Juan Marquina Ventura",
    "insuredDocument": "70037932",
    "coverageType": "AUTO",
    "premium": 1250.00,
    "startDate": "2026-01-01",
    "endDate": "2026-12-31",
    "status": "ACTIVE",
    "inForce": true
  },
  "timestamp": "2026-06-12T16:30:00Z"
}
```

Error:

```json
{
  "success": false,
  "message": "Póliza no encontrada con id: 999",
  "data": {
    "status": 404,
    "error": "Not Found",
    "path": "/api/v1/policies/999"
  },
  "timestamp": "2026-06-12T16:30:00Z"
}
```

### Colección Postman

Importar `postman/policy-service.postman_collection.json` (11 requests: CRUD completo + casos de error 400/404/409, con variable `baseUrl` preconfigurada).
