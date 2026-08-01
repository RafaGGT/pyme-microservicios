package com.rggt.pymes.authservice.infra.exception;
import jakarta.validation.ValidationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<String> handleValidationException(ValidationException ex) {
        return ResponseEntity.status(409).body(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        var mensaje = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Datos inválidos.");
        return ResponseEntity.status(400).body(mensaje);
    }

    // Debe existir como handler específico -- si no, @PreAuthorize rechazado
    // caería en el handler genérico de abajo y devolvería 500 en vez de 403.
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<String> handleAuthorizationDenied(AuthorizationDeniedException ex) {
        return ResponseEntity.status(403).body("No tienes permiso para realizar esta acción.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleExceptionGenerica(Exception ex) {
        // Registra el detalle real en el log del servidor, para que tú (dev) lo veas...
        System.out.println("Error inesperado: " + ex.getMessage());
        ex.printStackTrace();

        // ...pero al cliente le devuelves un mensaje genérico, sin stacktrace
        // ni detalles internos (nombres de tablas, queries, rutas de archivos, etc.)
        return ResponseEntity.status(500).body("Ocurrió un error interno. Intenta más tarde.");
    }
}