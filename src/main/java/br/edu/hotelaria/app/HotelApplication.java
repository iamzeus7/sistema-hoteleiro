package br.edu.hotelaria.app;

import br.edu.hotelaria.repository.InMemoryRepositories;
import br.edu.hotelaria.service.HotelService;
import java.math.BigDecimal;
import java.time.*;

public class HotelApplication {
    public static void main(String[] args) {
        var hotel = new HotelService(new InMemoryRepositories(), Clock.system(ZoneId.of("America/Sao_Paulo")));
        var quarto = hotel.criarQuarto("101", 2, new BigDecimal("150.00"));
        var hospede = hotel.criarHospede("Ana Lima", "HOS001");
        var hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        var reserva = hotel.criarReserva(hospede.id(), quarto.getId(), hoje, hoje.plusDays(2), 2,
                "11111111-1111-4111-8111-111111111111");
        System.out.printf("Reserva %s: %d noites; total R$ %s; estado %s%n",
                reserva.getId(), reserva.getNoites(), reserva.getTotalDiarias(), reserva.getStatus());
        System.out.println("Versao didatica incompleta. Consulte README.md e LIMITACOES.md.");
    }
}
