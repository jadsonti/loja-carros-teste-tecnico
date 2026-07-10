package com.jadson.lojacarros.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ErroResponse {

    private LocalDateTime timestamp;
    private int status;
    private String erro;
    private String mensagem;
    private String correlationId;
    private String path;
    private List<String> detalhes;

    public ErroResponse(
            int status,
            String erro,
            String mensagem,
            String correlationId,
            String path,
            List<String> detalhes
    ) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.erro = erro;
        this.mensagem = mensagem;
        this.correlationId = correlationId;
        this.path = path;
        this.detalhes = detalhes;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getErro() {
        return erro;
    }

    public String getMensagem() {
        return mensagem;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public String getPath() {
        return path;
    }

    public List<String> getDetalhes() {
        return detalhes;
    }
}
