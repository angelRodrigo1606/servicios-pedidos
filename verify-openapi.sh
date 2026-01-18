#!/bin/bash

# OpenAPI Configuration Verification Script
# Verifica que la configuración de OpenAPI está correctamente instalada

set -e

BOLD='\033[1m'
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

BASE_URL="${1:-http://localhost:8080}"

echo -e "${BOLD}🔍 Verificando Configuración de OpenAPI${NC}"
echo "=========================================="
echo ""

# Check 1: OpenAPI JSON disponible
echo -e "${BOLD}[1/5] Verificando acceso a OpenAPI JSON...${NC}"
if curl -s -f "$BASE_URL/v3/api-docs" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ OpenAPI JSON accesible en $BASE_URL/v3/api-docs${NC}"
else
    echo -e "${RED}✗ No se puede acceder a $BASE_URL/v3/api-docs${NC}"
    exit 1
fi

# Check 2: Swagger UI disponible
echo -e "\n${BOLD}[2/5] Verificando acceso a Swagger UI...${NC}"
if curl -s -f "$BASE_URL/swagger-ui.html" > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Swagger UI accesible en $BASE_URL/swagger-ui.html${NC}"
else
    echo -e "${RED}✗ No se puede acceder a $BASE_URL/swagger-ui.html${NC}"
    exit 1
fi

# Check 3: Verificar información de la API
echo -e "\n${BOLD}[3/5] Verificando información de la API...${NC}"
TITLE=$(curl -s "$BASE_URL/v3/api-docs" | jq -r '.info.title')
VERSION=$(curl -s "$BASE_URL/v3/api-docs" | jq -r '.info.version')
echo -e "${GREEN}✓ Título: $TITLE${NC}"
echo -e "${GREEN}✓ Versión: $VERSION${NC}"

# Check 4: Verificar esquema de seguridad
echo -e "\n${BOLD}[4/5] Verificando esquema de seguridad JWT...${NC}"
SECURITY_SCHEME=$(curl -s "$BASE_URL/v3/api-docs" | jq -r '.components.securitySchemes | keys[]' 2>/dev/null)
if [[ "$SECURITY_SCHEME" == *"Bearer"* ]]; then
    echo -e "${GREEN}✓ Esquema de seguridad: Bearer Authentication${NC}"
    BEARER_TYPE=$(curl -s "$BASE_URL/v3/api-docs" | jq -r '.components.securitySchemes."Bearer Authentication".type')
    BEARER_FORMAT=$(curl -s "$BASE_URL/v3/api-docs" | jq -r '.components.securitySchemes."Bearer Authentication".bearerFormat')
    echo -e "${GREEN}  - Type: $BEARER_TYPE${NC}"
    echo -e "${GREEN}  - Format: $BEARER_FORMAT${NC}"
else
    echo -e "${YELLOW}⚠ No se encontró esquema Bearer. Valores encontrados: $SECURITY_SCHEME${NC}"
fi

# Check 5: Verificar endpoints documentados
echo -e "\n${BOLD}[5/5] Verificando endpoints documentados...${NC}"
ENDPOINTS=$(curl -s "$BASE_URL/v3/api-docs" | jq -r '.paths | keys[]' | sort)
ENDPOINT_COUNT=$(echo "$ENDPOINTS" | wc -l)
echo -e "${GREEN}✓ Total de endpoints: $ENDPOINT_COUNT${NC}"
echo -e "${GREEN}Endpoints:${NC}"
echo "$ENDPOINTS" | sed 's/^/  /'

# Verificación final
echo ""
echo -e "${BOLD}=========================================="
echo -e "✓ Todas las verificaciones completadas"
echo "=========================================${NC}"
echo ""
echo -e "${BOLD}URLs importantes:${NC}"
echo -e "  📖 Swagger UI:  ${GREEN}$BASE_URL/swagger-ui.html${NC}"
echo -e "  📄 OpenAPI JSON: ${GREEN}$BASE_URL/v3/api-docs${NC}"
echo ""
echo -e "${BOLD}Próximos pasos:${NC}"
echo "  1. Abre Swagger UI en tu navegador"
echo "  2. Ve a GET /api/test/quick-token para obtener un token"
echo "  3. Haz click en 'Authorize' y pega: Bearer <token>"
echo "  4. Prueba el endpoint POST /api/pedidos/cargar"
echo ""
