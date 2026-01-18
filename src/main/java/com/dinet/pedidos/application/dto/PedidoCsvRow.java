package com.dinet.pedidos.application.dto;

import com.opencsv.bean.CsvBindByName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO que representa una fila del archivo CSV de pedidos.
 * Utiliza Lombok para generar getters, setters y constructores.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoCsvRow {
    
    @CsvBindByName(column = "numero_pedido", required = true)
    private String numeroPedido;
    
    @CsvBindByName(column = "cliente_id", required = true)
    private String clienteId;
    
    @CsvBindByName(column = "fecha_entrega", required = true)
    private String fechaEntrega;
    
    @CsvBindByName(column = "estado", required = true)
    private String estado;
    
    @CsvBindByName(column = "zona_entrega", required = true)
    private String zonaEntrega;
    
    @CsvBindByName(column = "requiere_refrigeracion", required = true)
    private String requiereRefrigeracion;
}
