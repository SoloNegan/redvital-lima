# RedVital Lima

**DataMédica** · Plataforma web para que el MINSA y las DIRIS monitoreen las obras de infraestructura hospitalaria de Lima Metropolitana. Calcula un **índice de afectación** por hospital, genera el **ranking** de prioridad, emite **alertas** cuando una obra se paraliza o se retrasa y **recomienda** qué hospital intervenir primero.

Trabajo Final del curso **1ASI0771 Diseño y Patrones de Software** (UPC, ciclo 202620, NRC 16684) — Prof. Walter Juan Requejo Chaname.

| Integrante | Código |
|---|---|
| Gloria Stefany Accostupa Fernandez (líder) | U20251D751 |
| Jorge Angelino Ramírez | U202510657 |
| Matías Denzel Gabriel Huertas Palma | U202511791 |
| Jean Franco Medina Mamani | U202516353 |
| Darwyn Jossue Paredes Guerrero | U202511483 |

---

## Índice de afectación

```
IA = 0.35·R + 0.25·D + 0.25·T + 0.15·E        (0 – 100)
```

| Variable | Significado | Normalización |
|---|---|---|
| **R** | Días de retraso frente al cronograma | días / 180 × 100 (tope 100) |
| **D** | Desviación presupuestal | \|% ejecución presupuestal − % avance físico\| |
| **T** | Días detenida en un trámite administrativo | días / 90 × 100 (tope 100) |
| **E** | Etapa del expediente | 100 si está paralizada; si no, el peso de la etapa |

Semáforo: **crítico ≥ 75** · **moderado 40 – 74** · **bajo < 40**. El índice de un hospital es el de su obra más afectada.

## Arquitectura

Monolito modular organizado por *bounded contexts* (DDD), cada uno con sus capas **domain / application / interfaces / infrastructure**:

```
backend/src/main/java/com/datamedica/redvital
├── obras/        Gestión de Obras y Expedientes  (Obra = aggregate root, Hospital, etapas, presupuesto, mantenimiento, evidencias)
├── evaluacion/   Evaluación y Priorización       (IEstrategiaIndice, IndicePonderado, CalculadoraIndice, ranking, recomendaciones)
├── alertas/      Monitoreo y Alertas             (ServicioAlertas = observador, Alerta, NotificacionClient)
├── iam/          Identidad y Acceso              (Usuario, roles RBAC, JWT, BCrypt)
└── shared/       Excepciones de dominio, Problem Details (RFC 9457), OpenAPI, datos iniciales
```

### Patrones aplicados

| Patrón | Dónde |
|---|---|
| **Strategy** | `IEstrategiaIndice` → `IndicePonderado`; `CalculadoraIndice` delega el cálculo y permite cambiar la fórmula en tiempo de ejecución |
| **Observer** | `Obra` (sujeto) notifica a `ObservadorObra`; `ServicioAlertas` recalcula el índice y genera la alerta |
| **MVC / REST** | Controladores REST + recursos (DTO) + *assemblers* |
| **Repository** | Puertos del dominio (`IObraRepository`, `IHospitalRepository`, `IAlertaRepository`) implementados con Spring Data JPA |
| **ORM** | JPA / Hibernate: aggregate `Obra` con *value objects* embebidos (`Presupuesto`, `EntidadResponsable`) |
| **Anti-Corruption Layer** | `IndicadoresObraMapper` traduce una `Obra` a los indicadores del contexto de evaluación |
| **Adapter** | `AlmacenamientoEvidenciasLocal` (disco) y `NotificacionLogClient`, reemplazables por S3 / correo |

## Endpoints (`/api/v1`)

| Método | Ruta | HU |
|---|---|---|
| POST | `/auth/login` | RNF08 |
| GET | `/hospitales` · `/hospitales/{hospitalId}` | HU03, HU13 |
| GET · POST | `/obras` | HU01 |
| GET · PUT | `/obras/{obraId}` | HU08, HU09 |
| PATCH | `/obras/{obraId}/estado` (dispara el Observer) | HU04 |
| PUT | `/obras/{obraId}/entidad-responsable` | HU07 |
| GET · POST | `/obras/{obraId}/expediente/etapas` | HU05 |
| GET · PUT | `/obras/{obraId}/presupuesto` | HU06 |
| GET · POST | `/obras/{obraId}/mantenimientos` | HU10 |
| GET · POST | `/obras/{obraId}/evidencias` (multipart, máx. 10 MB) | HU11 |
| GET | `/hospitales/{hospitalId}/indice` | HU02 |
| GET | `/ranking?diris=` | HU03 |
| GET · PATCH | `/alertas?estado=pendiente\|revisada` · `/alertas/{alertaId}` | HU04 |
| GET | `/recomendaciones?limite=` | HU12 |

Errores en formato **Problem Details** (400, 401, 403, 404, 409, 413). Las creaciones responden **201 + Location**. Documentación interactiva en **`/swagger-ui.html`**.

## Cómo ejecutarlo

### Backend (Java 17 + Maven)

```bash
cd backend
mvn spring-boot:run
```

Arranca en `http://localhost:8080` con H2 en memoria y carga 14 hospitales, 14 obras y sus alertas iniciales.

Usuarios de demostración:

| Correo | Contraseña | Rol |
|---|---|---|
| admin@redvital.pe | RedVital2025! | ADMINISTRADOR |
| diris.centro@redvital.pe | RedVital2025! | FUNCIONARIO_DIRIS |

Con PostgreSQL: `docker compose up --build` (perfil `postgres`). En producción defina `JWT_SECRET`, `DB_URL`, `DB_USER` y `DB_PASSWORD`.

### Frontend (React 19 + TypeScript + Vite + Tailwind)

```bash
cd frontend
npm install
npm run dev
```

Abre `http://localhost:5173`. Con el backend encendido, inicia sesión y consume la API (el proxy de Vite redirige `/api` al puerto 8080). Sin backend, la opción **"Ver demostración sin conexión"** usa los datos locales del prototipo.

## Pruebas

```bash
cd backend
mvn verify
```

- **Unitarias (JUnit 5):** fórmula del índice, umbrales del semáforo, cambio de estrategia y reglas del aggregate `Obra`.
- **Aceptación (Cucumber, Gherkin en español):** `src/test/resources/features` — HU02 índice de afectación, HU03 ranking, HU04 alertas.
- **Integración (MockMvc + H2):** login JWT, 401/403/404/409, RBAC, registro de obras, Observer → alertas, expediente, presupuesto, mantenimiento y evidencias.

El pipeline de **GitHub Actions** (`.github/workflows/ci.yml`) compila y prueba el backend y construye el frontend en cada *push*.

## Prototipo

Diseño en Figma Make (DataMédica – RedVital Lima): dashboard con mapa de Lima y ranking, bandeja de obras, expediente técnico y centro de alertas.
