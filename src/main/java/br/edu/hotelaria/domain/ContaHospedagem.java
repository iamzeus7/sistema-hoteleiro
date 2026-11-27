package br.edu.hotelaria.domain;

import java.math.BigDecimal;
import java.util.UUID;

/** Saldo mutavel adaptado de Conta; fluxo de abertura/fechamento ainda ausente. */
public class ContaHospedagem {
    private final UUID id = UUID.randomUUID();
    private final UUID reservaId;
    private final BigDecimal totalDiarias;
    private BigDecimal total;
    private final StatusConta status = StatusConta.ABERTA;

    public ContaHospedagem(UUID reservaId, BigDecimal totalDiarias) {
        this.reservaId = reservaId;
        this.totalDiarias = totalDiarias;
        this.total = totalDiarias;
    }
    public UUID getId() { return id; }
    public UUID getReservaId() { return reservaId; }
    public BigDecimal getTotalDiarias() { return totalDiarias; }
    public BigDecimal getTotal() { return total; }
    public StatusConta getStatus() { return status; }
    public void adicionar(BigDecimal valor) { total = total.add(valor); }
}
