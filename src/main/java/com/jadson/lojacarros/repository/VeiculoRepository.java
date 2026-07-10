package com.jadson.lojacarros.repository;

import com.jadson.lojacarros.domain.StatusVeiculo;
import com.jadson.lojacarros.domain.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    boolean existsByPlacaIgnoreCase(String placa);

    boolean existsByPlacaIgnoreCaseAndIdNot(String placa, Long id);

    Optional<Veiculo> findByPlacaIgnoreCase(String placa);

    List<Veiculo> findByStatus(StatusVeiculo status);

    List<Veiculo> findByMarcaContainingIgnoreCaseAndModeloContainingIgnoreCase(String marca, String modelo);
}
