# Master Martini - Backend

## Integrantes
* Camilo Covarrubias
* Nicolás Chauca
* Gabriel Yañez

---

## Contexto del Proyecto

Backend desarrollado para dar soporte a la aplicación móvil Android de **Master Martini Chile SPA**, comercializadora de insumos para alimentos. El sistema provee los servicios REST necesarios para la gestión de usuarios, autenticación segura, catálogo gastronómico, almacenamiento multimedia, seguimiento de aprendizaje, emisión de certificados y solicitud de cotizaciones de productos.

---

## Arquitectura y Tecnologías

El proyecto está construido en **Java** utilizando **Spring Boot** bajo una arquitectura de **microservicios**, separando las responsabilidades de seguridad y lógica de negocio en dos servicios independientes:

* **Framework:** Spring Boot (Spring Web, Spring Security, Spring Data JPA)
* **Seguridad:** Autenticación y autorización basada en **JSON Web Tokens (JWT)** con soporte para Refresh Tokens y configuración de políticas **CORS** (`CorsConfig`)
* **Persistencia:** Base de datos relacional gestionada mediante **JPA / Hibernate** y control de versiones de esquema con **Flyway** (`db/migration/V1__init.sql`)
* **Almacenamiento Multimedia:** Integración con **AWS S3** para la gestión y alojamiento de recursos visuales del catálogo
* **Gestor de Dependencias:** Apache Maven (incluye Maven Wrapper `mvnw`)

### Estructura del Repositorio

```text
Master-Martini-Backend-main/
├── .env.example          # Plantilla de variables de entorno
├── ms-auth/              # Microservicio de Autenticación y Usuarios
└── ms-academia/          # Microservicio de Contenidos, Progreso y Cotizaciones
```

---

## Microservicios Implementados

### 1. `ms-auth` (Autenticación y Gestión de Usuarios)
Encargado del registro, inicio de sesión, control de roles y emisión de credenciales de acceso.
* **Controladores (`AuthController`):** Endpoints para registro de clientes, login, renovación de tokens (`RefreshToken`) y consulta de perfil de usuario.
* **Seguridad (`JwtAuthFilter`, `JwtUtil`, `SecurityConfig`):** Validación de credenciales, encriptación de contraseñas y firma de tokens JWT.
* **Inicialización (`DataSeeder`):** Carga inicial de roles (`Rol`) y usuarios base al arrancar el servicio.

### 2. `ms-academia` (Academia Gastronómica y Negocio)
Encargado de gestionar todo el catálogo técnico y comercial de Master Martini, validando la identidad de cada petición mediante JWT (`JwtAuthenticationFilter`).
* **Catálogo y Recetas (`RecetaController`, `CategoriaController`, `ProductoMartiniController`):** Gestión de categorías, productos Master Martini y recetas detalladas (ingredientes, pasos, nivel y estado).
* **Gestión Multimedia (`S3Controller`):** Endpoints para la carga y obtención de archivos e imágenes asociadas a recetas y productos en Amazon S3.
* **Aprendizaje y Certificación (`ProgresoController`, `CertificadoController`):** Seguimiento del avance del usuario en las recetas o cursos y emisión de certificados al completarlos.
* **Interacción Comercial (`FavoritoController`, `CotizacionController`):** Guardado de recetas favoritas y generación de solicitudes de cotización con detalle de insumos (`Cotizacion`, `CotizacionDetalle`, `EstadoCotizacion`).
* **Manejo de Errores (`GlobalExceptionHandler`):** Respuestas estandarizadas (`ApiResponse`) ante excepciones de negocio (`BusinessException`) o recursos no encontrados (`ResourceNotFoundException`).

---

## Instalación y Ejecución

### Requisitos Previos
* **JDK 17** o superior
* Base de datos relacional configurada (PostgreSQL / MySQL)
* Credenciales de bucket **AWS S3** (para carga de imágenes)
* **Maven** (o utilizar el wrapper `./mvnw` incluido en cada microservicio)

### Pasos de Configuración

1. **Clonar o descomprimir el proyecto:**
   ```bash
   git clone https://github.com
   cd Master-Martini-Backend
   ```
   *(Si recibiste el proyecto en formato `.zip`, descomprímelo y accede a la carpeta `Master-Martini-Backend-main`)*

2. **Configurar variables de entorno:**
   Crea un archivo `.env` en la raíz tomando como referencia `.env.example`. Completa las credenciales de tu base de datos, los puertos de cada servicio, la clave secreta para JWT y las claves de acceso de AWS S3.

3. **Ejecutar el microservicio de autenticación (`ms-auth`):**
   ```bash
   cd ms-auth
   ./mvnw spring-boot:run
   ```
   *(En Windows utiliza `mvnw.cmd spring-boot:run`)*

4. **Ejecutar el microservicio de academia (`ms-academia`):**
   En una nueva terminal:
   ```bash
   cd ms-academia
   ./mvnw spring-boot:run
   ```

> **Notas de ejecución:**
> * Ambos microservicios deben ejecutarse de manera simultánea en puertos distintos (configurados en sus respectivos archivos `application.yml` / `application.yaml` o mediante el `.env`).
> * Al iniciar cada microservicio por primera vez, **Flyway** ejecutará automáticamente los scripts SQL ubicados en `src/main/resources/db/migration/` para crear las tablas necesarias.
