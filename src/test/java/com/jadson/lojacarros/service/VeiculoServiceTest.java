package com.jadson.lojacarros.service;

import com.jadson.lojacarros.domain.StatusVeiculo;
import com.jadson.lojacarros.domain.Veiculo;
import com.jadson.lojacarros.dto.VeiculoRequest;
import com.jadson.lojacarros.exception.NegocioException;
import com.jadson.lojacarros.exception.RecursoNaoEncontradoException;
import com.jadson.lojacarros.repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VeiculoServiceTest {

    @Mock
    private VeiculoRepository veiculoRepository;

    @InjectMocks
    private VeiculoService veiculoService;

    private VeiculoRequest request;

    @BeforeEach
    void setUp() {
        request = new VeiculoRequest();
        request.setMarca("Toyota");
        request.setModelo("Corolla");
        request.setAno(2022);
        request.setPreco(new BigDecimal("120000.00"));
        request.setPlaca("abc1d23");
        request.setCor("Prata");
        request.setQuilometragem(10000);
    }

    @Test
    void deveCriarVeiculoNormalizandoPlaca() {
        when(veiculoRepository.existsByPlacaIgnoreCase("ABC1D23")).thenReturn(false);
        when(veiculoRepository.save(any(Veiculo.class))).thenAnswer(invocation -> {
            Veiculo veiculo = invocation.getArgument(0);
            veiculo.setId(1L);
            return veiculo;
        });

        var response = veiculoService.criar(request);

        assertEquals(1L, response.getId());
        assertEquals("ABC1D23", response.getPlaca());
        assertEquals(StatusVeiculo.DISPONIVEL, response.getStatus());

        ArgumentCaptor<Veiculo> captor = ArgumentCaptor.forClass(Veiculo.class);
        verify(veiculoRepository).save(captor.capture());
        assertEquals("ABC1D23", captor.getValue().getPlaca());
    }

    @Test
    void deveRecusarPlacaDuplicada() {
        when(veiculoRepository.existsByPlacaIgnoreCase("ABC1D23")).thenReturn(true);

        NegocioException ex = assertThrows(NegocioException.class, () -> veiculoService.criar(request));
        assertEquals("PLACA_DUPLICADA", ex.getCodigo());
        verify(veiculoRepository, never()).save(any());
    }

    @Test
    void deveReservarVeiculoDisponivel() {
        Veiculo veiculo = veiculoDisponivel(10L);
        when(veiculoRepository.findById(10L)).thenReturn(Optional.of(veiculo));
        when(veiculoRepository.saveAndFlush(any(Veiculo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = veiculoService.reservar(10L);

        assertEquals(StatusVeiculo.RESERVADO, response.getStatus());
    }

    @Test
    void deveRecusarReservaDeVeiculoJaReservado() {
        Veiculo veiculo = veiculoDisponivel(10L);
        veiculo.setStatus(StatusVeiculo.RESERVADO);
        when(veiculoRepository.findById(10L)).thenReturn(Optional.of(veiculo));

        NegocioException ex = assertThrows(NegocioException.class, () -> veiculoService.reservar(10L));
        assertEquals("STATUS_INVALIDO", ex.getCodigo());
    }

    @Test
    void deveLancarNotFoundQuandoIdInexistente() {
        when(veiculoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> veiculoService.buscarPorId(99L));
    }

    @Test
    void deveListarPorStatus() {
        when(veiculoRepository.findByStatus(StatusVeiculo.DISPONIVEL)).thenReturn(List.of(veiculoDisponivel(1L)));
        var lista = veiculoService.listar(StatusVeiculo.DISPONIVEL, null, null);
        assertEquals(1, lista.size());
        assertEquals(StatusVeiculo.DISPONIVEL, lista.get(0).getStatus());
    }

    private Veiculo veiculoDisponivel(Long id) {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(id);
        veiculo.setMarca("Toyota");
        veiculo.setModelo("Corolla");
        veiculo.setAno(2022);
        veiculo.setPreco(new BigDecimal("120000.00"));
        veiculo.setPlaca("ABC1D23");
        veiculo.setCor("Prata");
        veiculo.setQuilometragem(10000);
        veiculo.setStatus(StatusVeiculo.DISPONIVEL);
        return veiculo;
    }
}
