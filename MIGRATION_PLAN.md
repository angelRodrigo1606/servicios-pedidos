# Plan de Migración a PostgreSQL y Dockerización

Este documento detalla los pasos necesarios para migrar la base de datos de H2 a PostgreSQL, contenerizar la aplicación Spring Boot y automatizar las pruebas de integración.

## 1. Migración de Configuración de Base de Datos
**Contexto**: El archivo `application-dev.properties` actualmente apunta a una base de datos H2 en memoria. Se debe actualizar para conectar con un servicio PostgreSQL, el cual será aprovisionado vía Docker. La dependencia de PostgreSQL ya existe en el `pom.xml`.

- [x] **Actualizar `application-dev.properties`**:
    - Comentar/Eliminar configuración de H2.
    - Descomentar/Configurar URL para PostgreSQL (ej: `jdbc:postgresql://localhost:5432/pedidos`).
    - Configurar credenciales (usar variables de entorno preferiblemente o valores por defecto para desarrollo).
    - Habilitar Flyway si se requiere migración de esquema (`spring.flyway.enabled=true`).
- [x] **Validar Entidades JPA**:
    - Asegurar que no haya palabras reservadas de PostgreSQL usadas como nombres de tablas o columnas (ej: `user`, `order`).
    - Verificar estrategias de generación de IDs (`GenerationType.IDENTITY` vs `SEQUENCE`).
- [x] **Script de Inicialización (Opcional)**:
    - Si no se usa `ddl-auto=update`, crear scripts SQL en `src/main/resources/db/migration` para Flyway.


## 2. Dockerización del Proyecto
**Contexto**: Se requiere empaquetar la aplicación en una imagen Docker y orquestar su ejecución junto con la base de datos PostgreSQL usando Docker Compose.

- [x] **Crear `Dockerfile`**:
    - Usar una imagen base de OpenJDK 21/25 (según `pom.xml`).
    - Configurar directorio de trabajo (`/app`).
    - Copiar el JAR generado (`target/*.jar`).
    - Exponer el puerto 8080.
    - Definir comando de entrada (`ENTRYPOINT`).
- [x] **Crear `docker-compose.yml`**:
    - **Servicio `app`**: Construir desde `.` o imagen específica. Depender de `db`.
    - **Servicio `db`**: Imagen `postgres:16`. Configurar variables de entorno (`POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`).
    - **Persistencia**: Mapear volumen para `db` (`postgres_data:/var/lib/postgresql/data`).
    - **Redes**: Definir una red compartida (ej: `pedidos-network`) para comunicación interna.

## 3. Actualización de `test-api.sh`
**Contexto**: El script actual prueba contra `localhost:8080` asumiendo que la app ya corre. Se debe robustecer para gestionar el ciclo de vida de los contenedores durante las pruebas.

- [x] **Gestión de Contenedores**:
    - Añadir comando para levantar entorno: `docker-compose up -d --build`.
    - Implementar "wait-for-it" o un bucle de espera usando `healthcheck` para asegurar que la app y BD estén listas antes de lanzar peticiones.
- [x] **Modificar Pruebas**:
    - Asegurar que `curl` apunte al puerto expuesto por el contenedor `app`.
- [x] **Limpieza**:
    - Añadir `trap` o paso final para ejecutar `docker-compose down` y limpiar recursos.

## 4. Validación Final
**Contexto**: Asegurar que todo funcione en conjunto como un sistema distribuido local.

- [x] **Prueba de Integración Manual**:
    - Ejecutar `./test-api.sh` y verificar todos los checks en verde.
- [x] **Verificación de Persistencia**:
    - Insertar datos, obtener un token.
    - Reiniciar contenedores (`docker-compose restart`).
    - Verificar que los datos persisten (consultar la BD).
- [x] **Documentación**:
    - Actualizar `README.md` con instrucciones breves:
        ```bash
        # Levantar entorno
        docker-compose up -d
        
        # Correr pruebas
        ./test-api.sh
        ```
