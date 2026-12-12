package com.luxeretail.shared.presentation;

import com.luxeretail.shared.application.CatalogNotFoundException;
import com.luxeretail.shared.application.ConcurrentCatalogChangeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import software.amazon.awssdk.core.exception.SdkException;

@RestControllerAdvice
class CatalogExceptionHandler {
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    ProblemDetail invalidBody(org.springframework.web.bind.MethodArgumentNotValidException error) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setProperty("errors", error.getBindingResult().getFieldErrors().stream()
                .map(field -> java.util.Map.of("field", field.getField(), "message",
                        java.util.Objects.toString(field.getDefaultMessage(), "Invalid value"))).toList());
        return problem;
    }

    @ExceptionHandler(org.springframework.web.method.annotation.HandlerMethodValidationException.class)
    ProblemDetail invalidParameters(org.springframework.web.method.annotation.HandlerMethodValidationException error) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request parameter validation failed");
        problem.setProperty("errors", error.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream().map(message -> java.util.Map.of(
                        "field", java.util.Objects.toString(result.getMethodParameter().getParameterName(), "parameter"),
                        "message", java.util.Objects.toString(message.getDefaultMessage(), "Invalid value")))).toList());
        return problem;
    }

    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    ProblemDetail unreadableBody(org.springframework.http.converter.HttpMessageNotReadableException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "A valid JSON request body is required");
    }

    @ExceptionHandler(CatalogNotFoundException.class)
    ProblemDetail missing(CatalogNotFoundException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
    }
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalid(IllegalArgumentException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage());
    }
    @ExceptionHandler({IllegalStateException.class, ConcurrentCatalogChangeException.class})
    ProblemDetail conflict(RuntimeException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
    }
    @ExceptionHandler(SdkException.class)
    ProblemDetail unavailable(SdkException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Catalog storage is unavailable");
    }
}
