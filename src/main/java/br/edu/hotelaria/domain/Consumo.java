package br.edu.hotelaria.domain;

import java.math.BigDecimal;
import java.util.UUID;

/** Adaptacao de Lancamento: cancelar altera apenas o status. */
public class Consumo {
    private final UUID id = UUID.randomUUID();
    private final UUID contaId;
    private final UUID servicoId;
    private final int quantidade;
    private final BigDecimal precoCopiado;
    private StatusConsumo status = StatusConsumo.ATIVO;

    public Consumo(UUID contaId, UUID servicoId, int quantidade, BigDecimal precoCopiado) {
        this.contaId = contaId;
        this.servicoId = servicoId;
        this.quantidade = quantidade;
        this.precoCopiado = precoCopiado;
    }
    public UUID getId() { return id; }
    public UUID getContaId() { return contaId; }
    public UUID getServicoId() { return servicoId; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getPrecoCopiado() { return precoCopiado; }
    public BigDecimal getValor() { return precoCopiado.multiply(BigDecimal.valueOf(quantidade)); }
    public StatusConsumo getStatus() { return status; }
    public void cancelar() { status = StatusConsumo.CANCELADO; }
}
