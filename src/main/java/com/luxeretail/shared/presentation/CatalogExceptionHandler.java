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
