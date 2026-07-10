package com.jadson.lojacarros.exception;

import com.jadson.lojacarros.config.CorrelationIdFilter;
import com.jadson.lojacarros.dto.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> handleNotFound(RecursoNaoEncontradoException ex, HttpServletRequest request) {
        log.warn("Recurso não encontrado: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "Não encontrado", ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ErroResponse> handleNegocio(NegocioException ex, HttpServletRequest request) {
        log.warn("Regra de negócio violada codigo={} mensagem={}", ex.getCodigo(), ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getCodigo(), ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        log.warn("Validação falhou detalhes={}", detalhes);
        return build(HttpStatus.BAD_REQUEST, "VALIDACAO", "Dados inválidos", request, detalhes);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado path={}", request.getRequestURI(), ex);
        return build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "ERRO_INTERNO",
                "Ocorreu um erro inesperado. Use o correlationId para diagnóstico.",
                request,
                List.of()
        );
    }

    private ResponseEntity<ErroResponse> build(
            HttpStatus status,
            String erro,
            String mensagem,
            HttpServletRequest request,
            List<String> detalhes
    ) {
        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        ErroResponse body = new ErroResponse(
                status.value(),
                erro,
                mensagem,
                correlationId,
                request.getRequestURI(),
                detalhes
        );
        return ResponseEntity.status(status).body(body);
    }
}
