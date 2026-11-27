package br.edu.hotelaria.domain;

import java.math.BigDecimal;
import java.util.UUID;

/** Adaptacao de Conta: cadastro, valor monetario e flag ativa. */
public class Quarto {
    private final UUID id = UUID.randomUUID();
    private final String numero;
    private final int capacidade;
    private final BigDecimal diaria;
    private boolean ativo = true;

    public Quarto(String numero, int capacidade, BigDecimal diaria) {
        this.numero = numero;
        this.capacidade = capacidade;
        this.diaria = diaria;
    }
    public UUID getId() { return id; }
    public String getNumero() { return numero; }
    public int getCapacidade() { return capacidade; }
    public BigDecimal getDiaria() { return diaria; }
    public boolean isAtivo() { return ativo; }
    public void desativar() { ativo = false; }
}
