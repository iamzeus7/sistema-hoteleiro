package br.edu.hotelaria.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** Como Meta, recebe datas sem validar todo o seu dominio. */
public class Reserva {
    private final UUID id = UUID.randomUUID();
    private final UUID hospedeId;
    private final UUID quartoId;
    private final LocalDate entrada;
    private final LocalDate saida;
    private final int ocupantes;
    private final BigDecimal diariaContratada;
    private StatusReserva status = StatusReserva.CONFIRMADA;

    public Reserva(UUID hospedeId, UUID quartoId, LocalDate entrada, LocalDate saida,
                   int ocupantes, BigDecimal diariaContratada) {
        this.hospedeId = hospedeId;
        this.quartoId = quartoId;
        this.entrada = entrada;
        this.saida = saida;
        this.ocupantes = ocupantes;
        this.diariaContratada = diariaContratada;
    }
    public UUID getId() { return id; }
    public UUID getHospedeId() { return hospedeId; }
    public UUID getQuartoId() { return quartoId; }
    public LocalDate getEntrada() { return entrada; }
    public LocalDate getSaida() { return saida; }
    public int getOcupantes() { return ocupantes; }
    public BigDecimal getDiariaContratada() { return diariaContratada; }
    public StatusReserva getStatus() { return status; }
    public long getNoites() { return ChronoUnit.DAYS.between(entrada, saida); }
    public BigDecimal getTotalDiarias() { return diariaContratada.multiply(BigDecimal.valueOf(getNoites())); }
    public void cancelar() { status = StatusReserva.CANCELADA; }
}
