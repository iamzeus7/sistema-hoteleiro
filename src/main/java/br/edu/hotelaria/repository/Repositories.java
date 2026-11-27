package br.edu.hotelaria.repository;

import br.edu.hotelaria.domain.*;
import java.util.Map;
import java.util.UUID;

public interface Repositories {
    Map<UUID, Quarto> quartos();
    Map<UUID, Hospede> hospedes();
    Map<UUID, Servico> servicos();
    Map<UUID, Reserva> reservas();
    Map<UUID, ContaHospedagem> contas();
    Map<UUID, Consumo> consumos();
    Map<String, UUID> chavesReserva();
}
