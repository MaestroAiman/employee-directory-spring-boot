package org.example.course.exception;

import java.time.LocalDateTime;
import java.util.Map;

// Forme unique des erreurs renvoyees par l'API REST, quel que soit le controller.
public class ApiError {

    private int status;
    private String message;
    private LocalDateTime timestamp;
    // Rempli uniquement pour une erreur de validation (section 6) : champ -> message. Null sinon.
    private Map<String, String> errors;

    public ApiError() {}

    public ApiError(int status, String message, LocalDateTime timestamp) {
        this.status = status;
        this.message = message;
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }
    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
}
