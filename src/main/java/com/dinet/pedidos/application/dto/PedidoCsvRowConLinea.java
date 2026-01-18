package com.dinet.pedidos.application.dto;

/**
 * Wrapper de PedidoCsvRow que incluye el número de línea.
 * Se utiliza después del parsing del CSV para pasar tanto los datos como el número de línea.
 */
public class PedidoCsvRowConLinea {
    private final PedidoCsvRow pedidoCsvRow;
    private final int numeroLinea;
    
    public PedidoCsvRowConLinea(PedidoCsvRow pedidoCsvRow, int numeroLinea) {
        this.pedidoCsvRow = pedidoCsvRow;
        this.numeroLinea = numeroLinea;
    }
    
    public String numeroPedido() {
        return pedidoCsvRow.getNumeroPedido();
    }
    
    public String clienteId() {
        return pedidoCsvRow.getClienteId();
    }
    
    public String fechaEntrega() {
        return pedidoCsvRow.getFechaEntrega();
    }
    
    public String estado() {
        return pedidoCsvRow.getEstado();
    }
    
    public String zonaEntrega() {
        return pedidoCsvRow.getZonaEntrega();
    }
    
    public String requiereRefrigeracion() {
        return pedidoCsvRow.getRequiereRefrigeracion();
    }
    
    public int numeroLinea() {
        return numeroLinea;
    }
    
    @Override
    public String toString() {
        return "PedidoCsvRowConLinea{" +
                "pedidoCsvRow=" + pedidoCsvRow +
                ", numeroLinea=" + numeroLinea +
                '}';
    }
}
