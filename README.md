# Clínica Piedra Azul — Microservicios

Implementación de dos microservicios basada en el sistema de gestión de citas médicas del proyecto de curso.

---

## Arquitectura General

```
┌─────────────────────┐         ┌─────────────────────┐
│   pacientes-service  │         │    citas-service     │
│      Puerto 8081     │         │      Puerto 8080     │
│                     │         │                     │
│  GET  /api/pacientes │         │  GET  /api/citas    │
│  POST /api/pacientes │         │  POST /api/citas    │
│  GET  /api/pacientes/│         │  GET  /api/citas/   │
│       {id}          │         │       paciente/{id} │
└─────────────────────┘         └─────────────────────┘
```

---

## Parte 1 — Comunicación Síncrona (REST/HTTP)

### Carpeta: `pacientes-service/` y `citas-service/`

### Cómo funciona

Cuando `citas-service` necesita datos de un paciente, hace una llamada HTTP directa a `pacientes-service` y **espera la respuesta** antes de continuar.

```
Cliente                citas-service           pacientes-service
   │                        │                        │
   │  POST /api/citas        │                        │
   │───────────────────────►│                        │
   │                        │  GET /api/pacientes/3  │
   │                        │───────────────────────►│
   │                        │◄───────────────────────│
   │                        │   {id:3, nombres:...}  │
   │◄───────────────────────│                        │
   │   {cita creada +       │                        │
   │    datos paciente}     │
```

### Características
- **Sencillo** de implementar y depurar
- Respuesta **inmediata y completa**
- **Acoplamiento temporal**: si `pacientes-service` cae, `citas-service` también falla
- Tecnología: `RestTemplate` de Spring

### Endpoints Síncrono

**pacientes-service (8081)**
```
GET    http://localhost:8081/api/pacientes           # Listar todos
GET    http://localhost:8081/api/pacientes/1         # Buscar por id
GET    http://localhost:8081/api/pacientes/dni/1234  # Buscar por DNI
POST   http://localhost:8081/api/pacientes           # Registrar
PUT    http://localhost:8081/api/pacientes/1         # Actualizar
DELETE http://localhost:8081/api/pacientes/1         # Eliminar
```

**citas-service (8080)**
```
GET    http://localhost:8080/api/citas               # Listar todas
GET    http://localhost:8080/api/citas/1             # Buscar por id
GET    http://localhost:8080/api/citas/paciente/1    # Citas de un paciente
POST   http://localhost:8080/api/citas               # Agendar cita
PATCH  http://localhost:8080/api/citas/1/estado?estado=CONFIRMADA
DELETE http://localhost:8080/api/citas/1             # Cancelar
```

**Body para agendar cita (POST /api/citas)**
```json
{
  "pacienteId": 1,
  "fechaHora": "2025-07-15T09:00:00",
  "motivo": "Consulta de seguimiento"
}
```

---

## Parte 2 — Comunicación Asíncrona (RabbitMQ)

### Carpeta: `async-version/`

### Cómo funciona

Los microservicios se comunican mediante **eventos** publicados en RabbitMQ. Nadie espera respuesta del otro.

```
pacientes-service-async        RabbitMQ             citas-service-async
         │                    [citas.exchange]              │
         │                         │                        │
         │  Registra paciente      │                        │
         │──paciente.registrado───►│───────────────────────►│
         │                         │                   Actualiza caché
         │                         │                        │
         │                         │◄──cita.agendada────────│
         │  Envía email simulado◄──│                        │
         │                         │
```

### Flujo completo de agendar cita (asíncrono)

1. **Primero** registrar el paciente en `pacientes-service-async`
   - Esto publica evento `PACIENTE_REGISTRADO` en RabbitMQ
   - `citas-service-async` lo recibe y guarda los datos en su **caché local**

2. **Luego** agendar la cita en `citas-service-async`
   - Lee datos del paciente desde la **caché local** (sin llamada HTTP)
   - Guarda la cita en BD
   - Publica evento `CITA_AGENDADA` en RabbitMQ
   - Responde **inmediatamente** al cliente
   - En paralelo: `pacientes-service-async` recibe el evento y puede enviar email

### Características
- **Desacoplamiento total**: cada servicio funciona independientemente
- **Alta disponibilidad**: si un servicio cae, los mensajes se acumulan y procesan al volver
- **Más complejo**: requiere RabbitMQ y gestión de caché local
- Tecnología: `spring-boot-starter-amqp` + `RabbitTemplate` + `@RabbitListener`

### Exchanges, Queues y Routing Keys

```
Exchange: citas.exchange (TopicExchange)
│
├── paciente.registrado → cita.agendada.queue (consumida por citas-service)
├── cita.agendada       → cita.agendada.queue (consumida por pacientes-service)
└── cita.cancelada      → cita.cancelada.queue
```

---

## Comparativa

| Aspecto | Síncrona (REST) | Asíncrona (RabbitMQ) |
|---|---|---|
| Acoplamiento | Alto (temporal) | Bajo |
| Complejidad | Baja | Media-Alta |
| Latencia respuesta | Mayor | Menor |
| Tolerancia a fallos | Baja | Alta |
| Consistencia datos | Inmediata | Eventual |
| Depuración | Fácil | Requiere observabilidad |

---

## Ejecución

### Requisitos
- Java 21
- Maven 3.9+
- Docker y Docker Compose (para RabbitMQ)

### Versión Síncrona

```bash
# Terminal 1 — pacientes-service
cd pacientes-service
mvn spring-boot:run

# Terminal 2 — citas-service
cd citas-service
mvn spring-boot:run
```

### Versión Asíncrona

```bash
# 1. Levantar RabbitMQ
docker run -d --name rabbitmq \
  -p 5672:5672 -p 15672:15672 \
  rabbitmq:3.13-management

# 2. Terminal 1 — pacientes-service-async
cd async-version/pacientes-service-async
mvn spring-boot:run

# 3. Terminal 2 — citas-service-async
cd async-version/citas-service-async
mvn spring-boot:run

# RabbitMQ Management UI: http://localhost:15672 (guest/guest)
```

### Con Docker Compose (todo junto)

```bash
docker-compose up
```

---

## Estructura del Proyecto

```
piedra-azul-microservices/
│
├── pacientes-service/              ← Microservicio pacientes (síncrono)
│   └── src/main/java/com/piedraazul/pacientes/
│       ├── entity/Paciente.java
│       ├── repository/PacienteRepository.java
│       ├── service/PacienteService.java
│       ├── controller/PacienteController.java
│       └── dto/PacienteDTO.java
│
├── citas-service/                  ← Microservicio citas (síncrono)
│   └── src/main/java/com/piedraazul/citas/
│       ├── entity/Cita.java
│       ├── repository/CitaRepository.java
│       ├── service/CitaService.java
│       ├── controller/CitaController.java
│       ├── client/PacienteClient.java    ← RestTemplate (llamada síncrona)
│       └── config/RestTemplateConfig.java
│
├── async-version/
│   ├── pacientes-service-async/    ← Pacientes con RabbitMQ
│   │   └── messaging/
│   │       ├── PacientePublisher.java   ← Publica PACIENTE_REGISTRADO
│   │       └── CitaListener.java        ← Consume CITA_AGENDADA
│   │
│   └── citas-service-async/        ← Citas con RabbitMQ
│       ├── messaging/
│       │   ├── CitaPublisher.java       ← Publica CITA_AGENDADA
│       │   └── PacienteListener.java    ← Consume PACIENTE_REGISTRADO
│       ├── entity/PacienteCacheEntry.java  ← Caché local de pacientes
│       └── config/RabbitMQConfig.java
│
└── docker-compose.yml
```
