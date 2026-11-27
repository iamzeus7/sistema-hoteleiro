package br.edu.hotelaria.domain;

import java.util.UUID;

/** Record simples, como Categoria no projeto financeiro. */
public record Hospede(UUID id, String nome, String documento, boolean ativo) {
    public Hospede(String nome, String documento) {
        this(UUID.randomUUID(), nome, documento, true);
    }
}
