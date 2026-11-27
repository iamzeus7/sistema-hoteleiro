package br.edu.hotelaria.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record Servico(UUID id, String nome, BigDecimal precoUnitario, boolean ativo) {
    public Servico(String nome, BigDecimal precoUnitario) {
        this(UUID.randomUUID(), nome, precoUnitario, true);
    }
}
