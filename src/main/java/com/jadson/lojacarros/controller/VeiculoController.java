package com.jadson.lojacarros.controller;

import com.jadson.lojacarros.domain.StatusVeiculo;
import com.jadson.lojacarros.dto.VeiculoRequest;
import com.jadson.lojacarros.dto.VeiculoResponse;
import com.jadson.lojacarros.service.VeiculoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/veiculos")
@CrossOrigin(origins = "*")
@Tag(name = "Veículos", description = "CRUD e fluxo de reserva/venda da loja de carros")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @GetMapping
    @Operation(summary = "Listar veículos", description = "Filtros opcionais por status, marca e modelo")
    public List<VeiculoResponse> listar(
            @RequestParam(required = false) StatusVeiculo status,
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) String modelo
    ) {
        return veiculoService.listar(status, marca, modelo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar veículo por ID")
    public VeiculoResponse buscar(@PathVariable Long id) {
        return veiculoService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastrar veículo")
    public ResponseEntity<VeiculoResponse> criar(@Valid @RequestBody VeiculoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(veiculoService.criar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar veículo")
    public VeiculoResponse atualizar(@PathVariable Long id, @Valid @RequestBody VeiculoRequest request) {
        return veiculoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover veículo")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        veiculoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reservar")
    @Operation(summary = "Reservar veículo disponível")
    public VeiculoResponse reservar(@PathVariable Long id) {
        return veiculoService.reservar(id);
    }

    @PostMapping("/{id}/vender")
    @Operation(summary = "Registrar venda do veículo")
    public VeiculoResponse vender(@PathVariable Long id) {
        return veiculoService.vender(id);
    }
}
