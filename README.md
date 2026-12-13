# Clínica Vida Sana

Evaluación Final Transversal de DSY1102 Programación Orientada a Objetos (Duoc UC).

Aplicación de escritorio para agendar y administrar las citas de una clínica. Está hecha con **JavaFX**, el patrón **MVC** con capas **DAO + Repository**, y base de datos **MySQL**.

**Integrantes:** Cristina Silva (trini13) - Franklin Morales (FranklinMorales-alt)

## Qué hace

- Agenda, modifica y elimina **citas** entre un paciente y un profesional.
- Administra **pacientes** y **profesionales** (médicos y enfermeros) desde ventanas propias.
- Filtra las citas mientras se escribe (por paciente, profesional o motivo).
- Muestra un **resumen** con la cantidad de citas y el monto total, que se actualiza al filtrar.

### Reglas del sistema

- Un profesional **no puede tener dos citas en la misma fecha y hora**.
- El valor de una cita depende del profesional:
    - **Médico:** el valor base de su especialidad.
    - **Enfermero:** $12.000, con 20% de recargo si trabaja en turno noche.
- El RUT se ingresa sin puntos y con guion (ejemplo: `12345678-5`).

## Requisitos

- **JDK 21** (por ejemplo, Temurin 21).
- **IntelliJ IDEA**, con el proyecto abierto como proyecto Maven.
- **XAMPP**, con el módulo **MySQL** iniciado.
- Conexión a internet la primera vez, para que Maven descargue las dependencias.

## Instalación y ejecución

1. Inicia **MySQL** en el panel de control de XAMPP.
2. Abre **phpMyAdmin** (`http://localhost/phpmyadmin`) y entra a la pestaña **SQL**.
3. Pega el contenido de `sql/clinica_vida_sana.sql` y presiona **Continuar**. Esto crea la base `clinica` con sus 4 tablas y datos de prueba.
4. En IntelliJ, usa **File > Open** y elige la carpeta del proyecto, la que contiene `pom.xml`. Confía en el proyecto y espera a que Maven termine de cargar.
5. En **File > Project Structure**, revisa que el **SDK** sea 21 y el **Language level** sea `21 - Record patterns, pattern matching for switch` (el que no dice _Preview_).
6. Ejecuta la clase `Launcher` (clic derecho > **Run**). Debe abrir la ventana de la clínica.

También se puede ejecutar desde Maven con `mvn javafx:run`.

### Conexión a la base de datos

Los datos de conexión están en `src/main/java/cl/duoc/clinica/dao/ConexionBD.java`:

| Dato | Valor por defecto |
|---|---|
| Servidor | `localhost:3306` |
| Base de datos | `clinica` |
| Usuario | `root` |
| Clave | _(vacía, como viene XAMPP)_ |

Si tu MySQL tiene otra clave o puerto, cámbialo ahí.

### Problemas frecuentes

- **Al abrir la aplicación sale "Error de base de datos":** MySQL no está iniciado en XAMPP, o no se ejecutó el script SQL.
- **IntelliJ marca errores en el código:** revisa que el SDK y el Language level sean 21.
- **El script SQL falla:** usa el script del repositorio, que ya trae `DROP DATABASE IF EXISTS`, así que se puede ejecutar más de una vez.

## Estructura del proyecto

```
ClinicaVidaSana/
├── docs/            Diagrama MER de la base de datos
├── sql/             Script de creación de la base y datos de prueba
├── src/main/java/cl/duoc/clinica/
│   ├── model/       Clases del negocio (Profesional, Medico, Enfermero, Paciente, Especialidad, Cita)
│   ├── dao/         Acceso a MySQL (interfaces y clases DAO, ConexionBD)
│   ├── repository/  ClinicaRepository: reglas de negocio y filtro
│   ├── controller/  Controladores de las pantallas
│   ├── exception/   Excepciones propias
│   ├── util/        Validaciones de formato
│   ├── App.java     Inicia la aplicación JavaFX
│   └── Launcher.java  Punto de entrada
├── src/main/resources/cl/duoc/clinica/view/   Pantallas en FXML
└── pom.xml          Dependencias de Maven
```

### Flujo entre capas

```
Pantalla (FXML) → Controlador → Repository → DAO → MySQL
```

Cada capa solo habla con la siguiente. El controlador nunca accede a un DAO ni a la base de datos directamente.

## Modelo de datos

El diagrama entidad-relación está en [`docs/MER_clinica_vida_sana.png`](docs/MER_clinica_vida_sana.png).

| Tabla | Descripción |
|---|---|
| `especialidad` | Especialidades médicas y su valor base de consulta |
| `paciente` | Datos de los pacientes |
| `profesional` | Médicos y enfermeros (el campo `tipo` indica cuál es) |
| `cita` | Une un paciente con un profesional en una fecha y hora |

Relaciones: un paciente tiene muchas citas, un profesional tiene muchas citas y una especialidad tiene muchos profesionales.
