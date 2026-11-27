package br.edu.hotelaria.repository;

import br.edu.hotelaria.domain.*;
import java.util.*;

/** Mesmo padrao de mapas em memoria do financeiro; sem banco ou rede. */
public class InMemoryRepositories implements Repositories {
    private final Map<UUID, Quarto> quartos = new HashMap<>();
    private final Map<UUID, Hospede> hospedes = new HashMap<>();
    private final Map<UUID, Servico> servicos = new HashMap<>();
    private final Map<UUID, Reserva> reservas = new HashMap<>();
    private final Map<UUID, ContaHospedagem> contas = new HashMap<>();
    private final Map<UUID, Consumo> consumos = new HashMap<>();
    private final Map<String, UUID> chaves = new HashMap<>();
    public Map<UUID, Quarto> quartos() { return quartos; }
    public Map<UUID, Hospede> hospedes() { return hospedes; }
    public Map<UUID, Servico> servicos() { return servicos; }
    public Map<UUID, Reserva> reservas() { return reservas; }
    public Map<UUID, ContaHospedagem> contas() { return contas; }
    public Map<UUID, Consumo> consumos() { return consumos; }
    public Map<String, UUID> chavesReserva() { return chaves; }
}
