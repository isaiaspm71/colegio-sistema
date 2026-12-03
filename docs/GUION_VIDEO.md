# Guion del video (≈ 8 minutos)

## Antes de grabar (checklist, 5 min)
- [ ] `docker compose up -d` y esperar ~20 s a que MySQL cargue los scripts.
- [ ] `iniciar-todo.bat` / `./iniciar-todo.sh` → esperar a que los 4 servicios arranquen.
- [ ] Abrir http://localhost:8080 y comprobar que carga la lista de estudiantes.
- [ ] (Opcional) definir `ANTHROPIC_API_KEY` antes de arrancar `asistente-service` para mostrar 🟢 IA generativa.
- [ ] Tener abiertos: el documento de requisitos, VS Code/IntelliJ con el proyecto, el archivo `database/01_academico.sql`.
- [ ] Cerrar notificaciones; zoom del navegador al 110 %.

---

## 1. Introducción (0:00 – 0:45)
**Mostrar:** portada del documento de requisitos o la pestaña Estudiantes.
**Decir:** «Soy Isaías Alexander Pérez Montero, matrícula 2024-0010. Este es el proyecto final: un sistema de gestión escolar para el Colegio San Ramón Nonato, desarrollado en Java con Spring Boot, arquitectura de microservicios, base de datos SQL con stored procedures, una API de geolocalización para las aulas y un asistente con IA que responde preguntas institucionales.»

## 2. Análisis de requisitos (0:45 – 1:45)
**Mostrar:** el documento: actores, requisitos funcionales (RF-01…), no funcionales y diagrama de arquitectura.
**Decir:** «Identificamos tres actores: estudiante/tutor, personal administrativo y el asistente de IA. Los requisitos principales: gestionar estudiantes, notas y anuncios; ubicar recintos y aulas en un mapa; y consultar información institucional en lenguaje natural. Como requisito no funcional, todo el CRUD se hace con stored procedures y cada servicio tiene su propia base de datos.»

## 3. Arquitectura (1:45 – 2:45)
**Mostrar:** diagrama del README (o del documento) y la estructura de carpetas en el IDE.
**Decir:** «Son cuatro módulos: `academico-service` en el puerto 8081 con estudiantes, notas, anuncios y procesos; `recintos-service` en el 8082 con recintos, aulas y la API de geolocalización; `asistente-service` en el 8083, que consulta a los otros dos y habla con el modelo de IA; y `portal-web` en el 8080. Cada servicio tiene su propia base de datos, MySQL, y se comunican por HTTP/REST.»

## 4. Base de datos y stored procedures (2:45 – 3:45)
**Mostrar:** `database/01_academico.sql` (tablas y un par de SPs) y luego `db/Sp.java` + `EstudianteRepository.java`.
**Decir:** «Aquí están las tablas y los stored procedures: para cada entidad hay un procedimiento de crear, listar, obtener, actualizar y eliminar. Desde Java, la clase `Sp` ejecuta `CALL nombre_del_procedimiento` y los repositorios solo llaman a esos procedimientos; el código Java nunca escribe SQL sobre las tablas. Por ejemplo, `sp_estudiante_crear` inserta y devuelve el id generado. La eliminación de estudiantes es lógica para conservar el historial de notas.»

## 5. Demo del portal – CRUD (3:45 – 5:00)
**Mostrar y hacer, en este orden:**
1. **Estudiantes:** crear uno nuevo (matrícula `2025-0006`), editarlo, eliminarlo.
2. **Notas:** elegir a María Fernández, ver el promedio, agregar una nota, editarla con el botón y eliminarla.
3. **Anuncios:** publicar «Prueba de laboratorio» y mostrar que aparece arriba.
**Decir:** «Cada acción del portal llama a un endpoint REST, que ejecuta un stored procedure en MySQL.»

## 6. Geolocalización (5:00 – 6:15)
**Mostrar:** pestaña **Mapa de recintos**.
1. Marcadores de los recintos (Santo Domingo, Santiago, La Vega, Puerto Plata); clic en uno para ver dirección y teléfono.
2. Seleccionar un aula en «Buscar aula» → el mapa vuela a su ubicación y aparece el enlace a OpenStreetMap.
3. Botón **Recintos cerca de mí** (permitir ubicación) → muestra el más cercano y la distancia.
4. En el IDE, abrir `GeoController.java` y el SP `sp_recintos_cercanos`.
**Decir:** «La API de geolocalización guarda la latitud y longitud de cada recinto y aula. El endpoint `/api/geo/cercanos` calcula la distancia con la fórmula de Haversine directamente en un stored procedure, y `/api/geo/aulas/{id}` devuelve la ubicación exacta del aula. El mapa usa Leaflet con OpenStreetMap, sin necesidad de clave.»

## 7. Asistente con IA (6:15 – 7:45)
**Mostrar:** pestaña **Asistente IA** (indicador de modo arriba).
Preguntas en este orden:
1. «¿Cómo solicito mi récord de notas?» → responde con requisitos y pasos del proceso.
2. «¿Qué documentos necesito para inscribirme?»
3. «¿Cuáles son mis notas?» → pide la matrícula. Escribir `2025-0001` y repetir → muestra las notas reales.
4. «¿Qué anuncios hay?» (publicados en el paso 5, para mostrar que está conectado a los datos reales).
5. «¿Dónde queda el recinto de Santiago?»
6. Una pregunta fuera de tema, p. ej. «¿Quién ganó el partido de ayer?» → debe indicar que no tiene esa información.
**Mostrar código:** `AsistenteService.construirInstrucciones` (el contexto) y `ClaudeClient`.
**Decir:** «Cuando llega una pregunta, el servicio consulta los otros microservicios y arma el contexto con procesos, anuncios, recintos y, si el estudiante da su matrícula, sus notas. Se lo pasa al modelo de IA con la instrucción de responder solo con esa información, así no inventa datos. Si no hay conexión o clave de API, el asistente funciona en modo local con reglas sobre los mismos datos.»

## 8. Cierre (7:45 – 8:15)
**Decir:** «Resumiendo: cumplimos los requisitos: Java con Spring Boot, ambiente web, microservicios, SQL con stored procedures para los CRUD, API de geolocalización para las aulas y un módulo de IA que responde preguntas institucionales. Como mejoras futuras: autenticación con roles, para proteger las notas, un API Gateway y el despliegue con contenedores. Gracias.»

---

## Si algo falla durante la grabación
| Síntoma | Solución rápida |
|---|---|
| Portal sin datos | Revisa que los 4 servicios estén arriba (`logs/` o las ventanas) y MySQL: `docker compose ps` |
| Asistente en 🔴 | `asistente-service` no arrancó; revisa `logs/asistente-service.log` |
| Mapa en blanco | Hace falta internet (carga Leaflet y los mosaicos de OpenStreetMap) |
| «Cerca de mí» no responde | Permitir ubicación en el navegador (funciona en `localhost`) |
