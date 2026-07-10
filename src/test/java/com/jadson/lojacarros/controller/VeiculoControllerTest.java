package com.jadson.lojacarros.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jadson.lojacarros.domain.StatusVeiculo;
import com.jadson.lojacarros.domain.Veiculo;
import com.jadson.lojacarros.dto.VeiculoRequest;
import com.jadson.lojacarros.dto.VeiculoResponse;
import com.jadson.lojacarros.exception.GlobalExceptionHandler;
import com.jadson.lojacarros.exception.NegocioException;
import com.jadson.lojacarros.service.VeiculoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = VeiculoController.class)
@Import(GlobalExceptionHandler.class)
class VeiculoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VeiculoService veiculoService;

    @Test
    void deveListarVeiculos() throws Exception {
        when(veiculoService.listar(null, null, null)).thenReturn(List.of(responseExemplo()));

        mockMvc.perform(get("/api/veiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].placa").value("ABC1D23"));
    }

    @Test
    void deveCriarVeiculo() throws Exception {
        when(veiculoService.criar(any(VeiculoRequest.class))).thenReturn(responseExemplo());

        mockMvc.perform(post("/api/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deveRetornar400QuandoValidacaoFalha() throws Exception {
        VeiculoRequest request = requestValido();
        request.setPlaca("INVALIDA");

        mockMvc.perform(post("/api/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("VALIDACAO"));
    }

    @Test
    void deveRetornar409QuandoRegraDeNegocioFalha() throws Exception {
        when(veiculoService.reservar(eq(1L)))
                .thenThrow(new NegocioException("STATUS_INVALIDO", "Somente veículos DISPONÍVEIS podem ser reservados"));

        mockMvc.perform(post("/api/veiculos/1/reservar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("STATUS_INVALIDO"));
    }

    private VeiculoRequest requestValido() {
        VeiculoRequest request = new VeiculoRequest();
        request.setMarca("Toyota");
        request.setModelo("Corolla");
        request.setAno(2022);
        request.setPreco(new BigDecimal("120000.00"));
        request.setPlaca("ABC1D23");
        request.setCor("Prata");
        request.setQuilometragem(10000);
        return request;
    }

    private VeiculoResponse responseExemplo() {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(1L);
        veiculo.setMarca("Toyota");
        veiculo.setModelo("Corolla");
        veiculo.setAno(2022);
        veiculo.setPreco(new BigDecimal("120000.00"));
        veiculo.setPlaca("ABC1D23");
        veiculo.setCor("Prata");
        veiculo.setQuilometragem(10000);
        veiculo.setStatus(StatusVeiculo.DISPONIVEL);
        return VeiculoResponse.from(veiculo);
    }
}
