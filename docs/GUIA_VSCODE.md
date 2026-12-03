# Guía paso a paso con Visual Studio Code (desde cero)

## 0. Empezar limpio
1. Borra la carpeta anterior del proyecto (y cierra IntelliJ si estaba abierto).
2. Crea la carpeta `C:\proyectos` y descomprime allí `colegio-sistema.zip`.
3. Entra a la carpeta resultante. Debes ver juntos `pom.xml`, `database`, `docker-compose.yml` y `.vscode`.
   Si ves otra carpeta `colegio-sistema` adentro, entra a esa: **esa es la raíz del proyecto**.

## 1. Instalar los programas (una sola vez)
| Programa | Para qué | Dónde |
|---|---|---|
| Visual Studio Code | Editor | code.visualstudio.com |
| JDK 17 o 21 (Temurin) | Ejecutar Java | adoptium.net |
| MySQL Server 8 **o** Docker Desktop | Base de datos | mysql.com/downloads · docker.com |

Maven **no** hace falta para ejecutar desde VS Code (la extensión de Java lo trae integrado).
Comprueba Java en una terminal: `java -version`.

## 2. Abrir el proyecto y las extensiones
1. VS Code → **File → Open Folder** → elige la carpeta raíz del proyecto → *Yes, I trust the authors*.
2. Aparece «Do you want to install the recommended extensions?» → **Install**.
   (Extension Pack for Java, Spring Boot Extension Pack, SQLTools + driver MySQL, Docker.)
3. Espera a que termine la importación: abajo a la derecha verás «Java: Ready» o un icono de carga. La primera vez descarga dependencias y puede tardar varios minutos.

## 3. Base de datos (elige UNA opción)

### Opción A: MySQL instalado (sin Docker)
1. Instala **MySQL Server 8** (MySQL Installer → «Server only»).
2. Cuando pida la contraseña de `root`, usa **`colegio123`** (así no tienes que cambiar nada más).
3. Verifica que el servicio **MySQL80** esté «En ejecución» (Servicios de Windows).
4. En la raíz del proyecto, doble clic a **`cargar-bd.bat`** (Mac/Linux: `./cargar-bd.sh`). Presiona Enter para usar `colegio123`.
   Debe terminar con «LISTO: se crearon colegio_academico y colegio_recintos».

### Opción B: Docker
1. Abre Docker Desktop y espera a que diga «Engine running».
2. En VS Code: **Terminal → New Terminal** y escribe `docker compose up -d`. Espera 30 s.

Si tu contraseña de MySQL no es `colegio123`, cámbiala en `.vscode/launch.json` (campo `DB_PASSWORD` de los dos primeros servicios).

## 4. Ver la base de datos dentro de VS Code
1. Abre la barra lateral **SQLTools** (icono del cilindro).
2. Verás dos conexiones ya creadas: **Colegio MySQL - academico** y **Colegio MySQL - recintos**. Clic en el enchufe para conectar.
3. Despliega las tablas y haz clic en el icono de «Show table records».
4. Abre `docs/consultas_demo.sql`, selecciona una consulta y ejecútala (**Ctrl+E, Ctrl+E**). Ahí están el JOIN de notas, los `CALL sp_...` y una consulta que lista todos los stored procedures.

## 5. Ejecutar todo el sistema
1. Abre **Run and Debug** (Ctrl+Shift+D).
2. En la lista de arriba elige **TODO EL SISTEMA (los 4 servicios)** y pulsa ▶ (F5).
3. Espera 30–60 segundos. En el panel inferior verás «Started ... in X seconds» por cada servicio.
4. Abre **http://localhost:8080**. Si ves la lista de estudiantes, todo está conectado.

También puedes ejecutar un servicio suelto eligiendo su configuración (1, 2, 3 o 4). Para detener todo, el cuadrado rojo ■.

## 6. Activar la IA generativa (opcional)
Sin clave, el asistente responde en modo local. Para usar Claude:
1. En `.vscode/launch.json`, en la configuración **3 - asistente-service**, escribe tu clave: `"ANTHROPIC_API_KEY": "tu_clave"`.
2. Reinicia ese servicio. La pestaña «Asistente IA» mostrará 🟢.
3. No subas ese archivo con tu clave a GitHub ni lo compartas.

## 7. Recorrer el código (para el video)
- `database/01_academico.sql` → tablas y stored procedures.
- `academico-service/src/main/java/com/colegio/academico/db/Sp.java` y `repository/EstudianteRepository.java` → cómo Java llama los SP.
- `recintos-service/.../controller/GeoController.java` → API de geolocalización.
- `asistente-service/.../service/AsistenteService.java` → el asistente de IA.
- `portal-web/src/main/resources/static/index.html` → la interfaz.
- `docs/GUION_VIDEO.md` → guion de grabación.

## 8. Problemas frecuentes
| Síntoma | Solución |
|---|---|
| `Communications link failure` / `Connection refused` | MySQL no está iniciado. Revisa el servicio MySQL80 o `docker ps`. |
| `Access denied for user 'root'` | La contraseña no es `colegio123`: cámbiala en `launch.json`. |
| `Unknown database 'colegio_academico'` | No ejecutaste `cargar-bd.bat` (o el Docker no terminó de iniciar). |
| `Port 8081 already in use` | Quedó un servicio abierto: detén la ejecución (■) y vuelve a lanzar. |
| No aparecen las configuraciones de Run | Espera a que termine «Java: Ready», o ejecuta *Java: Clean Java Language Server Workspace* (Ctrl+Shift+P) y reinicia. |
| El mapa sale en blanco | Necesita internet (Leaflet y OpenStreetMap). |
