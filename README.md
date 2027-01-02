# Student Performance Predictor

Aplicación académica para gestionar estudiantes, asignaturas, cursos académicos y matrículas, y consultar predicciones didácticas de notas.

> **Aviso:** las notas predichas son ficticias y se utilizan únicamente con fines docentes. No proceden de un modelo entrenado ni deben utilizarse para evaluar el rendimiento real de una persona.

## 1. Arquitectura

La aplicación está compuesta por cuatro servicios (Java, predicción, informes y MySQL):

```text
Navegador (HTML, CSS, JavaScript)
        |
        | HTTP :8080
        v
API Java (HttpServer, Gson y JDBC)
        |                     |                          |
        | MySQL :3306         | POST /predict :8000      | POST /reports/{format} :8001
        v                     v                          v
MySQL (persistencia)   API de predicción (FastAPI)   API de informes (FastAPI)
```

El servicio de informes es independiente del de predicciones y genera los documentos CSV y JSON. Java lo integra mediante el patrón Adapter, de modo que el controlador y el servicio solo dependen de la interfaz `ReportGenerator`.

El navegador se comunica con Java para gestionar estudiantes, asignaturas, cursos y matrículas, y solicita las predicciones al backend Java (`POST /api/predict`), que reúne las horas, la dificultad y el historial académico y delega el cálculo en la API de predicción (`:8000`). Java sirve el frontend e integra los servicios de predicción (`:8000`) e informes (`:8001`) mediante clientes HTTP, de modo que los controladores solo dependen de sus servicios. Las dependencias de Java son Gson (JSON) y el conector JDBC de MySQL; Maven las descarga y proporciona comandos reproducibles para compilar y ejecutar el proyecto, pero Maven no forma parte de la lección.

### Patrones de diseño

| Patrón | Dónde se aplica |
|---|---|
| Repository | `Repository<T, ID>` y repositorios JDBC/en memoria para estudiantes, asignaturas, cursos y matrículas |
| Strategy | `python-api/app/predictor/strategies.py` (`basic`, `difficulty`, `historical`) |
| Singleton | `AppConfig` (configuración única de BD y URLs) |
| Factory | `ReportFactory` (informe CSV/JSON) y `ReportDecoratorFactory` (cadena de extras) |
| Adapter | `ReportGenerator` + `PythonReportAdapter` + `ReportClient` |
| Facade | `AcademicReportFacade` |
| Observer | Eventos académicos → `NotificationObserver` y `ActivityLogObserver` |
| Decorator | `statistics`, `predictions` y `summary` combinables sobre el informe |

## 2. Requisitos

Para ejecutar el proyecto de la forma recomendada:

- Docker Desktop instalado y abierto (Mac o Windows), o Docker Engine con Docker Compose.
- Git, si se va a trabajar con el repositorio compartido.
- Un navegador web actualizado.

No es necesario instalar Java, Maven, Python ni MySQL localmente si se utiliza Docker Compose.

## 3. Arrancar el proyecto

Docker Compose levanta los cuatro servicios (MySQL, predicción, informes y Java), de modo que no hace falta iniciar ningún servicio a mano:

1. Descomprimir el ZIP.
2. Abrir la carpeta `student-performance-predictor` en VS Code o en una terminal.
3. Asegurarse de que Docker Desktop está iniciado.
4. Desde la carpeta raíz, donde está `compose.yaml`, ejecutar:

```bash
docker compose up -d --build
```

Comprobar el estado:

```bash
docker compose ps
```

MySQL debe aparecer como `healthy`; los servicios de predicción, informes y Java deben estar en ejecución. La primera vez, MySQL carga el esquema y los datos de prueba de `db/init/`. Java espera a que MySQL y el servicio de informes estén listos.

Abrir la aplicación en el navegador:

- Aplicación web: <http://localhost:8080>
- Documentación interactiva de la API de predicción: <http://localhost:8000/docs>
- Documentación interactiva de la API de informes: <http://localhost:8001/docs>

## 4. Detener y volver a iniciar

Detener los contenedores sin borrar los datos de MySQL:

```bash
docker compose down
```

Volver a iniciar:

```bash
docker compose up -d
```

Abre la aplicación en <http://localhost:8080>. La documentación interactiva del servicio de predicción continúa disponible en <http://localhost:8000/docs> y la del servicio de informes en <http://localhost:8001/docs>. Las predicciones se solicitan al backend Java en `http://localhost:8080/api/predict`; dentro de Docker, Java utiliza los nombres de servicio `python-service` para las predicciones y `report-service` para los informes.

Si se ha modificado el código, reconstruir las imágenes:

```bash
docker compose up -d --build
```

> **Importante sobre los datos:** MySQL utiliza el volumen persistente `mysql-data`. `docker compose down` conserva ese volumen. El esquema y los datos de prueba de `db/init/` solo se importan cuando el volumen está vacío; para volver a sembrar la base de datos hay que ejecutar `docker compose down -v` (borra todos los datos) y después `docker compose up -d --build`.

## 5. Funcionalidades de matrículas (HU-02)

Cada matrícula relaciona un estudiante, una asignatura y un curso académico, e incluye:

- Horas de estudio (valor igual o superior a cero).
- Nota opcional, entre 0 y 10.
- Posibilidad de matricular al mismo estudiante en la misma asignatura en cursos académicos diferentes.
- Conservación de las matrículas históricas al actualizar un estudiante sin volver a enviar todas sus matrículas.
- Conservación de una nota existente cuando una actualización envía `grade: null`.
- Actualización de la nota cuando se envía una nueva calificación válida.
- Predicción por matrícula, identificando estudiante, asignatura y curso académico.

La clave primaria de la tabla `enrollments` es la combinación `(student_id, subject_id, course_id)`. Por ello, no se permiten dos matrículas de la misma asignatura para el mismo estudiante dentro del mismo curso, pero sí en cursos diferentes.

## 5.1 Notificaciones académicas (HU-03)

La aplicación aplica el patrón **Observer** en el backend Java. Al registrar una matrícula, registrar una calificación o modificar una calificación existente se genera un `AcademicEvent` y se comunica a dos observadores independientes:

- `NotificationObserver`: persiste las notificaciones en la tabla `notifications`.
- `ActivityLogObserver`: mantiene el historial de actividad en la tabla `activity_log`.

Los eventos solo se publican cuando la operación académica se ha completado correctamente. Las tablas nuevas se crean de forma idempotente con `CREATE TABLE IF NOT EXISTS`, sin modificar ni borrar las tablas o datos académicos existentes. Las notificaciones se consultan en `/api/notifications` y en la vista web `/notifications`, ordenadas de la más reciente a la más antigua.

## 6. Rutas principales de la API

### Estudiantes

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/students` | Listar estudiantes con sus matrículas |
| GET | `/students/{id}` | Consultar un estudiante |
| POST | `/students` | Crear un estudiante |
| PUT | `/students/{id}` | Actualizar un estudiante y añadir/actualizar matrículas |
| DELETE | `/students/{id}` | Eliminar un estudiante |

La predicción de nota se solicita a Java mediante `POST /api/predict`. Java reúne las horas de la matrícula, la dificultad de la asignatura y el historial de calificaciones, y delega el cálculo en el microservicio Python. El cuerpo indica la estrategia deseada:

```json
{
  "studentId": 2,
  "subjectId": 1,
  "courseId": 1,
  "strategy": "historical"
}
```

Estrategias disponibles (patrón **Strategy** en `python-api/app/predictor/strategies.py`):

| Estrategia | Valor | Criterio |
|---|---|---|
| Básica | `basic` | Solo horas de estudio. |
| Ajustada por dificultad | `difficulty` | Horas × dificultad. Es la **predeterminada** si no se indica ninguna. |
| Histórica | `historical` | 60 % predicción por dificultad + 40 % media de las calificaciones previas. Sin historial, usa la predicción por dificultad. |

La fórmula de predicción por dificultad es `max(0, min(10, study_hours * 0.15 * factor))`, con `EASY = 1.2`, `MEDIUM = 1.0` y `HARD = 0.8`. Una estrategia inexistente devuelve `400`. La respuesta identifica la estrategia utilizada:

```json
{ "predictedGrade": 0.75, "strategyUsed": "difficulty" }
```

El microservicio Python también acepta llamadas directas a `POST http://localhost:8000/predict` con `study_hours`, `difficulty`, `strategy` (opcional) y `historical_grades` (opcional).

Ejemplo de cuerpo JSON para crear un estudiante con una matrícula:

```json
{
  "name": "Ana",
  "studyHours": 5,
  "enrollments": [
    {
      "subjectId": 1,
      "courseId": 1,
      "studyHours": 12,
      "grade": 7.5
    }
  ]
}
```

Para una matrícula todavía sin calificación, enviar `"grade": null`.

### Asignaturas y cursos

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/subjects` | Listar asignaturas |
| POST | `/api/subjects` | Crear asignatura |
| GET | `/api/courses` | Listar cursos académicos |
| POST | `/api/courses` | Crear curso académico |

Las interfaces de gestión están disponibles en `/subjects` y `/courses`.

### Notificaciones

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/notifications` | Listar notificaciones académicas de la más reciente a la más antigua |

La vista web está disponible en `/notifications`.

### Llamadas directas de ejemplo

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8000/predict -ContentType "application/json" -Body '{"study_hours":5,"difficulty":"MEDIUM","strategy":"historical","historical_grades":[8.5,7]}'
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/predict -ContentType "application/json" -Body '{"studentId":2,"subjectId":1,"courseId":1,"strategy":"basic"}'
```

## 7. Configuración de Docker y base de datos

La configuración de desarrollo se encuentra en `compose.yaml`.

- Java API: puerto `8080`.
- Python API: puerto `8000`.
- MySQL: puerto `3306`.
- Base de datos: `studentdb`.
- Usuario de aplicación: `app`.

Las credenciales incluidas en `compose.yaml` son valores locales de desarrollo. No deben reutilizarse en un despliegue público o de producción.

### Inicialización de la base de datos

El esquema y los datos de prueba se definen en `db/init/` y se montan en el contenedor MySQL mediante `/docker-entrypoint-initdb.d`:

- `db/init/01-schema.sql`: crea las tablas `students`, `subjects`, `courses`, `enrollments`, `notifications` y `activity_log`.
- `db/init/02-seed.sql`: inserta cursos, asignaturas, estudiantes y matrículas de ejemplo.

MySQL ejecuta estos archivos en orden alfabético **solo la primera vez** que se inicializa el volumen `mysql-data`. Si el volumen ya contiene datos, los scripts se ignoran. La aplicación Java crea únicamente las tablas nuevas del patrón Observer (`notifications` y `activity_log`) mediante `CREATE TABLE IF NOT EXISTS`, sin alterar las tablas académicas existentes.

Para reinicializar la base de datos desde cero (destructivo):

```bash
docker compose down -v
docker compose up -d --build
```

## 8. Informes académicos

Para descargar un informe desde Java:

```bash
curl "http://localhost:8080/students/1/report?format=csv" -o report_1.csv
curl "http://localhost:8080/students/1/report?format=json" -o report_1.json
```

El informe incluye los datos del estudiante y sus matrículas con curso, año académico y nota. El contenido final lo genera siempre el microservicio Python de informes.

Los informes admiten extras combinables mediante el patrón **Decorator**. El parámetro `decorators` acepta una lista separada por comas con `statistics`, `predictions` y `summary`:

```bash
curl "http://localhost:8080/students/1/report?format=json&decorators=statistics,predictions,summary" -o report_1.json
curl "http://localhost:8080/students/1/report?format=csv&decorators=statistics" -o report_1.csv
```

- `statistics`: número total de matrículas, aprobadas, suspensas y nota media (solo matrículas con nota).
- `predictions`: predicciones de las matrículas del curso académico más reciente mediante el microservicio Python, con la estrategia `difficulty`.
- `summary`: mejor y peor asignatura, notas y número de cursos académicos.

Sin `decorators` se descarga el informe básico. Un decorador desconocido devuelve `400`. Si el servicio de predicciones no está disponible, el informe se genera igualmente e indica la incidencia en la sección de predicciones.

## 9. Pruebas unitarias

Las 150 pruebas obligatorias de la Práctica 9 son unitarias y no necesitan MySQL, FastAPI ni Docker.

### Ejecución con Docker Compose

Los servicios `java-test`, `python-test` y `python-reports-test` de `compose.yaml` usan el perfil `tests`, por lo que no se inician con los servicios habituales de la aplicación. Desde la raíz del proyecto, donde está `compose.yaml`, ejecutar:

```bash
docker compose run --rm java-test
docker compose --profile tests run --rm python-test
docker compose --profile tests run --rm python-reports-test
```

Cada comando crea un contenedor temporal, instala las dependencias de pruebas, ejecuta la suite correspondiente y elimina el contenedor al terminar (`--rm`). No es necesario iniciar MySQL ni el resto de servicios.

### Ejecución local

```bash
cd java-api && mvn test
cd python-api && PYTHONPATH=. python -m pytest tests -q
cd report-api && PYTHONPATH=. python -m pytest tests -q
```

- Java: **124** pruebas (105 nuevas + 19 existentes).
- Predicciones Python: **40** casos (25 funciones, algunas parametrizadas, + 10 existentes).
- Informes Python: **28** pruebas (20 nuevas + 8 existentes).

Si Maven no está en el `PATH`, en este equipo se ejecuta con
`JAVA_HOME="/c/Program Files/Apache NetBeans/jdk" "/c/Program Files/Apache NetBeans/java/maven/bin/mvn" test`.

## 10. Puntos de control didácticos

1. Comprobar que Docker Desktop está iniciado.
2. Ejecutar `docker compose ps` desde la carpeta raíz.
3. Consultar los registros con:

```bash
docker compose logs --tail=100 java-api
docker compose logs --tail=100 mysql
docker compose logs --tail=100 python-service
```

**Se ha modificado código y no aparecen los cambios:**

```bash
docker compose up -d --build
```

Después, recargar el navegador sin caché (Cmd + Shift + R en Mac; Ctrl + Shift + R en Windows/Linux).

| Método | Ruta | Estado correcto | Propósito |
| --- | --- | --- | --- |
| GET | `/students` | `200` | Listar estudiantes |
| GET | `/students/{id}` | `200` | Consultar un estudiante |
| POST | `/students` | `201` | Crear un estudiante |
| PUT | `/students/{id}` | `200` | Actualizar un estudiante |
| DELETE | `/students/{id}` | `204` | Eliminar un estudiante |
| POST | `/api/predict` de Java | `200` | Calcular una predicción indicando la estrategia (`basic`, `difficulty`, `historical`) |
| POST | `/predict` de Python | `200` | Calcular una predicción ficticia (llamada directa) |
| GET | `/api/subjects` | `200` | Listar asignaturas |
| POST | `/api/subjects` | `201` | Crear una asignatura (`name`, `difficulty`: `EASY`, `MEDIUM` o `HARD`) |
| GET | `/api/notifications` | `200` | Listar notificaciones académicas ordenadas de más reciente a más antigua |
| GET | `/students/{id}/report?format=csv\|json&decorators=...` | `200` | Descargar el informe académico con extras opcionales (`statistics`, `predictions`, `summary`) |
| POST | `/reports/{format}` de Python | `200` | Generar el contenido de un informe (`csv` o `json`) |
| GET | `/subjects` | `200` | Vista web de gestión de asignaturas |

Java devuelve `400` cuando la entrada no es válida, `404` para un estudiante o una ruta desconocidos, `405` para un método no permitido y `503` cuando el servicio de Python correspondiente no está disponible.

Las matrículas incluyen los campos opcionales `course`, `academicYear` y `grade` (entre 0 y 10). Estos datos alimentan los informes CSV y JSON generados por `report-api`.

## 11. Trabajo en equipo

Cada compañero puede descomprimir el proyecto, abrir la carpeta raíz y ejecutar Docker Compose siguiendo el apartado 3. Para compartir cambios de código, utilizar la rama Git acordada por el equipo y realizar commits antes de integrar cambios.
