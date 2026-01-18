package com.dinet.pedidos.infrastructure.service;

import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.dinet.pedidos.application.port.out.IdempotenciaPort;
import com.dinet.pedidos.domain.port.IdempotenciaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio de idempotencia para garantizar que la carga de pedidos se realice
 * exactamente una vez, incluso si hay reintentos o requests simultáneos con
 * la misma clave y contenido.
 * 
 * Utiliza hashing SHA-256 para verificar que dos cargas son idénticas.
 * Maneja casos de concurrencia donde múltiples requests intentan cargar
 * el mismo archivo simultáneamente.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IdempotenciaService implements IdempotenciaPort {

    private final IdempotenciaRepository idempotenciaRepository;

    /**
     * Calcula el hash SHA-256 de un stream de entrada.
     * 
     * El hash se utiliza para detectar si dos cargas son idénticas.
     * Dos archivos con el mismo contenido tendrán el mismo hash.
     *
     * @param inputStream Stream del archivo
     * @return Hash SHA-256 en formato hexadecimal
     * @throws RuntimeException si hay error al leer el stream o calcular el hash
     */
    public String calcularHashSHA256(InputStream inputStream) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }

            byte[] hash = digest.digest();
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("Algoritmo SHA-256 no disponible", e);
            throw new RuntimeException("SHA-256 algorithm not available", e);
        } catch (Exception e) {
            log.error("Error al calcular hash SHA-256", e);
            throw new RuntimeException("Error calculating SHA-256 hash", e);
        }
    }

    /**
     * Calcula el hash SHA-256 de un array de bytes.
     *
     * @param contenido Array de bytes del archivo
     * @return Hash SHA-256 en formato hexadecimal
     * @throws RuntimeException si hay error al calcular el hash
     */
    public String calcularHashSHA256(byte[] contenido) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(contenido);
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("Algoritmo SHA-256 no disponible", e);
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifica si una carga con la combinación clave+hash ya fue procesada.
     *
     * @param key  Idempotency-Key del cliente
     * @param hash Hash SHA-256 del contenido del archivo
     * @return true si la carga ya existe (fue procesada antes), false si es nueva
     */
    public boolean verificarIdempotencia(String key, String hash) {
        try {
            boolean existe = idempotenciaRepository.existeCarga(key, hash);
            if (existe) {
                log.info("Carga duplicada detectada. Key: {}, Hash: {}", key, hash);
            } else {
                log.debug("Carga nueva. Key: {}, Hash: {}", key, hash);
            }
            return existe;
        } catch (Exception e) {
            log.error("Error al verificar idempotencia. Key: {}, Hash: {}", key, hash, e);
            throw new RuntimeException("Error verifying idempotency", e);
        }
    }

    /**
     * Registra una carga exitosa para futuras verificaciones de idempotencia.
     * 
     * Utiliza REQUIRES_NEW para garantizar que el registro se guarde en una
     * transacción separada. Esto es importante para manejar la concurrencia:
     * - Si dos requests intentan cargar el mismo archivo simultáneamente,
     * solo uno logrará insertar en la tabla de idempotencia
     * - El segundo recibirá una DataIntegrityViolationException (constraint unique)
     * que será tratada como un caso de idempotencia exitoso
     *
     * @param key  Idempotency-Key del cliente
     * @param hash Hash SHA-256 del contenido del archivo
     * @throws RuntimeException si hay error inesperado al registrar
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarCarga(String key, String hash) {
        try {
            idempotenciaRepository.registrarCarga(key, hash);
            log.info("Carga registrada exitosamente en idempotencia. Key: {}, Hash: {}", key, hash);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("Error registering idempotency data")) {
                log.error("Error registrando idempotencia: {}", e.getMessage());
                throw e;
            }
            // Ignorar otros errores de runtime - probablemente son constraint violations
            // esperadas
            log.warn("Error runtime al registrar idempotencia (probablemente esperado): {}", e.getMessage());
        } catch (Exception e) {
            log.error("Error inesperado al registrar carga en idempotencia. Key: {}, Hash: {}", key, hash, e);
            throw new RuntimeException("Error registering load in idempotency repository", e);
        }
    }

    /**
     * Convierte un array de bytes a su representación en hexadecimal.
     * 
     * Utilizado para convertir el hash SHA-256 a un formato legible y almacenable.
     *
     * @param bytes Array de bytes
     * @return String en formato hexadecimal
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
