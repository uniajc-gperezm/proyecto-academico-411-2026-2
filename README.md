# Sistema de Gestión Académica UNIAJC (MVC + JavaFX + PostgreSQL)

Aplicación de escritorio en **Java 17**, **Maven**, **JavaFX** y **PostgreSQL (Neon)** para la gestión académica de **Estudiantes, Docentes, Materias, Grupos e Inscripciones**, siguiendo arquitectura en capas (**Modelo → DAO → Servicio → Controlador → Vista**).

---

## Arquitectura del Proyecto

```text
src/
├── main/
│   ├── java/com/uniajc/
│   │   ├── Main.java                 # Lanzador de la aplicación JavaFX (Main-Class del .jar)
│   │   ├── db/                       # Conexión JDBC a PostgreSQL (ConexionDatabase)
│   │   ├── modelo/                   # Entidades: Estudiante, Docente, Materia, Grupo, Inscripcion
│   │   ├── dao/                      # Interfaz CrudDAO<T> y persistencia JDBC CRUD + buscarPorId
│   │   ├── servicios/                # Reglas de negocio y validaciones (sin System.out)
│   │   ├── controlador/              # Controladores delgados entre vista y servicio
│   │   └── vista/                    # Interfaz JavaFX (MainApp, VistaCrudBase, 5 vistas)
│   └── resources/
│       └── estilos.css               # Hoja de estilos con la paleta oficial UNIAJC
└── test/
    └── java/com/uniajc/servicios/    # Pruebas unitarias con JUnit 5 + Mockito
sql/
└── schema.sql                        # Script CREATE TABLE IF NOT EXISTS + función almacenada
config.properties.example             # Plantilla de configuración de base de datos
ejecutar.bat                          # Lanzador rápido para Windows
```

---

## 1. Configuración de Base de Datos (Neon / PostgreSQL)

### Opción A: Archivo `config.properties`
1. Copia `config.properties.example` como **`config.properties`** en la raíz del proyecto (este archivo está ignorado en `.gitignore` para proteger tus credenciales):

   ```properties
   URL=jdbc:postgresql://TU-HOST-NEON/neondb?sslmode=require
   USERNAME=tu_usuario
   PASSWORD=tu_password
   ```

2. Ejecuta el script [`sql/schema.sql`](sql/schema.sql) en el **SQL Editor** de Neon para crear las 5 tablas (`Estudiante`, `Docente`, `Materia`, `Grupo`, `Inscripcion`) y la función almacenada `fn_promedio_estudiante` sin eliminar datos existentes.

### Opción B: Variables de entorno (opcional)
También puedes configurar `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` como variables de entorno. Tienen prioridad por clave sobre `config.properties`; si las tres están definidas, el archivo `config.properties` es opcional.

- **Windows (CMD, persistente):**
  ```bat
  setx DB_URL "jdbc:postgresql://TU-HOST-NEON/neondb?sslmode=require"
  setx DB_USERNAME "tu_usuario"
  setx DB_PASSWORD "tu_password"
  ```
- **Windows (PowerShell, sesión actual):**
  ```powershell
  $env:DB_URL="jdbc:postgresql://TU-HOST-NEON/neondb?sslmode=require"
  $env:DB_USERNAME="tu_usuario"
  $env:DB_PASSWORD="tu_password"
  ```
- **Linux / Mac:**
  ```bash
  export DB_URL="jdbc:postgresql://TU-HOST-NEON/neondb?sslmode=require"
  export DB_USERNAME="tu_usuario"
  export DB_PASSWORD="tu_password"
  ```

---

## 2. Compilar, Ejecutar y Probar

### Compilar el proyecto
```bash
mvn -q clean compile
```

### Ejecutar la interfaz gráfica JavaFX desde Maven
```bash
mvn javafx:run
```
También puedes ejecutar directamente la clase `com.uniajc.Main` desde tu IDE.

### Ejecutar las pruebas unitarias (JUnit 5 + Mockito)
Las pruebas simulan los DAOs con Mockito y **no requieren conexión a la base de datos real**:
```bash
mvn test
```

---

## 3. Generar y ejecutar el `.jar`

Requiere **Java 17 o superior** instalado.

1. Genera el `.jar` ejecutable (fat jar con JavaFX y el driver de PostgreSQL empaquetados):
   ```bash
   mvn clean package
   ```
   El archivo generado queda en `target/sistema-academico-uniajc.jar`.

2. Ejecútalo desde la raíz del proyecto:
   ```bash
   java -jar target/sistema-academico-uniajc.jar
   ```
   En Windows también puedes hacer doble clic en **`ejecutar.bat`**.

> **Importante:** el archivo `config.properties` debe estar en la **misma carpeta desde donde ejecutas `java -jar`** (a menos que hayas definido las variables de entorno `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`). El `.jar` empaqueta las librerías nativas de JavaFX del sistema operativo donde se compila (un `.jar` construido en Windows corre en Windows).

---

## Notas Adicionales
- **Modelo y Servicio** no utilizan `System.out` ni interactúan directamente con el usuario.
- Toda operación de base de datos en la interfaz se ejecuta fuera del hilo de JavaFX (`TareaAsincrona` con `javafx.concurrent.Task`).
- La función almacenada `fn_promedio_estudiante` ya está disponible en `sql/schema.sql`, `InscripcionDAO`, `InscripcionService` y `ControladorInscripcion`, pero todavía no se utiliza en la interfaz gráfica.
