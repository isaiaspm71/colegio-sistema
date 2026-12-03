# Colegio San Ramón Nonato · Sistema de Gestión Escolar

Proyecto final — Isaías Alexander Pérez Montero (2024-0010) — **Java · Web · Spring Boot · Microservicios · SQL con Stored Procedures · API de geolocalización · Asistente con IA**

## Arquitectura

```
                    ┌────────────────────┐
   Navegador ─────► │ portal-web  :8080  │  (HTML + JS + Leaflet)
                    └─────────┬──────────┘
        ┌─────────────────────┼──────────────────────┐
        ▼                     ▼                      ▼
┌──────────────┐     ┌────────────────┐     ┌──────────────────┐
│ academico    │◄────│ asistente :8083│────►│ recintos  :8082  │
│ service :8081│     │  (IA / Claude) │     │ (geolocalización)│
└──────┬───────┘     └────────────────┘     └────────┬─────────┘
       ▼                                              ▼
 MySQL colegio_academico                      MySQL colegio_recintos
   (stored procedures)                          (stored procedures)
```

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `portal-web` | 8080 | Interfaz web |
| `academico-service` | 8081 | Estudiantes, materias, notas, anuncios, procesos institucionales |
| `recintos-service` | 8082 | Recintos, aulas y **API de geolocalización** |
| `asistente-service` | 8083 | **Módulo de IA**: responde preguntas con datos reales del colegio |

Cada microservicio tiene **su propia base de datos** y todo el acceso a datos se hace con **stored procedures** (`CALL sp_...`), ver `database/`.

> **Usas VS Code?** Sigue la guía paso a paso en `docs/GUIA_VSCODE.md`.

## Requisitos
- JDK 17 o superior
- Maven 3.9+
- MySQL 8 (o Docker, que es lo más fácil)

## Cómo ejecutar

**1. Base de datos** (crea las dos BD, tablas, stored procedures y datos de prueba):
```bash
docker compose up -d
```
Sin Docker: ejecuta `database/01_academico.sql` y `database/02_recintos.sql` en tu MySQL
(`mysql -u root -p < database/01_academico.sql`). Si tu usuario/clave no son `root` / `colegio123`, define `DB_USER` y `DB_PASSWORD`.

**2. Compilar y arrancar todo**
- Windows: doble clic a `iniciar-todo.bat`
- Linux/Mac: `./iniciar-todo.sh`

O manualmente, en 4 terminales: `cd <servicio>` y `mvn spring-boot:run`.

**3. Abrir** http://localhost:8080

## Asistente con IA (opcional pero recomendado)
Por defecto funciona en *modo local* (reglas sobre los datos reales). Para usar IA generativa (Claude):
```bash
# Linux/Mac
export ANTHROPIC_API_KEY=tu_clave
# Windows (PowerShell)
$env:ANTHROPIC_API_KEY="tu_clave"
```
Reinicia `asistente-service`. La pestaña «Asistente IA» mostrará 🟢 *IA generativa*.
El asistente consulta los otros microservicios, arma el contexto (procesos, anuncios, recintos, notas del estudiante si da su matrícula) y se lo entrega al modelo con la instrucción de **responder solo con esa información**.

## Endpoints principales
| Método | Ruta | Descripción |
|---|---|---|
| GET/POST/PUT/DELETE | `:8081/api/estudiantes` | CRUD estudiantes (`/matricula/{m}` para buscar) |
| GET/POST/PUT/DELETE | `:8081/api/materias` · `/anuncios` · `/procesos` | CRUD |
| GET/POST | `:8081/api/notas` · `/notas/estudiante/{id}` · `/notas/estudiante/{id}/promedio` | Notas |
| PUT/DELETE | `:8081/api/notas/{id}` | Editar / eliminar nota |
| GET/POST/PUT/DELETE | `:8082/api/recintos` · `/aulas` | CRUD recintos y aulas |
| GET | `:8082/api/geo/cercanos?lat=..&lng=..&radioKm=..` | Recintos por distancia (Haversine en MySQL) |
| GET | `:8082/api/geo/aulas/{id}` | Ubicación exacta de un aula + enlace OpenStreetMap |
| POST | `:8083/api/asistente/preguntar` | `{ "pregunta": "...", "matricula": "2025-0001" }` |
| GET | `:8083/api/asistente/estado` | Modo del asistente (claude / local) |

Prueba rápida:
```bash
curl http://localhost:8082/api/geo/cercanos?lat=18.5\&lng=-69.9\&radioKm=100
curl -X POST http://localhost:8083/api/asistente/preguntar -H "Content-Type: application/json" \
     -d '{"pregunta":"¿Cuáles son mis notas?","matricula":"2025-0001"}'
```

## Solución de problemas
- **`Communications link failure`**: MySQL no está arriba (`docker compose ps`) o el puerto 3306 está ocupado.
- **`Access denied`**: define `DB_USER` y `DB_PASSWORD` con tus credenciales.
- **El portal carga pero no muestra datos**: confirma que los puertos 8081–8083 están activos.
- **Puerto ocupado**: cambia `server.port` en el `application.yml` del servicio (y la constante correspondiente en `portal-web/.../index.html`).
