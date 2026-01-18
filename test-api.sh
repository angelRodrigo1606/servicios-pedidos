#!/bin/bash

# =============================================================================
# Script de Testing - Servicios Pedidos
# =============================================================================
# Este script proporciona ejemplos de cómo obtener tokens JWT y hacer
# requests a los endpoints protegidos de la aplicación.
# =============================================================================

set -e

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuración
API_URL="${API_URL:-http://localhost:8080}"
HEALTH_ENDPOINT="/actuator/health"
TOKEN_ENDPOINT="/api/test/quick-token"
QUICK_TOKEN_ENDPOINT="/api/test/quick-token"
MULTI_TOKEN_ENDPOINT="/api/test/multi-tokens"
CARGAR_PEDIDOS_ENDPOINT="/pedidos/cargar"

# Funciones auxiliares
function print_header() {
    echo -e "\n${BLUE}========================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}========================================${NC}\n"
}

function print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

function print_error() {
    echo -e "${RED}✗ $1${NC}"
}

function print_info() {
    echo -e "${YELLOW}ℹ $1${NC}"
}

function cleanup() {
    print_header "Limpieza de Contenedores"
    docker compose down
    print_success "Entorno Docker detenido."
}

function wait_for_service() {
    print_info "Esperando a que el servicio esté disponible en $API_URL..."
    local retries=30
    local count=0
    while [ $count -lt $retries ]; do
        if curl -s "$API_URL$HEALTH_ENDPOINT" | grep -q "UP"; then
            print_success "Servicio arriba!"
            return 0
        fi
        count=$((count + 1))
        echo -n "."
        sleep 2
    done
    print_error "El servicio no levantó después de $((retries * 2)) segundos."
    exit 1
}

# Trap para asegurar limpieza al salir (ctrl+c o error)
trap cleanup EXIT

# =============================================================================
# 0. PREPARACIÓN DEL ENTORNO
# =============================================================================
print_header "0. Preparación del Entorno (Docker)"

print_info "Construyendo el proyecto (Maven)..."
./mvnw clean package -DskipTests || mvn clean package -DskipTests

print_info "Levantando contenedores..."
docker compose up -d --build

wait_for_service

# =============================================================================
# 1. VERIFICAR HEALTH
# =============================================================================
print_header "1. Verificar estado de la aplicación"

echo "GET $API_URL$HEALTH_ENDPOINT"
RESPONSE=$(curl -s "$API_URL$HEALTH_ENDPOINT")
echo "$RESPONSE" | jq '.' 2>/dev/null || echo "$RESPONSE"

# =============================================================================
# 2. GENERAR TOKEN RÁPIDO
# =============================================================================
print_header "2. Generar Token JWT (Rápido)"

echo "POST $API_URL$QUICK_TOKEN_ENDPOINT"
TOKEN_RESPONSE=$(curl -s -X GET "$API_URL$QUICK_TOKEN_ENDPOINT")
echo "$TOKEN_RESPONSE" | jq '.' 2>/dev/null || echo "$TOKEN_RESPONSE"

# Extraer el token
TOKEN=$(echo "$TOKEN_RESPONSE" | jq -r '.accessToken' 2>/dev/null)

if [ -z "$TOKEN" ] || [ "$TOKEN" = "null" ]; then
    print_error "No se pudo obtener el token"
    exit 1
fi

print_success "Token obtenido exitosamente"
echo "Token: ${TOKEN:0:50}..."

# =============================================================================
# 3. DECODIFICAR TOKEN (opcional, requiere jq)
# =============================================================================
print_header "3. Contenido del Token JWT"

# Función para decodificar JWT
decode_jwt() {
    local token=$1
    local part=$2
    
    # Agrega padding si es necesario
    local padded="${token}=="
    echo "$padded" | cut -d'.' -f$part | sed 's/-/+/g; s/_/\//g' | base64 -d 2>/dev/null | jq '.' 2>/dev/null || echo "No se pudo decodificar"
}

echo "Header:"
decode_jwt "$TOKEN" 1

echo -e "\nPayload:"
decode_jwt "$TOKEN" 2

# =============================================================================
# 4. GENERAR MÚLTIPLES TOKENS
# =============================================================================
print_header "4. Generar Múltiples Tokens"

echo "GET $API_URL$MULTI_TOKEN_ENDPOINT"
MULTI_RESPONSE=$(curl -s "$API_URL$MULTI_TOKEN_ENDPOINT")
echo "$MULTI_RESPONSE" | jq '.' 2>/dev/null || echo "$MULTI_RESPONSE"

# =============================================================================
# 5. CREAR ARCHIVO CSV DE PRUEBA
# =============================================================================
print_header "5. Preparar Archivo CSV de Prueba"

# Crear archivo CSV temporal
CSV_FILE="/tmp/pedidos_test.csv"
cat > "$CSV_FILE" << 'EOF'
numeroPedido,clienteId,zonaId,estado,fechaEntrega,requiereRefrigeracion,descripcion
PED001,1,1,PENDIENTE,2026-02-01,false,Pedido de prueba 1
PED002,1,1,PENDIENTE,2026-02-02,true,Pedido con refrigeración
PED003,2,2,PENDIENTE,2026-02-03,false,Pedido de prueba 3
EOF

print_success "Archivo CSV creado: $CSV_FILE"
echo "Contenido:"
cat "$CSV_FILE"

# =============================================================================
# 6. CARGAR PEDIDOS
# =============================================================================
print_header "6. Cargar Pedidos (Endpoint Protegido)"

# Generar UUID para idempotency key
IDEMPOTENCY_KEY=$(uuidgen)

echo "POST $API_URL$CARGAR_PEDIDOS_ENDPOINT"
echo "Headers:"
echo "  Authorization: Bearer <token>"
echo "  Idempotency-Key: $IDEMPOTENCY_KEY"
echo ""

RESPONSE=$(curl -s -X POST "$API_URL$CARGAR_PEDIDOS_ENDPOINT" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Idempotency-Key: $IDEMPOTENCY_KEY" \
    -F "file=@$CSV_FILE")

echo "Respuesta:"
echo "$RESPONSE" | jq '.' 2>/dev/null || echo "$RESPONSE"

# =============================================================================
# 7. INTENTAR ACCESO SIN AUTENTICACIÓN
# =============================================================================
print_header "7. Intentar Acceso sin Token (Debe ser rechazado)"

echo "POST $API_URL$CARGAR_PEDIDOS_ENDPOINT (sin Authorization header)"
RESPONSE=$(curl -s -X POST "$API_URL$CARGAR_PEDIDOS_ENDPOINT" \
    -H "Idempotency-Key: $IDEMPOTENCY_KEY" \
    -F "file=@$CSV_FILE")

echo "Respuesta (esperado: 401 Unauthorized):"
echo "$RESPONSE" | jq '.' 2>/dev/null || echo "$RESPONSE"

# =============================================================================
# 8. PRUEBA CON TOKEN EXPIRADO
# =============================================================================
print_header "8. Generar Token con Expiración Corta"

echo "POST $API_URL$TOKEN_ENDPOINT?expirationSeconds=1"
SHORT_LIVED_TOKEN=$(curl -s "$API_URL$TOKEN_ENDPOINT?username=testuser&expirationSeconds=1" | jq -r '.accessToken' 2>/dev/null)

print_success "Token creado con expiración de 1 segundo"
echo "Esperando 2 segundos para que expire..."
sleep 2

echo "Intentando usar token expirado:"
RESPONSE=$(curl -s -X POST "$API_URL$CARGAR_PEDIDOS_ENDPOINT" \
    -H "Authorization: Bearer $SHORT_LIVED_TOKEN" \
    -H "Idempotency-Key: $(uuidgen)" \
    -F "file=@$CSV_FILE")

echo "Respuesta (esperado: 401 Unauthorized):"
echo "$RESPONSE" | jq '.code' 2>/dev/null || echo "$RESPONSE"

# =============================================================================
# 9. PROBAR VALIDACIÓN DE ARCHIVO VACÍO
# =============================================================================
print_header "9. Validar Rechazo de Archivo Vacío"

EMPTY_FILE="/tmp/empty.csv"
touch "$EMPTY_FILE"

echo "POST $API_URL$CARGAR_PEDIDOS_ENDPOINT con archivo vacío"
RESPONSE=$(curl -s -X POST "$API_URL$CARGAR_PEDIDOS_ENDPOINT" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Idempotency-Key: $(uuidgen)" \
    -F "file=@$EMPTY_FILE")

echo "Respuesta (esperado: 400 Bad Request):"
echo "$RESPONSE" | jq '.' 2>/dev/null || echo "$RESPONSE"

# =============================================================================
# 10. PROBAR VALIDACIÓN DE TIPO DE ARCHIVO
# =============================================================================
print_header "10. Validar Rechazo de Archivo No-CSV"

TXT_FILE="/tmp/test.txt"
echo "Este es un archivo de texto" > "$TXT_FILE"

echo "POST $API_URL$CARGAR_PEDIDOS_ENDPOINT con archivo .txt"
RESPONSE=$(curl -s -X POST "$API_URL$CARGAR_PEDIDOS_ENDPOINT" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Idempotency-Key: $(uuidgen)" \
    -F "file=@$TXT_FILE")

echo "Respuesta (esperado: 400 Bad Request):"
echo "$RESPONSE" | jq '.' 2>/dev/null || echo "$RESPONSE"

# =============================================================================
# Cleanup Archivos Temporales
# =============================================================================
print_header "Limpieza de Archivos"

rm -f "$CSV_FILE" "$EMPTY_FILE" "$TXT_FILE"
print_success "Archivos temporales eliminados"

# =============================================================================
# Resumen
# =============================================================================
print_header "Resumen de Testing"

echo "Token de prueba: ${TOKEN:0:50}..."
echo "Idempotency Key ejemplo: $IDEMPOTENCY_KEY"
echo ""
print_info "Para más información, consulta:"
echo "  - README.md"
echo "  - SECURITY_CONFIG.md"
echo "  - http://$API_URL/swagger-ui.html"

echo ""
print_success "Testing completado"
# La función cleanup definida en el trap se ejecutará automáticamente aquí

