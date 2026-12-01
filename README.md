# Sistema de Gestión Académica UNIAJC (MVC + JavaFX + PostgreSQL)

Aplicación de escritorio en **Java 17**, **Maven**, **JavaFX** y **PostgreSQL (Neon)** para la gestión académica de **Estudiantes, Docentes, Materias, Grupos e Inscripciones**, siguiendo arquitectura en capas (**Modelo → DAO → Servicio → Controlador → Vista**).

---

## Arquitectura del Proyecto

```text
src/
├── main/
│   ├── java/com/uniajc/
│   │   ├── Main.java                 # Lanzador de la aplicación JavaFX
│   │   ├── db/                       # Conexión JDBC a PostgreSQL (ConexionDatabase)
│   │   ├── modelo/                   # Entidades: Estudiante, Docente, Materia, Grupo, Inscripcion
│   │   ├── dao/                      # Persistencia JDBC CRUD + buscarPorId
│   │   ├── servicios/                # Reglas de negocio y validaciones (sin System.out)
│   │   ├── controlador/              # Controladores delgados entre vista y servicio
│   │   └── vista/                    # Interfaz JavaFX (MainApp, VistaCrudBase, 5 vistas)
│   └── resources/
│       └── estilos.css               # Hoja de estilos con la paleta oficial UNIAJC
└── test/
    └── java/com/uniajc/servicios/    # Pruebas unitarias con JUnit 5 + Mockito
sql/
└── schema.sql                        # Script CREATE TABLE IF NOT EXISTS para PostgreSQL/Neon
config.properties.example             # Plantilla de configuración de base de datos
```

---

## 1. Configuración de Base de Datos (Neon / PostgreSQL)

1. Copia el archivo de ejemplo `config.properties.example` como **`config.properties`** en la raíz del proyecto (este archivo está ignorado en `.gitignore` para proteger tus credenciales):

   ```properties
   URL=jdbc:postgresql://TU-HOST-NEON/neondb?sslmode=require
   USERNAME=tu_usuario
   PASSWORD=tu_password
   ```

2. Ejecuta el script [`sql/schema.sql`](sql/schema.sql) en el **SQL Editor** de Neon para crear las 5 tablas (`Estudiante`, `Docente`, `Materia`, `Grupo`, `Inscripcion`) sin eliminar datos existentes.

---

## 2. Compilar, Ejecutar y Probar

### Compilar el proyecto
```bash
mvn -q clean compile
```

### Ejecutar la interfaz gráfica JavaFX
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

## Reglas de Diseño Respetadas
- **Modelo y Servicio** no utilizan `System.out` ni interactúan directamente con el usuario.
- Toda operación de base de datos en la interfaz se ejecuta fuera del hilo de JavaFX (`TareaAsincrona` con `javafx.concurrent.Task`).
- Las validaciones de negocio lanzan `IllegalArgumentException` con mensajes claros en español mostrados dentro del formulario modal.
