#!/bin/bash
# Script automatizado para carga de pedidos
# Uso: ./cargar_pedidos.sh [ruta_archivo_csv]

API_URL="http://localhost:8080"
DEFAULT_FILE="./samples/valid_orders.csv"
FILE_PATH="${1:-$DEFAULT_FILE}"

# Colores
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}=== Automatización de Carga de Pedidos ===${NC}"

# 1. Verificar si la API está arriba
if ! curl -s --head "${API_URL}/actuator/health" > /dev/null; then
    echo -e "${RED}Error: La API no parece estar respondiendo en ${API_URL}${NC}"
    echo "Asegúrate de que el contenedor Docker esté corriendo."
    exit 1
fi

# Verificar archivo
if [ ! -f "$FILE_PATH" ]; then
    echo -e "${RED}Error: El archivo no existe: $FILE_PATH${NC}"
    echo "Uso: ./cargar_pedidos.sh [ruta_al_archivo.csv]"
    exit 1
fi

echo -e "\n1. Generando token..."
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

# 2. Generar UUID
echo -e "\n2. Generando UUID..."
if command -v uuidgen &> /dev/null; then
    UUID=$(uuidgen)
else
    # Fallback si uuidgen no existe
    UUID=$(cat /proc/sys/kernel/random/uuid)
fi
echo -e "UUID: ${BLUE}$UUID${NC}"

# 3. Cargar Pedidos
echo -e "\n3. Enviando archivo: $FILE_PATH"
RESPONSE=$(curl -s -X POST "${API_URL}/pedidos/cargar" \
          -H "Authorization: Bearer $ACCESS_TOKEN" \
          -H "Idempotency-Key: $UUID" \
          -F "file=@$FILE_PATH")

echo -e "\nRespuesta del servidor:"
if command -v jq &> /dev/null; then
    echo "$RESPONSE" | jq '.'
else
    echo "$RESPONSE"
fi

echo -e "\n${GREEN}Proceso finalizado.${NC}"
