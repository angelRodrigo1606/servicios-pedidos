#!/bin/bash
# Script automatizado para carga de pedidos
# Uso: ./cargar_pedidos.sh
# Carga múltiples archivos CSV de prueba

API_URL="http://localhost:8080"

# Lista de archivos a cargar
FILES=(
    "./samples/valid_orders.csv"
    "./samples/invalid_orders.csv"
    "./samples/mixed_orders.csv"
    "./samples/valid_orders_mil.csv"
)

# Colores
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
YELLOW='\033[0;33m'
NC='\033[0m'

echo -e "${BLUE}=== Automatización de Carga de Pedidos ===${NC}"
echo -e "Archivos a cargar: ${#FILES[@]}"

# 1. Verificar si la API está arriba
echo -e "\n${YELLOW}1. Verificando conexión con la API...${NC}"
if ! curl -s --head "${API_URL}/actuator/health" > /dev/null; then
    echo -e "${RED}Error: La API no parece estar respondiendo en ${API_URL}${NC}"
    echo "Asegúrate de que el contenedor Docker esté corriendo."
    exit 1
fi
echo -e "${GREEN}API disponible.${NC}"

# 2. Generar token (uno solo para todas las cargas)
echo -e "\n${YELLOW}2. Generando token...${NC}"
TOKEN_RESPONSE=$(curl -s "${API_URL}/api/test/quick-token")

# Extraer token usando jq o fallback a grep/sed
if command -v jq &> /dev/null; then
    ACCESS_TOKEN=$(echo "$TOKEN_RESPONSE" | jq -r '.accessToken')
else
    ACCESS_TOKEN=$(echo "$TOKEN_RESPONSE" | grep -o '"accessToken": *"[^"]*"' | sed 's/"accessToken": *"//;s/"//')
fi

if [ -z "$ACCESS_TOKEN" ] || [ "$ACCESS_TOKEN" == "null" ]; then
    echo -e "${RED}Error al obtener el token.${NC}"
    echo "Respuesta: $TOKEN_RESPONSE"
    exit 1
fi
echo -e "${GREEN}Token generado correctamente.${NC}"

# Función para generar UUID
generate_uuid() {
    if command -v uuidgen &> /dev/null; then
        uuidgen
    else
        cat /proc/sys/kernel/random/uuid
    fi
}

# Función para cargar un archivo
cargar_archivo() {
    local FILE_PATH="$1"
    local FILE_NUM="$2"
    local TOTAL_FILES="$3"
    
    echo -e "\n${BLUE}----------------------------------------${NC}"
    echo -e "${YELLOW}Cargando archivo ${FILE_NUM}/${TOTAL_FILES}: ${FILE_PATH}${NC}"
    
    # Verificar que el archivo existe
    if [ ! -f "$FILE_PATH" ]; then
        echo -e "${RED}Error: El archivo no existe: $FILE_PATH${NC}"
        return 1
    fi
    
    # Generar UUID único para este archivo
    local UUID=$(generate_uuid)
    echo -e "UUID: ${BLUE}$UUID${NC}"
    
    # Enviar archivo
    RESPONSE=$(curl -s -X POST "${API_URL}/pedidos/cargar" \
              -H "Authorization: Bearer $ACCESS_TOKEN" \
              -H "Idempotency-Key: $UUID" \
              -F "file=@$FILE_PATH")
    
    echo -e "Respuesta:"
    if command -v jq &> /dev/null; then
        echo "$RESPONSE" | jq '.'
    else
        echo "$RESPONSE"
    fi
}

# 3. Cargar todos los archivos
echo -e "\n${YELLOW}3. Iniciando carga de archivos...${NC}"

TOTAL=${#FILES[@]}
CURRENT=0

for FILE in "${FILES[@]}"; do
    CURRENT=$((CURRENT + 1))
    cargar_archivo "$FILE" "$CURRENT" "$TOTAL"
done

echo -e "\n${BLUE}----------------------------------------${NC}"
echo -e "${GREEN}Proceso finalizado. Se procesaron ${TOTAL} archivos.${NC}"
