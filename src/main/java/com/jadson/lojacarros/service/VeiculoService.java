package com.jadson.lojacarros.service;

import com.jadson.lojacarros.domain.StatusVeiculo;
import com.jadson.lojacarros.domain.Veiculo;
import com.jadson.lojacarros.dto.VeiculoRequest;
import com.jadson.lojacarros.dto.VeiculoResponse;
import com.jadson.lojacarros.exception.NegocioException;
import com.jadson.lojacarros.exception.RecursoNaoEncontradoException;
import com.jadson.lojacarros.repository.VeiculoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class VeiculoService {

    private static final Logger log = LoggerFactory.getLogger(VeiculoService.class);

    private final VeiculoRepository veiculoRepository;

    public VeiculoService(VeiculoRepository veiculoRepository) {
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar(StatusVeiculo status, String marca, String modelo) {
        log.info("Listando veículos status={} marca={} modelo={}", status, marca, modelo);

        List<Veiculo> veiculos;
        if (status != null) {
            veiculos = veiculoRepository.findByStatus(status);
        } else if (hasText(marca) || hasText(modelo)) {
            veiculos = veiculoRepository.findByMarcaContainingIgnoreCaseAndModeloContainingIgnoreCase(
                    nullToEmpty(marca),
                    nullToEmpty(modelo)
            );
        } else {
            veiculos = veiculoRepository.findAll();
        }

        return veiculos.stream().map(VeiculoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorId(Long id) {
        return VeiculoResponse.from(obterOuFalhar(id));
    }

    @Transactional
    public VeiculoResponse criar(VeiculoRequest request) {
        String placa = normalizarPlaca(request.getPlaca());
        log.info("Criando veículo placa={} marca={} modelo={}", placa, request.getMarca(), request.getModelo());

        if (veiculoRepository.existsByPlacaIgnoreCase(placa)) {
            log.warn("Tentativa de cadastro com placa duplicada placa={}", placa);
            throw new NegocioException("PLACA_DUPLICADA", "Já existe um veículo cadastrado com a placa " + placa);
        }

        Veiculo veiculo = new Veiculo();
        aplicarDados(veiculo, request, placa);
        veiculo.setStatus(request.getStatus() != null ? request.getStatus() : StatusVeiculo.DISPONIVEL);
        veiculo.setCriadoEm(LocalDateTime.now());
        veiculo.setAtualizadoEm(LocalDateTime.now());

        try {
            Veiculo salvo = veiculoRepository.save(veiculo);
            log.info("Veículo criado com sucesso id={} placa={}", salvo.getId(), salvo.getPlaca());
            return VeiculoResponse.from(salvo);
        } catch (DataIntegrityViolationException ex) {
            log.error("Violação de integridade ao criar veículo placa={}", placa, ex);
            throw new NegocioException("PLACA_DUPLICADA", "Já existe um veículo cadastrado com a placa " + placa);
        }
    }

    @Transactional
    public VeiculoResponse atualizar(Long id, VeiculoRequest request) {
        Veiculo veiculo = obterOuFalhar(id);
        String placa = normalizarPlaca(request.getPlaca());
        log.info("Atualizando veículo id={} placa={}", id, placa);

        if (veiculoRepository.existsByPlacaIgnoreCaseAndIdNot(placa, id)) {
            throw new NegocioException("PLACA_DUPLICADA", "Já existe um veículo cadastrado com a placa " + placa);
        }

        aplicarDados(veiculo, request, placa);
        if (request.getStatus() != null) {
            veiculo.setStatus(request.getStatus());
        }
        veiculo.setAtualizadoEm(LocalDateTime.now());

        Veiculo salvo = veiculoRepository.save(veiculo);
        log.info("Veículo atualizado id={} status={}", salvo.getId(), salvo.getStatus());
        return VeiculoResponse.from(salvo);
    }

    @Transactional
    public void remover(Long id) {
        Veiculo veiculo = obterOuFalhar(id);
        if (veiculo.getStatus() == StatusVeiculo.VENDIDO) {
            throw new NegocioException("VEICULO_VENDIDO", "Não é permitido remover um veículo já vendido");
        }
        log.info("Removendo veículo id={} placa={}", id, veiculo.getPlaca());
        veiculoRepository.delete(veiculo);
    }

    /**
     * Reserva um veículo disponível. Usa @Version para evitar double-booking sob concorrência.
     */
    @Transactional
    public VeiculoResponse reservar(Long id) {
        Veiculo veiculo = obterOuFalhar(id);
        log.info("Solicitação de reserva id={} statusAtual={}", id, veiculo.getStatus());

        if (veiculo.getStatus() != StatusVeiculo.DISPONIVEL) {
            log.warn("Reserva rejeitada id={} statusAtual={}", id, veiculo.getStatus());
            throw new NegocioException(
                    "STATUS_INVALIDO",
                    "Somente veículos DISPONÍVEIS podem ser reservados. Status atual: " + veiculo.getStatus()
            );
        }

        veiculo.setStatus(StatusVeiculo.RESERVADO);
        veiculo.setAtualizadoEm(LocalDateTime.now());

        try {
            Veiculo salvo = veiculoRepository.saveAndFlush(veiculo);
            log.info("Veículo reservado com sucesso id={} placa={}", salvo.getId(), salvo.getPlaca());
            return VeiculoResponse.from(salvo);
        } catch (ObjectOptimisticLockingFailureException ex) {
            log.error(
                    "Conflito de concorrência na reserva id={} — outro processo alterou o registro",
                    id,
                    ex
            );
            throw new NegocioException(
                    "CONFLITO_CONCORRENCIA",
                    "Este veículo acabou de ser alterado por outra operação. Atualize a lista e tente novamente."
            );
        }
    }

    @Transactional
    public VeiculoResponse vender(Long id) {
        Veiculo veiculo = obterOuFalhar(id);
        log.info("Solicitação de venda id={} statusAtual={}", id, veiculo.getStatus());

        if (veiculo.getStatus() == StatusVeiculo.VENDIDO) {
            throw new NegocioException("JA_VENDIDO", "Este veículo já foi vendido");
        }
        if (veiculo.getStatus() != StatusVeiculo.RESERVADO && veiculo.getStatus() != StatusVeiculo.DISPONIVEL) {
            throw new NegocioException("STATUS_INVALIDO", "Status inválido para venda: " + veiculo.getStatus());
        }

        veiculo.setStatus(StatusVeiculo.VENDIDO);
        veiculo.setAtualizadoEm(LocalDateTime.now());

        try {
            Veiculo salvo = veiculoRepository.saveAndFlush(veiculo);
            log.info("Veículo vendido id={} placa={}", salvo.getId(), salvo.getPlaca());
            return VeiculoResponse.from(salvo);
        } catch (ObjectOptimisticLockingFailureException ex) {
            log.error("Conflito de concorrência na venda id={}", id, ex);
            throw new NegocioException(
                    "CONFLITO_CONCORRENCIA",
                    "Este veículo acabou de ser alterado por outra operação. Atualize a lista e tente novamente."
            );
        }
    }

    private Veiculo obterOuFalhar(Long id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado: id=" + id));
    }

    private void aplicarDados(Veiculo veiculo, VeiculoRequest request, String placa) {
        veiculo.setMarca(request.getMarca().trim());
        veiculo.setModelo(request.getModelo().trim());
        veiculo.setAno(request.getAno());
        veiculo.setPreco(request.getPreco());
        veiculo.setPlaca(placa);
        veiculo.setCor(request.getCor().trim());
        veiculo.setQuilometragem(request.getQuilometragem());
    }

    private String normalizarPlaca(String placa) {
        return placa == null ? null : placa.trim().toUpperCase(Locale.ROOT).replace("-", "");
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
