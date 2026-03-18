package dev.rest.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException e) {
        String message = e.getMessage();

        HttpStatus status;
        if (message != null && message.startsWith("400")) {
            status = HttpStatus.BAD_REQUEST;
        } else if (message != null && message.startsWith("401")) {
            status = HttpStatus.UNAUTHORIZED;
        } else if (message != null && message.startsWith("403")) {
            status = HttpStatus.FORBIDDEN;
        } else if (message != null && message.startsWith("404")) {
            status = HttpStatus.NOT_FOUND;
        } else if (message != null && message.startsWith("409")) {
            status = HttpStatus.CONFLICT;
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return ResponseEntity.status(status).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message != null ? message : "알 수 없는 오류"
        ));
    }
}
