package com.jadson.lojacarros.config;

import com.jadson.lojacarros.domain.StatusVeiculo;
import com.jadson.lojacarros.domain.Veiculo;
import com.jadson.lojacarros.repository.VeiculoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataLoader {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    @Bean
    CommandLineRunner seed(VeiculoRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            repository.save(criar("Toyota", "Corolla", 2022, "120000.00", "ABC1D23", "Prata", 35000, StatusVeiculo.DISPONIVEL));
            repository.save(criar("Volkswagen", "Golf", 2020, "98000.00", "DEF2G45", "Preto", 52000, StatusVeiculo.DISPONIVEL));
            repository.save(criar("Fiat", "Argo", 2023, "75000.00", "GHI3J67", "Branco", 12000, StatusVeiculo.RESERVADO));
            repository.save(criar("Chevrolet", "Onix", 2021, "69000.00", "JKL4M89", "Vermelho", 41000, StatusVeiculo.DISPONIVEL));

            log.info("Seed inicial: {} veículos carregados", repository.count());
        };
    }

    private Veiculo criar(
            String marca,
            String modelo,
            int ano,
            String preco,
            String placa,
            String cor,
            int km,
            StatusVeiculo status
    ) {
        Veiculo veiculo = new Veiculo();
        veiculo.setMarca(marca);
        veiculo.setModelo(modelo);
        veiculo.setAno(ano);
        veiculo.setPreco(new BigDecimal(preco));
        veiculo.setPlaca(placa);
        veiculo.setCor(cor);
        veiculo.setQuilometragem(km);
        veiculo.setStatus(status);
        veiculo.setCriadoEm(LocalDateTime.now());
        veiculo.setAtualizadoEm(LocalDateTime.now());
        return veiculo;
    }
}
