package com.dinet.pedidos.application.usecase;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dinet.pedidos.application.dto.ErrorCarga;
import com.dinet.pedidos.application.dto.PedidoCsvRow;
import com.dinet.pedidos.application.dto.PedidoCsvRowConLinea;
import com.dinet.pedidos.application.dto.ResultadoCarga;
import com.dinet.pedidos.application.port.in.CargarPedidosUseCase;
import com.dinet.pedidos.application.port.out.IdempotenciaPort;
import com.dinet.pedidos.domain.exception.DomainException;
import com.dinet.pedidos.domain.exception.TipoError;
import com.dinet.pedidos.domain.model.Cliente;
import com.dinet.pedidos.domain.model.ClienteId;
import com.dinet.pedidos.domain.model.EstadoPedido;
import com.dinet.pedidos.domain.model.NumeroPedido;
import com.dinet.pedidos.domain.model.Pedido;
import com.dinet.pedidos.domain.model.Zona;
import com.dinet.pedidos.domain.model.ZonaId;
import com.dinet.pedidos.domain.port.ClienteRepository;
import com.dinet.pedidos.domain.port.PedidoRepository;
import com.dinet.pedidos.domain.port.ZonaRepository;
import com.dinet.pedidos.domain.service.ValidadorPedido;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio que implementa el caso de uso de carga masiva de pedidos desde CSV.
 * Procesa archivos CSV en batches, valida cada fila y persiste los pedidos
 * válidos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CargarPedidosService implements CargarPedidosUseCase {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ZonaRepository zonaRepository;
    private final IdempotenciaPort idempotenciaPort;
    private final ValidadorPedido validadorPedido;

    @Value("${batch.size:100}")
    private int batchSize;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override
    @Transactional
    public ResultadoCarga ejecutar(InputStream archivoCSV, String idempotencyKey) {
        log.info("Iniciando carga de pedidos. IdempotencyKey: {}", idempotencyKey);

        try {
            // Leer el archivo completo en memoria para poder usarlo múltiples veces
            byte[] contenidoArchivo = leerArchivoCompleto(archivoCSV);
            log.debug("Archivo leído en memoria. Tamaño: {} bytes", contenidoArchivo.length);

            // 1. Calcular hash SHA-256 del archivo
            String archivoHash = idempotenciaPort.calcularHashSHA256(contenidoArchivo);
            log.info("Hash del archivo calculado: {}", archivoHash);

            // 2. Verificar idempotencia
            if (idempotenciaPort.verificarIdempotencia(idempotencyKey, archivoHash)) {
                log.warn("Carga duplicada detectada. IdempotencyKey: {}, Hash: {}", idempotencyKey, archivoHash);
                return ResultadoCarga.builder()
                        .totalProcesados(0)
                        .exitosos(0)
                        .fallidos(0)
                        .errores(Collections.emptyList())
                        .exitoso(true)
                        .mensaje("Carga ya procesada anteriormente (idempotencia)")
                        .build();
            }

            // 3. Parsear CSV a List<PedidoCsvRow>
            List<PedidoCsvRowConLinea> filas = parsearCSV(contenidoArchivo);
            log.info("CSV parseado. Total de filas: {}", filas.size());

            // 4. Procesar en batches
            List<ErrorCarga> todosLosErrores = new ArrayList<>();
            int totalExitosos = 0;
            int totalFallidos = 0;
            Set<String> pedidosProcesadosEnRequest = new java.util.HashSet<>();

            for (int i = 0; i < filas.size(); i += batchSize) {
                int fin = Math.min(i + batchSize, filas.size());
                List<PedidoCsvRowConLinea> batch = filas.subList(i, fin);
                int numeroBatch = (i / batchSize) + 1;

                log.info("Procesando batch {} (filas {} a {})", numeroBatch, i + 1, fin);

                ResultadoBatch resultadoBatch = procesarBatch(batch, numeroBatch, pedidosProcesadosEnRequest);
                todosLosErrores.addAll(resultadoBatch.errores());
                totalExitosos += resultadoBatch.exitosos();
                totalFallidos += resultadoBatch.fallidos();
            }

            // 5. Registrar carga en idempotencia
            try {
                idempotenciaPort.registrarCarga(idempotencyKey, archivoHash);
                log.info("Carga registrada en idempotencia. IdempotencyKey: {}, Hash: {}", idempotencyKey, archivoHash);
            } catch (Exception e) {
                // Si falla el registro de idempotencia (por rollback, duplicado, etc.), no
                // debemos fallar la respuesta principal
                // ya que los pedidos fueron procesados exitosamente.
                log.warn("No se pudo registrar la clave de idempotencia (ignorable). Error: {}", e.getMessage());
            }

            // 6. Construir y retornar ResultadoCarga
            int totalProcesados = filas.size();
            boolean exitoso = totalFallidos == 0;
            String mensaje = exitoso
                    ? String.format("Carga completada exitosamente. %d pedidos cargados", totalExitosos)
                    : String.format("Carga completada con errores. %d exitosos, %d fallidos", totalExitosos,
                            totalFallidos);

            log.info("Carga finalizada. Total: {}, Exitosos: {}, Fallidos: {}", totalProcesados, totalExitosos,
                    totalFallidos);

            return ResultadoCarga.builder()
                    .totalProcesados(totalProcesados)
                    .exitosos(totalExitosos)
                    .fallidos(totalFallidos)
                    .errores(todosLosErrores)
                    .exitoso(exitoso)
                    .mensaje(mensaje)
                    .build();

        } catch (Exception e) {
            log.error("Error inesperado durante la carga de pedidos", e);
            throw new RuntimeException("Error al procesar la carga de pedidos: " + e.getMessage(), e);
        }
    }

    /**
     * Lee el archivo completo en memoria.
     */
    private byte[] leerArchivoCompleto(InputStream archivoCSV) {
        try {
            return archivoCSV.readAllBytes();
        } catch (Exception e) {
            log.error("Error al leer archivo completo", e);
            throw new RuntimeException("Error al leer el archivo: " + e.getMessage(), e);
        }
    }

    /**
     * Parsea el archivo CSV a una lista de PedidoCsvRow.
     */
    private List<PedidoCsvRowConLinea> parsearCSV(byte[] contenidoArchivo) {
        try {
            java.io.ByteArrayInputStream byteArrayInputStream = new java.io.ByteArrayInputStream(contenidoArchivo);
            InputStreamReader reader = new InputStreamReader(byteArrayInputStream, StandardCharsets.UTF_8);
            CsvToBean<PedidoCsvRow> csvToBean = new CsvToBeanBuilder<PedidoCsvRow>(reader)
                    .withType(PedidoCsvRow.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .build();

            List<PedidoCsvRow> filas = csvToBean.parse();

            // Asignar número de línea a cada fila (empezando desde 2, ya que la línea 1 es
            // el encabezado)
            return IntStream.range(0, filas.size())
                    .mapToObj(i -> new PedidoCsvRowConLinea(filas.get(i), i + 2))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error al parsear CSV", e);
            throw new RuntimeException("Error al parsear el archivo CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Procesa un batch de filas CSV.
     */
    private ResultadoBatch procesarBatch(List<PedidoCsvRowConLinea> batch, int numeroBatch,
            Set<String> pedidosProcesadosEnRequest) {
        log.debug("Procesando batch {}. Filas: {}", numeroBatch, batch.size());

        // a. Extraer todos los clienteIds únicos del batch
        Set<ClienteId> clienteIds = batch.stream()
                .map(row -> {
                    try {
                        return new ClienteId(row.clienteId());
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Cargar clientes en memoria
        Map<ClienteId, Cliente> clientesMap = clienteRepository.buscarPorIds(clienteIds);
        log.debug("Clientes cargados para batch {}: {}", numeroBatch, clientesMap.size());

        // b. Extraer todos los zonaIds únicos del batch
        Set<ZonaId> zonaIds = batch.stream()
                .map(row -> {
                    try {
                        return new ZonaId(row.zonaEntrega());
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Cargar zonas en memoria
        Map<ZonaId, Zona> zonasMap = zonaRepository.buscarPorIds(zonaIds);
        log.debug("Zonas cargadas para batch {}: {}", numeroBatch, zonasMap.size());

        // c. Extraer todos los numerosPedido del batch
        List<NumeroPedido> numerosPedido = batch.stream()
                .map(row -> {
                    try {
                        return new NumeroPedido(row.numeroPedido());
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // Verificar duplicados con pedidoRepository
        List<NumeroPedido> numerosDuplicados = pedidoRepository.existenPorNumerosPedidos(numerosPedido);
        Set<String> numerosDuplicadosSet = numerosDuplicados.stream()
                .map(NumeroPedido::getValor)
                .collect(Collectors.toSet());
        log.debug("Números de pedido duplicados en batch {}: {}", numeroBatch, numerosDuplicadosSet.size());

        // d. Validar cada fila del batch
        List<Pedido> pedidosValidos = new ArrayList<>();
        List<ErrorCarga> erroresBatch = new ArrayList<>();

        for (PedidoCsvRowConLinea fila : batch) {

            // Validar duplicados dentro del mismo archivo
            if (pedidosProcesadosEnRequest.contains(fila.numeroPedido())) {
                erroresBatch.add(ErrorCarga.builder()
                        .linea(fila.numeroLinea())
                        .numeroPedido(fila.numeroPedido())
                        .tipoError(TipoError.DUPLICADO.name())
                        .mensaje("Duplicado en el archivo: El número de pedido ya apareció previamente en este archivo")
                        .build());
                continue;
            }
            pedidosProcesadosEnRequest.add(fila.numeroPedido());

            Optional<ErrorCarga> error = validarFila(fila, clientesMap, zonasMap, numerosDuplicadosSet);

            if (error.isPresent()) {
                erroresBatch.add(error.get());
                continue;
            }

            // Crear pedido si es válido
            try {
                Pedido pedido = crearPedidoDesdeFila(fila, clientesMap, zonasMap);
                pedidosValidos.add(pedido);
            } catch (Exception e) {
                log.warn("Error al crear pedido desde fila {}: {}", fila.numeroLinea(), e.getMessage());
                erroresBatch.add(ErrorCarga.builder()
                        .linea(fila.numeroLinea())
                        .numeroPedido(fila.numeroPedido())
                        .tipoError("ERROR_INESPERADO")
                        .mensaje("Error al crear pedido: " + e.getMessage())
                        .build());
            }
        }

        // e. Guardar válidos en batch
        if (!pedidosValidos.isEmpty()) {
            pedidoRepository.guardarTodos(pedidosValidos);
            log.info("Batch {}: {} pedidos guardados exitosamente", numeroBatch, pedidosValidos.size());
        }

        int exitosos = pedidosValidos.size();
        int fallidos = erroresBatch.size();

        log.info("Batch {} procesado. Exitosos: {}, Fallidos: {}", numeroBatch, exitosos, fallidos);

        return new ResultadoBatch(exitosos, fallidos, erroresBatch);
    }

    /**
     * Valida una fila del CSV y retorna un error si es inválida.
     */
    private Optional<ErrorCarga> validarFila(
            PedidoCsvRowConLinea fila,
            Map<ClienteId, Cliente> clientesMap,
            Map<ZonaId, Zona> zonasMap,
            Set<String> numerosDuplicadosSet) {
        // Validar número de pedido
        try {
            validadorPedido.validarNumeroPedido(fila.numeroPedido());
        } catch (DomainException e) {
            return Optional.of(crearErrorCarga(fila, e));
        } catch (Exception e) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.NUMERO_PEDIDO_INVALIDO.name())
                    .mensaje("Número de pedido inválido: " + e.getMessage())
                    .build());
        }

        // Verificar duplicado
        if (numerosDuplicadosSet.contains(fila.numeroPedido())) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.DUPLICADO.name())
                    .mensaje("El número de pedido ya existe en el sistema")
                    .build());
        }

        // Validar cliente
        ClienteId clienteId;
        try {
            clienteId = new ClienteId(fila.clienteId());
        } catch (IllegalArgumentException e) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.CLIENTE_NO_ENCONTRADO.name())
                    .mensaje("ID de cliente inválido: " + e.getMessage())
                    .build());
        }

        Cliente cliente = clientesMap.get(clienteId);
        if (cliente == null) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.CLIENTE_NO_ENCONTRADO.name())
                    .mensaje("Cliente con ID '" + clienteId.getValor() + "' no encontrado")
                    .build());
        }

        if (!cliente.isActivo()) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.CLIENTE_NO_ENCONTRADO.name())
                    .mensaje("Cliente con ID '" + clienteId.getValor() + "' no está activo")
                    .build());
        }

        // Validar zona
        ZonaId zonaId;
        try {
            zonaId = new ZonaId(fila.zonaEntrega());
        } catch (IllegalArgumentException e) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.ZONA_INVALIDA.name())
                    .mensaje("ID de zona inválido: " + e.getMessage())
                    .build());
        }

        Zona zona = zonasMap.get(zonaId);
        if (zona == null) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.ZONA_INVALIDA.name())
                    .mensaje("Zona con ID '" + zonaId.getValor() + "' no encontrada")
                    .build());
        }

        // Validar fecha
        LocalDate fechaEntrega;
        try {
            fechaEntrega = LocalDate.parse(fila.fechaEntrega(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.FECHA_INVALIDA.name())
                    .mensaje("Formato de fecha inválido: " + fila.fechaEntrega())
                    .build());
        }

        try {
            validadorPedido.validarFechaEntrega(fechaEntrega);
        } catch (DomainException e) {
            return Optional.of(crearErrorCarga(fila, e));
        }

        // Validar estado
        try {
            validadorPedido.validarEstado(fila.estado());
        } catch (DomainException e) {
            return Optional.of(crearErrorCarga(fila, e));
        }

        // Validar refrigeración
        boolean requiereRefrigeracion;
        try {
            requiereRefrigeracion = parsearBoolean(fila.requiereRefrigeracion());
        } catch (IllegalArgumentException e) {
            return Optional.of(ErrorCarga.builder()
                    .linea(fila.numeroLinea())
                    .numeroPedido(fila.numeroPedido())
                    .tipoError(TipoError.CADENA_FRIO_NO_SOPORTADA.name())
                    .mensaje("Valor inválido para requiere_refrigeracion: " + fila.requiereRefrigeracion())
                    .build());
        }

        try {
            validadorPedido.validarRefrigeracion(requiereRefrigeracion, zona);
        } catch (DomainException e) {
            return Optional.of(crearErrorCarga(fila, e));
        }

        return Optional.empty();
    }

    /**
     * Crea un pedido desde una fila CSV válida.
     */
    private Pedido crearPedidoDesdeFila(
            PedidoCsvRowConLinea fila,
            Map<ClienteId, Cliente> clientesMap,
            Map<ZonaId, Zona> zonasMap) {
        NumeroPedido numeroPedido = new NumeroPedido(fila.numeroPedido());
        ClienteId clienteId = new ClienteId(fila.clienteId());
        ZonaId zonaId = new ZonaId(fila.zonaEntrega());
        LocalDate fechaEntrega = LocalDate.parse(fila.fechaEntrega(), DATE_FORMATTER);
        boolean requiereRefrigeracion = parsearBoolean(fila.requiereRefrigeracion());

        Pedido pedido = Pedido.crear(numeroPedido, clienteId, zonaId, fechaEntrega, requiereRefrigeracion);

        // Establecer el estado desde el CSV usando reflexión (necesario para carga
        // masiva)
        EstadoPedido estado = EstadoPedido.valueOf(fila.estado().trim().toUpperCase());
        establecerEstadoPedido(pedido, estado);

        return pedido;
    }

    /**
     * Establece el estado del pedido usando reflexión (necesario porque el setter
     * es package-private).
     * Esto es necesario para cargas masivas desde CSV donde el estado viene
     * directamente del archivo.
     */
    private void establecerEstadoPedido(Pedido pedido, EstadoPedido estado) {
        try {
            Field estadoField = Pedido.class.getDeclaredField("estado");
            estadoField.setAccessible(true);
            estadoField.set(pedido, estado);

            // También actualizar updatedAt para reflejar el cambio
            Field updatedAtField = Pedido.class.getDeclaredField("updatedAt");
            updatedAtField.setAccessible(true);
            updatedAtField.set(pedido, java.time.LocalDateTime.now(java.time.ZoneId.of("America/Lima")));
        } catch (Exception e) {
            log.warn("No se pudo establecer el estado del pedido usando reflexión: {}", e.getMessage());
            // Si falla la reflexión, intentar usar los métodos de negocio
            if (estado == EstadoPedido.CONFIRMADO) {
                pedido.confirmar();
            } else if (estado == EstadoPedido.ENTREGADO) {
                pedido.confirmar();
                pedido.entregar();
            }
            // Si es PENDIENTE, ya está en ese estado por defecto
        }
    }

    /**
     * Parsea un string a boolean.
     */
    private boolean parsearBoolean(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Valor no puede ser nulo o vacío");
        }
        String valorLower = valor.trim().toLowerCase();
        if ("true".equals(valorLower) || "1".equals(valorLower) || "si".equals(valorLower)
                || "yes".equals(valorLower)) {
            return true;
        }
        if ("false".equals(valorLower) || "0".equals(valorLower) || "no".equals(valorLower)) {
            return false;
        }
        throw new IllegalArgumentException("Valor no reconocido: " + valor);
    }

    /**
     * Crea un ErrorCarga desde una DomainException.
     */
    private ErrorCarga crearErrorCarga(PedidoCsvRowConLinea fila, DomainException e) {
        return ErrorCarga.builder()
                .linea(fila.numeroLinea())
                .numeroPedido(fila.numeroPedido())
                .tipoError(e.getTipoError().name())
                .mensaje(e.getMessage())
                .build();
    }

    /**
     * Record interno para almacenar el resultado de procesar un batch.
     */
    private record ResultadoBatch(
            int exitosos,
            int fallidos,
            List<ErrorCarga> errores) {
    }
}
