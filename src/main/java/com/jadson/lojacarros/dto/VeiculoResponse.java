package com.jadson.lojacarros.dto;

import com.jadson.lojacarros.domain.StatusVeiculo;
import com.jadson.lojacarros.domain.Veiculo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VeiculoResponse {

    private Long id;
    private String marca;
    private String modelo;
    private Integer ano;
    private BigDecimal preco;
    private String placa;
    private String cor;
    private Integer quilometragem;
    private StatusVeiculo status;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    public static VeiculoResponse from(Veiculo veiculo) {
        VeiculoResponse response = new VeiculoResponse();
        response.id = veiculo.getId();
        response.marca = veiculo.getMarca();
        response.modelo = veiculo.getModelo();
        response.ano = veiculo.getAno();
        response.preco = veiculo.getPreco();
        response.placa = veiculo.getPlaca();
        response.cor = veiculo.getCor();
        response.quilometragem = veiculo.getQuilometragem();
        response.status = veiculo.getStatus();
        response.criadoEm = veiculo.getCriadoEm();
        response.atualizadoEm = veiculo.getAtualizadoEm();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public Integer getAno() {
        return ano;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public String getPlaca() {
        return placa;
    }

    public String getCor() {
        return cor;
    }

    public Integer getQuilometragem() {
        return quilometragem;
    }

    public StatusVeiculo getStatus() {
        return status;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
