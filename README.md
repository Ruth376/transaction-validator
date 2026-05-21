# Transaction Validator

Microservicio financiero de validación de transacciones con reglas básicas de prevención de fraude.

## Requisitos

- Java 17+
- Maven (incluido via wrapper `mvnw`)

## Levantar el proyecto

```bash
./mvnw spring-boot:run
```

En Windows:

```bash
mvnw.cmd spring-boot:run
```

El servidor inicia en `http://localhost:8080`.

## Endpoints

### Crear transacción

```
POST /api/transactions
Content-Type: application/json

{
  "accountId": "cuenta-123",
  "amount": 500.00
}
```

**Respuesta `201 Created`:**

```json
{
  "id": "a1b2c3...",
  "accountId": "cuenta-123",
  "amount": 500.00,
  "status": "APPROVED",
  "createdAt": "2026-05-21T09:00:00"
}
```

Si la transacción es rechazada, el campo `rejectionReason` aparece en la respuesta:

```json
{
  "id": "d4e5f6...",
  "accountId": "cuenta-123",
  "amount": 15000.00,
  "status": "REJECTED",
  "rejectionReason": "Amount exceeds maximum allowed limit",
  "createdAt": "2026-05-21T09:01:00"
}
```

### Historial de una cuenta

```
GET /api/accounts/{accountId}/transactions
```

Retorna todas las transacciones (aprobadas y rechazadas) ordenadas de más reciente a más antigua. Lista vacía `[]` si la cuenta no tiene historial.

## Reglas de negocio

| Regla | Condición | Motivo de rechazo |
|---|---|---|
| Monto máximo | `amount > 10.000` | `Amount exceeds maximum allowed limit` |
| Frecuencia | Más de 3 transacciones en 2 minutos para el mismo `accountId` | `Transaction frequency limit exceeded` |

## Base de datos

Utiliza H2 en memoria. La consola web está disponible mientras el servidor corre:

```
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:transactiondb
Usuario:  sa
Password: (vacío)
```

## Ejecutar tests

```bash
./mvnw test
```

## Arquitectura

El proyecto sigue **arquitectura hexagonal** (ports & adapters):

```
domain/        → Entidades y reglas de negocio (sin dependencias de framework)
application/   → Casos de uso e interfaces de puertos
infrastructure/→ Adaptadores REST (entrada) y JPA/H2 (salida)
```
