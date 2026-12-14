# Backend PetSalud

API REST desarrollada con **Spring Boot 3.3.6** y **Java 17** para la gestión integral de la clínica veterinaria y tienda de mascotas **PetSalud**.

## Tecnologías utilizadas
- **Java 17** y **Spring Boot 3.3.6** (Web, Data JPA, Security, HATEOAS)
- **SpringDoc OpenAPI 2.6.0** (Swagger UI y especificación `/v3/api-docs`)
- **Base de datos:** MySQL (`petsalud_db`) y **H2** en memoria (perfil `dev`)
- **Pruebas y cobertura:** JUnit 5, Spring Security Test y **JaCoCo**

## Módulos principales
- **Usuarios y Roles:** Registro y gestión de cuentas (`CLIENTE`, `VETERINARIO`, `ADMIN`) con autenticación HTTP Basic y contraseñas cifradas con BCrypt.
- **Mascotas:** Registro y consulta de mascotas asociadas a sus propietarios.
- **Citas:** Agendamiento, cambio de estado, cancelación y consulta por mascota, veterinario o rango de fechas.
- **Expedientes Médicos:** Registro y consulta del historial clínico de las mascotas.
- **Productos y Ventas:** Administración de catálogo, control de stock y registro de ventas.
- **Recompensas y Notificaciones:** Gestión de puntos de lealtad y avisos a usuarios.

## Cómo ejecutar el proyecto

### Con base de datos H2 en memoria (perfil `dev`)
No requiere tener MySQL encendido:
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

### Con MySQL
Asegúrate de tener MySQL corriendo en `localhost:3306` con la base de datos `petsalud_db` (configurada en `src/main/resources/application.properties`) y ejecuta:
```powershell
.\mvnw.cmd spring-boot:run
```

## Documentación OpenAPI y HATEOAS
Con la aplicación en ejecución, puedes acceder a:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

Todos los endpoints principales devuelven respuestas enriquecidas con enlaces dinámicos **HATEOAS** (`_links`) mediante `EntityModel` y `CollectionModel`.

## Pruebas unitarias y reporte JaCoCo
Para ejecutar la suite de pruebas y generar el reporte de cobertura:
```powershell
.\mvnw.cmd test
```
El reporte HTML de JaCoCo se genera en:
`target/site/jacoco/index.html`
