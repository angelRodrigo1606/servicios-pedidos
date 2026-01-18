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

    @CsvBindByName(column = "numeroPedido", required = true)
    private String numeroPedido;

    @CsvBindByName(column = "clienteId", required = true)
    private String clienteId;

    @CsvBindByName(column = "fechaEntrega", required = true)
    private String fechaEntrega;

    @CsvBindByName(column = "estado", required = true)
    private String estado;

    @CsvBindByName(column = "zonaId", required = true)
    private String zonaEntrega;

    @CsvBindByName(column = "requiereRefrigeracion", required = true)
    private String requiereRefrigeracion;
}
