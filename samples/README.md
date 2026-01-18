# CSV Samples para Pruebas

Archivos CSV de ejemplo para pruebas del sistema de carga de pedidos.

## Archivos

### valid_orders.csv
- **Propósito**: Pruebas con datos completamente válidos
- **Cantidad**: 10 pedidos válidos
- **Características**:
  - Clientes existentes (IDs: 1-4)
  - Zonas válidas (Z1-Z4)
  - Fechas futuras (febrero-marzo 2026)
  - Variedad de estados de refrigeración
  - Números de pedido únicos

**Caso de uso**: Verificar que la carga exitosa guarda todos los pedidos correctamente

---

### invalid_orders.csv
- **Propósito**: Pruebas con errores de validación variados
- **Cantidad**: 15 pedidos con errores
- **Errores incluidos**:
  1. **Cliente no existe** (2 registros):
     - `INVALID-001` con cliente_id=999
     - `INVALID-010` con cliente_id=5

  2. **Zona no existe** (2 registros):
     - `INVALID-002` con zona=Z999
     - `INVALID-009` con zona=Z5

  3. **Fecha pasada** (3 registros):
     - `INVALID-003` con fecha=2025-12-31
     - `INVALID-004` con fecha=2025-11-15
     - `INVALID-005` con fecha=2025-01-01

  4. **Estado inválido** (2 registros):
     - `INVALID-006` con estado=INVALIDO
     - `INVALID-007` con estado=invalid_state

  5. **Refrigeración no soportada en zona** (3 registros):
     - `INVALID-008` (duplicado) con refrigerado=true
     - `INVALID-011` con refrigerado=true
     - `INVALID-012` con refrigerado=true

  6. **Número de pedido duplicado** (1 registro):
     - `INVALID-008` aparece dos veces

  7. **Combinación de errores** (2 registros):
     - `INVALID-013` refrigerado en zona no apropiada
     - `INVALID-014` refrigerado en zona no apropiada

**Caso de uso**: Verificar que todos los tipos de errores son detectados y reportados correctamente

---

### mixed_orders.csv
- **Propósito**: Pruebas realistas con mezcla de datos válidos e inválidos
- **Cantidad**: 50 pedidos (35 válidos + 15 inválidos)
- **Distribución**:
  - 35 pedidos válidos distribuidos
  - 8 pedidos con cliente no existe
  - 2 pedidos con zona no existe
  - 2 pedidos con fecha pasada
  - 1 pedido con estado inválido
  - 2 pedidos con refrigeración no soportada

**Caso de uso**: Pruebas de carga realista, verificar separación correcta entre válidos e inválidos, batch processing

---

## Formato CSV

Cada línea tiene el formato:
```
NUMERO_PEDIDO,CLIENTE_ID,ZONA_ID,FECHA_ENTREGA,REFRIGERADO
```

### Campos:
- **NUMERO_PEDIDO**: Identificador único del pedido (string)
- **CLIENTE_ID**: ID del cliente (entero, debe existir)
- **ZONA_ID**: Identificador de zona de entrega (string, debe existir)
- **FECHA_ENTREGA**: Fecha de entrega (YYYY-MM-DD, debe ser futura)
- **REFRIGERADO**: Indicador de necesidad de refrigeración (true/false)

### Notas de Validación:
- Las zonas Z1, Z2, Z3, Z4 existen en la BD de prueba
- Los clientes con ID 1, 2, 3, 4 existen en la BD de prueba
- Todas las fechas deben ser posteriores a hoy
- La refrigeración solo es soportada en ciertas zonas

---

## Uso en Tests

### Para tests de integración:
```java
InputStream inputStream = new FileInputStream("samples/valid_orders.csv");
ResultadoCarga resultado = cargarPedidosUseCase.ejecutar(inputStream, "test-key");
```

### Para tests de API REST:
```bash
curl -X POST http://localhost:8080/pedidos/cargar \
  -H "Authorization: Bearer token" \
  -H "Idempotency-Key: key-1" \
  -F "archivo=@samples/mixed_orders.csv"
```

---

## Encoding

Todos los archivos están codificados en UTF-8 sin BOM.

