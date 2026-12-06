# Sistema de Gestión de Bitácoras Académicas

Aplicación móvil nativa desarrollada en **Kotlin + Jetpack Compose** conectada a un microservicio REST en **Spring Boot** con persistencia en **MySQL**. Permite a estudiantes registrar avances, gestionar borradores y adjuntar evidencias fotográficas de sus proyectos, y a profesores administrar cursos, publicar bitácoras y revisar entregas.

---

## Arquitectura del Sistema

El proyecto implementa una arquitectura cliente-servidor desacoplada con almacenamiento híbrido local y remoto:

* **Frontend Móvil (Android):** Kotlin, Jetpack Compose, Material Design 3, arquitectura MVVM, Room (gestión de borradores y caché local), Retrofit + OkHttp + Gson, y Coil para renderizado de imágenes.
* **Backend (Microservicio REST):** Java, Spring Boot, Spring Web, Spring Data JPA / Hibernate, Jakarta Validation.
* **Base de Datos:** MySQL (`bitacoradb`) gestionada mediante XAMPP y phpMyAdmin.
* **Servicios Externos y Recursos Nativos:** Consumo de API REST externa de feriados académicos de Chile, captura fotográfica con cámara (`FileProvider`), selector de galería con permisos en tiempo de ejecución y selector de fechas nativo (`DatePicker`).

### Separación por Capas en el Backend (`cl.duoc.bitacora`)
1. **`controller` (`@RestController`):** Exposición de endpoints REST (`/api/usuarios`, `/api/cursos`, `/api/bitacoras`, `/api/entradas`) y manejo de respuestas HTTP.
2. **`service` (`@Service`):** Lógica de negocio y reglas de validación (límite máximo de 2 cursos por año académico, control de correos duplicados y ciclo de estados).
3. **`repository` (`JpaRepository`):** Acceso a datos y consultas personalizadas hacia MySQL.
4. **`model` (`@Entity`):** Entidades relacionales (`Usuario`, `Curso`, `Bitacora`, `EntradaBitacora`) y enumeraciones (`EstadoBitacora`, `EstadoEntrada`).

---

## Modelo de Datos (`bitacoradb`)

* **`usuario`:** Almacena `id`, `nombre`, `correo`, `password` y `rol` (`ESTUDIANTE` / `PROFESOR`).
* **`curso`:** Almacena `id`, `nombre`, `codigo`, `anio`, `semestre` y `profesor_id`.
* **`bitacora`:** Almacena `id`, `asignatura`, `mes`, `anio`, `curso_id`, `profesor_id` y `estado` (`PUBLICADA`, `CERRADA`).
* **`entrada_bitacora`:** Almacena `id`, `bitacora_id`, `estudiante_id`, `fecha`, `actividad`, `aprendizaje`, `dudas`, `estado` (`BORRADOR`, `ENVIADA`, `REVISADA`), `foto_uri` y `comentario_profesor`.

---

## Endpoints Principales del Microservicio

| Recurso | Método | Endpoint | Descripción |
| :--- | :--- | :--- | :--- |
| **Usuarios** | `POST` | `/api/usuarios` | Registra un estudiante o profesor |
| **Usuarios** | `POST` | `/api/usuarios/login` | Autentica credenciales y retorna perfil/rol |
| **Cursos** | `GET` | `/api/cursos` | Lista los cursos registrados |
| **Cursos** | `POST` | `/api/cursos` | Crea un curso (máximo 2 por año académico) |
| **Bitácoras** | `GET` | `/api/bitacoras` | Obtiene las bitácoras publicadas |
| **Bitácoras** | `POST` | `/api/bitacoras` | Crea una bitácora asociada a un curso y profesor |
| **Entradas** | `GET` | `/api/entradas` | Lista las entradas/avances registrados |
| **Entradas** | `POST` | `/api/entradas` | Registra y envía un avance con evidencias fotográficas |
| **Entradas** | `PUT` | `/api/entradas/{id}/revisar` | Actualiza estado a `REVISADA` con retroalimentación |

---

## Requisitos y Ejecución

### 1. Base de Datos (XAMPP)
1. Abrir **XAMPP Control Panel** e iniciar los servicios **Apache** y **MySQL** (puerto `3306`).
2. Verificar en `http://localhost/phpmyadmin` que exista la base de datos `bitacoradb`.

### 2. Backend (Spring Boot)
    cd backend
    ./mvnw spring-boot:run

El servidor quedará escuchando en `http://localhost:8080`.

### 3. Aplicación Móvil (Android)
1. Abrir el proyecto en **Android Studio**.
2. Ejecutar en emulador Android (apunta automáticamente a `http://10.0.2.2:8080/`).
3. Para dispositivo físico por USB, ejecutar `adb reverse tcp:8080 tcp:8080`.

---

## Pruebas Unitarias y Empaquetado

* **Pruebas Unitarias Backend (JUnit 5 + Mockito):** Ejecutar `./mvnw test` dentro de `backend/`.
* **Pruebas Unitarias Android (JUnit 4):** Ejecutar `./gradlew testDebugUnitTest` en la raíz del proyecto.
* **Generación de APK Firmado (`Release`):** Ejecutar `./gradlew assembleRelease` (genera `app/build/outputs/apk/release/app-release.apk`).