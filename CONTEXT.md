# Contexto del proyecto — Student Performance Predictor

> Documento local para reanudar sesiones con poco contexto.
> Última actualización: 2026-12-10.
> Rama: `dev-raul`. Último commit: `0bd5fe7`.
> Estado: Prácticas 6, 7, 8 y 9 completas. Repository, Strategy, Observer,
> Decorator, Adapter, Factory, Facade y Singleton implementados. 150 pruebas
> unitarias obligatorias añadidas. Cambios sin commit.

## 1. Objetivo y stack

Ejemplo didáctico de arquitectura por capas y microservicios:

- Java sirve el frontend y expone la API de estudiantes/asignaturas.
- Python calcula predicciones ficticias de notas.
- Python genera informes académicos en CSV y JSON.
- MySQL persiste estudiantes, asignaturas y matrículas.
- Java integra el servicio de informes mediante Adapter, Factory, Facade y
  Decorator.

| Componente | Tecnología | Puerto | Rol |
| --- | --- | --- | --- |
| Frontend + API Java | `HttpServer`, Gson, JDBC | `8080` | UI, CRUD y orquestación |
| Predicción | FastAPI | `8000` | `POST /predict` |
| Informes | FastAPI | `8001` | `POST /reports/{format}` |
| MySQL | MySQL 8.4 | `3306` | Persistencia |

Flujo: navegador → Java `:8080` (datos, informes y predicciones); Java → Python
`:8000` para predicciones y `:8001` para informes.

## 2. Archivos clave

- `README.md`: documentación completa, contrato REST y ejecución.
- `compose.yaml`: MySQL, predicción, informes y Java.
- `db/init/01-schema.sql`: esquema de las tablas de MySQL.
- `db/init/02-seed.sql`: datos de prueba iniciales.
- `requests.http`: ejemplos manuales de todos los endpoints.
- `java-api/src/main/java/edu/example/studentperformance/`:
  - `Main.java`: composición de dependencias y rutas HTTP.
  - `StudentController.java`: CRUD y `GET /students/{id}/report`.
  - `StudentService.java`, `StudentRepository.java`: lógica y persistencia.
  - `Database.java`: creación de tablas y migración idempotente.
  - `Enrollment.java`, `Student.java`, `Subject.java`: dominio.
  - Adapter de informes: `ReportGenerator`, `PythonReportAdapter`, `ReportClient`,
    `AcademicReport`, `ReportRecord`, `ReportResult`, `ReportFormat`.
  - Decorator de informes: `ReportExtras`, `ReportStatistics`, `ReportPrediction`,
    `ReportPerformanceSummary`, `ReportExtra`, `ReportDecorator`,
    `StatisticsReportDecorator`, `PredictionReportDecorator`,
    `PerformanceSummaryReportDecorator`, `ReportDecoratorFactory`,
    `PredictionProvider`.
  - Predicción: `PredictionClient`, `PredictionService`, `PredictionController`,
    `PredictionResult` (proxy Java → Python con estrategia).
  - Observer: `AcademicEvent`, `AcademicEventType`, `AcademicObserver`,
    `AcademicEventPublisher`, `EnrollmentEventDetector`, `Notification`,
    `NotificationObserver`, `NotificationRepository`, `NotificationService`,
    `NotificationController`, `ActivityLogEntry`, `ActivityLogObserver`,
    `ActivityLogRepository`.
  - Repositorios en memoria para pruebas: `InMemoryStudentRepository`,
    `InMemorySubjectRepository`, `InMemoryCourseRepository`,
    `InMemoryEnrollmentRepository`.
- `java-api/src/test/java/edu/example/studentperformance/`: pruebas de la
  Práctica 9 (`SystemEntitiesTest`, `RepositoryContractsTest`,
  `BusinessLogicMockitoTest`, `DesignPatternsTest`, `ObserverPublishingTest`,
  `ReportDecoratorsP9Test`) junto a las pruebas existentes.
- `java-api/src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`:
  `mock-maker-subclass` para evitar el auto-attach de Mockito en JDK 24.
- `java-api/pom.xml`: JUnit 5 y Mockito 5.14.2 en scope `test`.
- `python-api/app/`: predicción (`main.py`, `predictor/predictor_subject.py`).
  `predictor/strategies.py`: patrón Strategy (`basic`, `difficulty`, `historical`)
  con selector separado de los algoritmos y validación de horas no negativas.
- `python-api/tests/test_strategies.py`: tests unitarios existentes de las
  estrategias.
- `python-api/tests/test_practice9_predictor.py`: 25 pruebas Pytest de las
  estrategias, con pruebas parametrizadas.
- `python-api/requirements-dev.txt`: `pytest==8.4.2`.
- `report-api/`: microservicio independiente de informes.
  - `app/main.py`: endpoint y `GET /health`.
  - `app/models.py`: modelos Pydantic, incluidos `study_hours` y los extras
    `statistics`, `predictions` y `summary`.
  - `app/report_builder.py`: generación CSV/JSON con `study_hours` y extras
    opcionales.
  - `tests/test_report_builder.py`: tests unitarios del informe básico y extras.
  - `tests/test_practice9_reports.py`: 20 pruebas Pytest de informes CSV/JSON.
  - `requirements-dev.txt`: `pytest==8.4.2`.
- Frontend: `java-api/src/main/resources/static/` (`app.js`, `subject.js`, HTML y CSS).

Tablas MySQL adicionales del patrón Observer: `notifications` y `activity_log`.
Se crean de forma idempotente desde `Database.initializeSchema()` y en
`db/init/01-schema.sql`; no se modifican las tablas académicas existentes.

## 3. Modelo de datos

- `Student`: `id`, `name`, `studyHours`, `enrollments`.
- `Enrollment`: `subjectId`, `studyHours`, `course`, `academicYear`, `grade`.
- `Subject`: `id`, `name`, `difficulty`.

Tablas MySQL: `students`, `subjects`, `courses`, `enrollments`, creadas por `db/init/01-schema.sql`.
La tabla `enrollments` tiene claves foráneas con `ON DELETE CASCADE` (y `ON DELETE RESTRICT` para el curso).

Dificultad canónica en BD, Java, Python y API: `EASY`, `MEDIUM`, `HARD`.
La UI muestra etiquetas en español (`Fácil`, `Media`, `Difícil`) sin cambiar los valores.

Fórmula de predicción:

```text
max(0, min(10, study_hours * 0.15 * factor))
factor: EASY=1.2, MEDIUM=1.0, HARD=0.8
```

## 4. Patrón Adapter (informes)

- `ReportGenerator`: interfaz estable que consume el backend.
- `PythonReportAdapter`: implementa la interfaz y transforma Java → Python.
- `ReportClient`: único punto que conoce la URL y el JSON de Python.
- `AcademicReportFacade`: construye `AcademicReport` desde `Student` y `Subject`,
  aplica los decoradores seleccionados y delega en `ReportGenerator`.
- `StudentController` depende de `AcademicReportFacade`, no de `ReportClient`.

Mapeo Adapter:

| Java (`AcademicReport`/`ReportRecord`) | Python (`ReportRequest`/`ReportRecord`) |
| --- | --- |
| `studentId` | `student` |
| `studentName` | `name` |
| `academicYear` | `academic_year` |
| `subject` | `subject` |
| `course` | `course` |
| `academicYear` | `academic_year` (registro) |
| `grade` | `score` |
| `studyHours` | `study_hours` |
| `ReportExtras` | `statistics` / `predictions` / `summary` |

## 4.1 Patrón Decorator (informes)

- `AcademicReport` incorpora `ReportExtras` con las secciones opcionales.
- `ReportDecorator` envuelve otro `AcademicReport` y delega los datos básicos.
- Decoradores concretos:
  - `StatisticsReportDecorator`: total, aprobadas, suspensas y media (solo notas).
  - `PredictionReportDecorator`: predicciones del curso más reciente; usa
    `PredictionProvider`/`PredictionService` y la estrategia `difficulty`.
  - `PerformanceSummaryReportDecorator`: mejor/peor asignatura y número de cursos;
    añade mensaje cuando faltan notas.
- `ReportDecoratorFactory` aplica la cadena de decoradores según los extras
  solicitados; no hay una clase por combinación.
- `PythonReportAdapter` transforma los extras a `statistics`, `predictions` y
  `summary`; `report-api` los renderiza.
- Si falla la predicción, el informe se genera igualmente con un mensaje en esa
  sección.

## 5. Contratos HTTP

Java:

- `GET /students`, `GET /students/{id}`, `POST /students`, `PUT /students/{id}`, `DELETE /students/{id}`.
- `GET /students/{id}/report?format=csv|json&decorators=statistics,predictions,summary`
  → descarga con `Content-Disposition`; los decoradores son opcionales y combinables.
- `POST /api/predict` → predicción (Java reúne horas, dificultad e historial y llama a Python).
- `GET /api/subjects`, `POST /api/subjects` (`difficulty`: `EASY|MEDIUM|HARD`).
- `GET /api/notifications` → notificaciones académicas de más reciente a más antigua.
- `GET /subjects` → vista web.
- Errores: `400` entrada inválida, `404` no encontrado, `405` método no permitido,
  `503` microservicio Python no disponible.

Predicción Java (`:8080`):

```json
POST /api/predict
{"studentId": 2, "subjectId": 1, "courseId": 1, "strategy": "historical"}
→ {"predictedGrade": 3.85, "strategyUsed": "historical"}
```

Predicción Python (`:8000`), estrategia opcional (`basic`, `difficulty`, `historical`):

```json
POST /predict
{"study_hours": 5, "difficulty": "MEDIUM", "strategy": "difficulty", "historical_grades": [8.5]}
→ {"predicted_grade": 0.75, "strategy_used": "difficulty"}
```

Default: `difficulty`. La histórica calcula `0.6 * base_dificultad + 0.4 * media(historial)`
y, sin historial, usa `base_dificultad`. Estrategia inexistente → `400`.

Informes (`:8001`):

```json
POST /reports/csv|json
{
  "student": 1,
  "name": "Ana",
  "academic_year": "2025-2026",
  "records": [
    {"subject": "Algoritmos", "course": "1º", "academic_year": "2025-2026", "score": 8.5, "study_hours": 12}
  ]
}
→ {"filename": "report_1.csv", "media_type": "...", "content": "..."}
```

Informe decorado (`:8080`):

```text
GET /students/1/report?format=json&decorators=statistics,predictions,summary
→ JSON con "statistics", "predictions" y "summary" además de los datos básicos
```

Los extras son opcionales y combinables. Valores admitidos: `statistics`,
`predictions`, `summary`. Un valor desconocido devuelve `400`.

## 6. Ejecución

Docker (recomendado):

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f java-api
docker compose down
```

El esquema y los datos de prueba se cargan desde `db/init/` la primera vez que se
crea el volumen `mysql-data`. Para reinicializar desde cero (destructivo):
`docker compose down -v` y después `docker compose up --build -d`.

URLs: <http://localhost:8080>, <http://localhost:8000/docs>, <http://localhost:8001/docs>.

Local:

```bash
cd python-api && python -m uvicorn app.main:app --reload --port 8000
cd report-api && python -m uvicorn app.main:app --reload --port 8001
cd java-api && mvn compile exec:java
```

Variables relevantes en Docker: `REPORT_SERVICE_URL`, `PREDICTION_SERVICE_URL`,
`DB_URL`, `DB_USER`, `DB_PASSWORD`. Por defecto en local:
`http://localhost:8001`, `http://localhost:8000`,
`jdbc:mysql://localhost:3306/studentdb`, `app`, `app`.
En Docker, `PREDICTION_SERVICE_URL` apunta a `http://python-service:8000`.

## 7. Verificación realizada

- `docker compose up --build -d`: los 4 servicios arrancan; Java espera a MySQL y a reportes.
- Compilación Java correcta con Maven y Java 21.
- `cd report-api && python -m unittest discover -s tests -v`: 8 tests OK
  (informe básico y extras).
- `POST /predict` con 5 horas y `MEDIUM`: `{"predicted_grade":0.75,"strategy_used":"difficulty"}`.
- Predicción por asignatura con 12 horas y `MEDIUM`: `1.8`.
- Tests de estrategias: `cd python-api && python -m unittest discover -s tests -v`: 10 tests OK.
- Tests de Observer: `cd java-api && mvn test`: 9 tests OK (`EnrollmentEventDetectorTest` y `AcademicEventPublisherTest`).
- Tests de Decorator y Adapter: `cd java-api && mvn test`: 19 tests OK
  (`ReportDecoratorTest` y `PythonReportAdapterTest` incluidos).
- Smoke test Docker: `GET /api/notifications` → `200`; alta de matrícula con nota generó
  `ENROLLMENT_CREATED` + `GRADE_REGISTERED`; cambio de nota generó `GRADE_UPDATED`;
  operación inválida devolvió `400` sin crear notificación. Ambos observadores
  persistieron 3 filas en `notifications` y 3 en `activity_log`. Las notificaciones
  se conservaron tras reiniciar `java-api`.
- Demo visible: estudiante `Observer Demo` (id 6) con matrícula en `Algoritmos`
  (2025-2026), nota 7.5→8.5; deja 3 notificaciones y 3 filas de actividad.
- Vista `/notifications` y `notifications.js` sirven `200` desde Java.
- Informes CSV y JSON por Java: `200`, `Content-Disposition` correcto y contenido generado por Python.
- Formato inválido: `400`. Servicio de informes caído: `503`; predicciones siguen funcionando.
- Datos de prueba actuales: asignatura `Algoritmos` (id 1); estudiantes `Ana` (id 1),
  `Luis` (id 2), `Raúl` (id 3) y `Observer Demo` (id 6). Totales: 4 estudiantes,
  6 matrículas, 3 notificaciones y 3 filas de actividad.
- Práctica 9: `cd java-api && mvn test` → 124 tests OK (105 nuevos + 19 existentes).
- Práctica 9: `cd python-api && PYTHONPATH=. python -m pytest tests -q` → 40 passed
  (30 casos de las 25 funciones nuevas por parametrización + 10 existentes).
- Práctica 9: `cd report-api && PYTHONPATH=. python -m pytest tests -q` → 28 passed
  (20 nuevos + 8 existentes).
- Práctica 9: verificación de nombres con `C:/RaulTemp/opencode/check_p9_names.py`:
  105/105 Java, 25/25 predicciones y 20/20 informes; sin duplicados ni ausencias.
- Las 150 pruebas son unitarias: no necesitan MySQL, FastAPI ni Docker.

## 8. Particularidades del entorno

- `AGENTS.md` y `CONTEXT.md` están en `.gitignore`: son locales, no se comparten por Git.
- Maven no está en `PATH`. En este equipo:
  `JAVA_HOME="/c/Program Files/Apache NetBeans/jdk"` y
  `/c/Program Files/Apache NetBeans/java/maven/bin/mvn`.
- No hay `node` disponible; el JavaScript se revisa manualmente.
- `db/init/*.sql` solo se ejecutan con el volumen `mysql-data` vacío; para re-sembrar, `docker compose down -v`.
- El healthcheck de `report-service` usa `urllib` desde Python.

## 9. Pendientes

Las Prácticas 6, 7, 8 y 9 están completas. No quedan HU ni pruebas obligatorias
pendientes de implementación.

- Hacer commit de los cambios de las Prácticas 8 y 9 (solo si se solicita).
- Opcional: limpiar el estudiante `Observer Demo` (id 6) y sus filas de
  `notifications`/`activity_log`, y los datos de prueba seed (`Algoritmos`, `Ana`,
  `Luis`).
- Hecho (pendiente de commit): servicios `java-test`, `python-test` y
  `python-reports-test` con perfil `tests` en `compose.yaml`, y los tres comandos
  documentados en `README.md` (§9). Validado con `docker compose config`; los
  comandos Docker no se ejecutaron porque Docker Desktop no estaba iniciado.
  Las suites locales siguen en verde: Java 124, predicciones 40, informes 28.

## 10. Resumen de los enunciados (Prácticas 6, 7, 8 y 9)

> Enunciados originales:
>
> - `C:\Users\Raúl\Documents\Clase\ENX\Practica 6.pdf`
> - `C:\Users\Raúl\Documents\Clase\ENX\Practica 7.pdf`
> - `C:\Users\Raúl\Documents\Clase\ENX\Práctica 8 - Patrones de diseño 2.pdf`
> - `C:\Users\Raúl\Documents\Clase\ENX\Practica 9 - Pruebas unitarias.pdf`
>
> El modelo no puede leer PDFs directamente. El texto extraído con `pypdf`
> quedó en `C:/RaulTemp/opencode/txt/` (directorio temporal). Si desaparece,
> volver a extraerlo antes de continuar.

### 10.1 Práctica 6 — Análisis y definición de requisitos

Objetivo: ampliar Student Performance Predictor con gestión de asignaturas,
predicción por dificultad, matrícula de estudiantes y persistencia MySQL,
trabajando con Scrum.

- **HU-01 Gestión de asignaturas:** registrar y consultar asignaturas con nombre
  y dificultad (`Fácil`, `Media`, `Difícil`); solo se aceptan esos tres valores;
  la gestión se integra en la API REST de Java.
- **HU-02 Predicción según dificultad:** predicción individual por asignatura
  usando las horas de estudio de esa matrícula y un coeficiente (Fácil 1,2;
  Media 1,0; Difícil 0,8) sobre la fórmula existente, respetando los límites; el
  cálculo sigue en el microservicio Python y Java lo consume.
- **HU-03 Interfaz web de asignaturas:** formulario de alta con nombre y
  dificultad, listado de asignaturas y validación de campos obligatorios; la web
  usa la API REST de Java.
- **HU-04 Matrícula de estudiantes:** el formulario de estudiante permite
  seleccionar varias asignaturas, indicar horas de estudio no negativas por
  asignatura y consultarlas después.
- **HU-05 Persistencia MySQL:** sustituir el `HashMap` por MySQL en un contenedor
  Docker, guardar estudiantes, asignaturas y matrículas con sus horas; todo debe
  arrancar con `docker compose up --build` y los datos deben sobrevivir a
  reinicios.

### 10.2 Práctica 7 — Patrones de diseño

Objetivo: incorporar cursos académicos, historial de calificaciones y un
microservicio de informes, aplicando Singleton, Factory, Adapter y Facade.

- **HU-01 Cursos académicos:** entidad `Course` con id, nombre, fecha de inicio y
  fecha de fin; CRUD completo; sin duplicados; fin posterior a inicio; persistido
  en MySQL; integrado en API REST y web; no se puede borrar un curso con
  matrículas asociadas.
- **HU-02 Matrículas y notas históricas:** matrícula = estudiante + asignatura +
  curso + horas + nota opcional (0–10); se puede repetir asignatura en cursos
  distintos; no se duplica la matrícula en el mismo curso; se conservan las notas
  históricas; se puede consultar el historial; las predicciones siguen usando las
  horas de la matrícula correspondiente.
- **HU-03 Singleton:** clase `AppConfig` con instancia única, constructora privada
  y acceso global; centraliza la conexión MySQL y las URLs de los microservicios;
  los valores se leen de entorno o configuración.
- **HU-04 Abstracta + Factory:** `AcademicReport` abstracta, `CsvReport` y
  `JsonReport` concretas, y `ReportFactory` que crea el informe según el formato y
  gestiona formatos no admitidos; la generación real se delega a Python.
- **HU-05 Adapter + microservicio de informes:** nuevo microservicio FastAPI
  independiente que genera CSV/JSON; interfaz Java `ReportGenerator`; adaptador
  que transforma `studentId`/`enrollments`/`subject`/`course`/`grade` a
  `student`/`records`/`name`/`academic_year`/`score`; el microservicio se
  incorpora a Docker Compose.
- **HU-06 Facade:** `AcademicReportFacade` coordina repositorios, factoría y
  adaptador; el controlador solo llama a la fachada; existe endpoint REST y la web
  permite descargar CSV/JSON; se gestionan estudiante inexistente y errores.

### 10.3 Práctica 8 — Patrones de diseño 2

Objetivo: aplicar Repository, Strategy, Observer y Decorator manteniendo todas
las funcionalidades anteriores.

- **HU-01 Repository:** interfaz genérica `Repository<T, ID>` con crear, buscar
  por id, listar, actualizar y eliminar; repositorios para `Student`, `Subject`,
  `Course` y `Enrollment`; la lógica de negocio no ejecuta SQL; la web permite
  CRUD de estudiantes, asignaturas, cursos y matrículas/notas.
- **HU-02 Strategy:** contrato común de predicción y tres estrategias: básica
  (solo horas), dificultad (comportamiento actual) e histórica (horas +
  dificultad + notas previas, sin fallar si no hay historial); la selección queda
  separada de los algoritmos; Java indica la estrategia; la web permite elegirla y
  muestra la usada; por defecto `difficulty`; estrategia inexistente → error.
- **HU-03 Observer:** eventos académicos al registrar matrícula, registrar nota y
  modificar nota; cada evento con tipo, estudiante, descripción y fecha/hora; al
  menos dos observadores independientes, uno que persiste notificaciones en MySQL
  y otro que mantiene un historial de actividad; no se notifica si la operación
  falla; endpoint REST y sección web `Notifications` ordenada de más reciente a
  más antigua.
- **HU-04 Decorator:** el informe básico CSV/JSON se mantiene; decoradores
  combinables de estadísticas (total de matrículas, aprobadas, suspensas, media),
  predicciones (curso más reciente usando el microservicio Python) y resumen de
  rendimiento (mejor/peor asignatura, número de cursos); no se crean clases por
  cada combinación; la web permite activar/desactivar cada extra y descargar;
  Python sigue generando el contenido final y se mantienen Factory, Adapter y
  Facade.

### 10.4 Práctica 9 — Pruebas unitarias

Objetivo: añadir 150 pruebas unitarias con nombres obligatorios, sin depender de
MySQL ni de microservicios.

- **HT-01 Entidades (30):** constructores, setters y validación de `Student`,
  `Subject`, `Course`, `Enrollment` y `Difficulty`.
- **HT-02 Repositorios (24):** contrato CRUD con repositorios en memoria.
- **HT-03 Lógica de negocio (20):** servicios con Mockito.
- **HT-04 Patrones (12):** Singleton, Factory, Adapter y Facade.
- **HT-05 Observer (8):** publicación de eventos y observadores.
- **HT-06 Decorator (11):** estadísticas, predicciones, resumen y combinaciones.
- **HT-07 Predicciones Python (25):** estrategias y límites; al menos una
  parametrizada.
- **HT-08 Informes Python (20):** CSV/JSON, extras y `study_hours`.

## 11. Checklist de cumplimiento

### Práctica 6

| HU | Estado | Evidencia |
| --- | --- | --- |
| HU-01 Gestión de asignaturas | Cumple | `Subject.java`, `Difficulty.java`, `SubjectController.java`, `SubjectService.java`, `SubjectRepository.java` |
| HU-02 Predicción por dificultad | Cumple | `python-api/app/predictor/strategies.py`, `PredictionService.java`, `PredictionClient.java` |
| HU-03 Interfaz web de asignaturas | Cumple | `static/subject.html`, `static/subject.js` |
| HU-04 Matrícula de estudiantes | Cumple | `static/app.js` (filas de matrícula), `StudentService.java`, `EnrollmentRepository.java` |
| HU-05 Persistencia MySQL | Cumple | `db/init/01-schema.sql`, repositorios JDBC, `compose.yaml` |

### Práctica 7

| HU | Estado | Evidencia |
| --- | --- | --- |
| HU-01 Cursos académicos | Cumple | `Course.java`, `CourseController.java`, `CourseService.java`, `CourseRepository.java`, `static/courses.html`, `static/courses.js` |
| HU-02 Matrículas y notas históricas | Cumple | PK compuesta en `enrollments`, `EnrollmentRepository.java`, `EnrollmentService.java`, `static/app.js` |
| HU-03 Singleton | Cumple | `AppConfig.java` |
| HU-04 Abstracta + Factory | Cumple | `AcademicReport.java`, `CsvReport.java`, `JsonReport.java`, `ReportFactory.java` |
| HU-05 Adapter + microservicio informes | Cumple | `ReportGenerator.java`, `PythonReportAdapter.java`, `ReportClient.java`, `report-api/`, `compose.yaml` |
| HU-06 Facade + endpoint + web | Cumple | `AcademicReportFacade.java`, `GET /students/{id}/report` en `StudentController.java`, enlaces en `static/app.js` |

### Práctica 8

| HU | Estado | Evidencia / carencia |
| --- | --- | --- |
| HU-01 Repository | Cumple | `Repository.java`, `StudentRepository.java`, `SubjectRepository.java`, `CourseRepository.java`, `EnrollmentRepository.java`; controladores sin SQL; CRUD web (matrículas dentro del formulario de estudiante) |
| HU-02 Strategy | Cumple | `python-api/app/predictor/strategies.py`, `python-api/app/main.py`, `PredictionService.java`, selector `#prediction-strategy` en `static/index.html` y `static/app.js` |
| HU-03 Observer | Cumple | `AcademicObserver`, `AcademicEventPublisher`, `NotificationObserver`, `ActivityLogObserver`, `EnrollmentEventDetector`, `notifications`/`activity_log`, `GET /api/notifications`, `static/notifications.html` y `static/notifications.js` |
| HU-04 Decorator | Cumple | `ReportExtras`, `ReportDecorator`, `StatisticsReportDecorator`, `PredictionReportDecorator`, `PerformanceSummaryReportDecorator`, `ReportDecoratorFactory`, extras en `report-api`, controles de descarga en `static/app.js` |

### Práctica 9

| HT | Estado | Evidencia |
| --- | --- | --- |
| HT-01 Entidades (30) | Cumple | `SystemEntitiesTest.java`; validaciones en `Student`, `Subject`, `Course`, `Enrollment`, `Difficulty.from` |
| HT-02 Repositorios (24) | Cumple | `RepositoryContractsTest.java`; `InMemory*Repository` |
| HT-03 Lógica de negocio (20) | Cumple | `BusinessLogicMockitoTest.java` |
| HT-04 Singleton/Factory/Adapter/Facade (12) | Cumple | `DesignPatternsTest.java` |
| HT-05 Observer (8) | Cumple | `ObserverPublishingTest.java` |
| HT-06 Decorator (11) | Cumple | `ReportDecoratorsP9Test.java` |
| HT-07 Predicciones (25) | Cumple | `python-api/tests/test_practice9_predictor.py` |
| HT-08 Informes (20) | Cumple | `report-api/tests/test_practice9_reports.py` |

## 12. Implementación de la Práctica 8

### 12.1 HU-03 — Observer

- [x] Interfaz de observador con un método tipo `onEvent(AcademicEvent)`.
- [x] Modelo `AcademicEvent` con tipo, `studentId`, descripción y fecha/hora;
      datos opcionales de asignatura, curso y nota.
- [x] Tipos de evento: matrícula creada, nota registrada y nota modificada.
- [x] Gestor/registro de observadores en Java (lista de observadores y `notify`).
- [x] Emitir eventos solo después de que la operación académica se complete
      correctamente (`StudentService`/`EnrollmentService`).
- [x] Observador 1: persistir notificaciones en MySQL (tabla `notifications`).
- [x] Observador 2: persistir un historial de actividad (tabla `activity_log`).
- [x] Añadir las tablas al esquema `db/init/01-schema.sql` y migración
      idempotente en `Database.initializeSchema()`.
- [x] Repositorio(s) para notificaciones y actividad.
- [x] Endpoint REST `GET /api/notifications` ordenado de más reciente a más
      antigua.
- [x] Sección `Notifications` en la web, enlace en la navegación y JS de carga.
- [x] Tests mínimos: `EnrollmentEventDetectorTest` y
      `AcademicEventPublisherTest`.

### 12.2 HU-04 — Decorator

- [x] Contrato común de informe decorable, manteniendo `AcademicReport`,
      `ReportFactory`, `PythonReportAdapter` y `AcademicReportFacade`.
- [x] Decorador de estadísticas: total de matrículas, aprobadas, suspensas y
      media (solo matrículas con nota registrada).
- [x] Decorador de predicciones: predicciones de las matrículas del curso más
      reciente usando el microservicio Python.
- [x] Decorador de resumen: mejor/peor asignatura y número de cursos académicos;
      indicar cuándo faltan datos.
- [x] Decoradores combinables sin crear una clase por combinación.
- [x] Ampliar `report-api/app/models.py` y `report_builder.py` para recibir y
      renderizar la información extra en CSV y JSON.
- [x] Mantener el informe básico funcionando sin decoradores.
- [x] Web: checkboxes independientes (estadísticas, predicciones, resumen),
      selección de formato y descarga.
- [x] Tests de decoradores y de combinaciones.

Implementación final:

- Endpoint: `GET /students/{id}/report?format=csv|json&decorators=...`.
- Archivos Java nuevos: `ReportExtras`, `ReportStatistics`, `ReportPrediction`,
  `ReportPerformanceSummary`, `ReportExtra`, `ReportDecorator`,
  `StatisticsReportDecorator`, `PredictionReportDecorator`,
  `PerformanceSummaryReportDecorator`, `ReportDecoratorFactory`,
  `PredictionProvider`.
- `ReportRecord` incluye `subjectId`, `courseId` y `studyHours` para que los
  decoradores calculen predicciones y cursos sin volver a consultar la matrícula.
- `PredictionService` implementa `PredictionProvider`.
- Tests: `ReportDecoratorTest` y `PythonReportAdapterTest` en Java; extras en
  `report-api/tests/test_report_builder.py`.
- Web: selector CSV/JSON, checkboxes de extras y botón de descarga en cada
  estudiante.

## 13. Implementación de la Práctica 9 — Pruebas unitarias

### 13.1 Decisiones

- HT-02: repositorios en memoria (`InMemory*Repository`) en el paquete
  `edu.example.studentperformance`, sin depender de MySQL.
- Informes: se mantiene el contrato JSON plano (`student` = id, `name` separado);
  el ejemplo anidado del PDF se considera ilustrativo.
- HT-01: validaciones en las entidades con `IllegalArgumentException`; los
  servicios conservan además sus propias validaciones.
- `PredictionContext` rechaza `study_hours` nulo o negativo con `ValueError`.
- `ReportRecord`/`report_builder` incluyen `study_hours`; `PythonReportAdapter`
  envía las horas de cada matrícula.

### 13.2 Distribución de pruebas

| Bloque | Fichero | Pruebas |
| --- | --- | --- |
| Entidades | `SystemEntitiesTest.java` | 30 |
| Repositorios | `RepositoryContractsTest.java` | 24 |
| Lógica | `BusinessLogicMockitoTest.java` | 20 |
| Patrones | `DesignPatternsTest.java` | 12 |
| Observer | `ObserverPublishingTest.java` | 8 |
| Decorator | `ReportDecoratorsP9Test.java` | 11 |
| Predicciones | `python-api/tests/test_practice9_predictor.py` | 25 |
| Informes | `report-api/tests/test_practice9_reports.py` | 20 |
| **Total** | | **150** |

### 13.3 Ejecución

```bash
cd java-api && mvn test
cd python-api && PYTHONPATH=. python -m pytest tests -q
cd report-api && PYTHONPATH=. python -m pytest tests -q
```

Resultados: Java 124 (105 nuevos + 19 existentes), predictor 40, informes 28;
todo en verde. No se necesita MySQL, FastAPI ni Docker.

### 13.4 Notas de entorno

- Mockito 5.14.2 no puede auto-attach en el JDK 24 de este equipo; se fuerza
  `mock-maker-subclass` con
  `java-api/src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`.
- `pytest==8.4.2` está declarado en `python-api/requirements-dev.txt` y
  `report-api/requirements-dev.txt`.
- Comando Maven completo:
  `JAVA_HOME="/c/Program Files/Apache NetBeans/jdk" "/c/Program Files/Apache NetBeans/java/maven/bin/mvn" test`.
- Los artefactos de `java-api/target/` se generan al ejecutar Maven; están
  versionados en el repositorio, pero se restauraron para no mezclar binarios en
  el diff de la Práctica 9.
