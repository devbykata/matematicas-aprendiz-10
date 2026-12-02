package co.sena.adso.porcentajes.exception;

import co.sena.adso.porcentajes.dto.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponse> regla(
            ReglaNegocioException e) {

        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        e.getCodigo(),
                        e.getMessage()
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> solicitudInvalida(
            HttpMessageNotReadableException e) {

        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        "SOLICITUD_INVALIDA",
                        "Los datos enviados son incorrectos."
                ));
    }
}