# Servicios de Procesamiento de Pedidos

Este proyecto es un servicio Spring Boot diseñado para el procesamiento de pedidos, incluyendo carga masiva vía CSV, validación y manejo de idempotencia. El servicio está contenerizado con Docker para facilitar su despliegue y ejecución.

## 📋 Prerrequisitos

Antes de comenzar, asegúrese de tener instalado lo siguiente en su sistema:

*   **Docker** y **Docker Compose**: Para la ejecución contenerizada del entorno.
*   **Java 17+** (Opcional): Si desea ejecutar la aplicación fuera de Docker o correr los tests localmente.
*   **Node.js & npm** (Opcional): Necesario solo si va a instalar Newman para las pruebas automatizadas de Postman.
*   **Git**: Para clonar y manejar el repositorio.

## ✅ Checklist de Inicialización

Antes de ejecutar el proyecto por primera vez, verifique:

- [ ] Docker Desktop está corriendo
- [ ] Puerto 8080 está disponible
- [ ] Git configurado con `core.autocrlf=false` (Windows)
- [ ] Permisos de ejecución en scripts: `chmod +x cargar_pedidos.sh mvnw` (Linux/Mac)
- [ ] (Opcional) Newman instalado: `npm install -g newman`
- [ ] Limpiar contenedores previos: `docker compose down -v`

## 🚀 Ejecución Local (Docker)

El proyecto está configurado con Docker Compose para levantar tanto la base de datos (PostgreSQL) como la aplicación.

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/angelRodrigo1606/servicios-pedidos.git
   cd servicios-pedidos
   ```
   nota:
   (Linux/Mac) Dar permisos de ejecución a los scripts
   chmod +x cargar_pedidos.sh mvnw y Limpiar cualquier contenedor previo
   docker compose down -v


2. **Construir y levantar los contenedores:**
   ```bash
   docker compose up --build
   ```
   
   La aplicación estará disponible en: http://localhost:8080

3. **Detener los servicios:**
   ```bash
   docker compose down
   ```

## 🧪 Pruebas y Scripts

### 1. Tests Unitarios (JUnit)
Para ejecutar las pruebas unitarias del proyecto:

```bash
./mvnw test
```

### 2. Pruebas de Integración con Postman (Newman)
Se incluye una colección de Postman (`postman-collection.json`) para pruebas automatizadas de los endpoints.

**Instalación de Newman (si no está instalado):**
```bash
npm install -g newman
```

**Ejecutar la colección:**
```bash
newman run postman-collection.json
```

### 3. Script de Carga Masiva
El script `cargar_pedidos.sh` permite probar la carga de archivos CSV de forma rápida desde la terminal.

**Dar permisos de ejecución:**
```bash
chmod +x cargar_pedidos.sh
```

**Ejecutar el script:**
```bash
./cargar_pedidos.sh
```

## 🔗 Endpoints Disponibles

### 🔓 SIN AUTENTICACIÓN

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) | Verificar estado del servicio |
| GET | [http://localhost:8080/api/test/quick-token](http://localhost:8080/api/test/quick-token) | Generar token JWT rápido (testuser) |
| GET | [http://localhost:8080/api/test/multi-tokens](http://localhost:8080/api/test/multi-tokens) | Generar múltiples tokens de prueba |
| POST | [http://localhost:8080/api/test/generate-token](http://localhost:8080/api/test/generate-token?username=testuser&expirationSeconds=3600&role=ROLE_USER) | Generar token personalizado |
| GET | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) | OpenApi |

### 🔒 REQUIERE AUTENTICACIÓN (Bearer Token)

| Método | Endpoint | Descripción | Headers Requeridos |
|--------|----------|-------------|-------------------|
| POST | [http://localhost:8080/pedidos/cargar](http://localhost:8080/pedidos/cargar) | Carga masiva de pedidos (CSV) | `Authorization: Bearer <token>`<br>`Idempotency-Key: <uuid>` |

---
**Notas:** 
- Los archivos de ejemplo para la carga se encuentran en la carpeta `/samples`.
- Asegúrese de que el puerto 8080 esté libre antes de iniciar Docker.

---

## 🔐 Seguridad

**⚠️ IMPORTANTE**: Los endpoints de generación de tokens en `/api/test/*` están diseñados ÚNICAMENTE para desarrollo y testing. 

**NO deben estar habilitados en producción.**

Para deshabilitarlos en producción, modifique el perfil de Spring o elimine el controlador `TestTokenController`.

## 🤝 Contribución

1. Fork el proyecto
2. Cree una rama para su feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit sus cambios (`git commit -am 'Agrega nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abra un Pull Request

---

## 📧 Contacto

Para preguntas o soporte, abra un issue en el repositorio de GitHub.

---

**Desarrollado con dedicación**