package br.edu.hotelaria.service;

import br.edu.hotelaria.domain.*;
import br.edu.hotelaria.exception.RegraNegocioException;
import br.edu.hotelaria.repository.InMemoryRepositories;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

/** Oraculo: ERS hoteleira 1.0. As falhas pertencem ao sistema didatico, nao ao oraculo. */
@ExtendWith(RegistroExecucao.class)
@TestMethodOrder(MethodOrderer.MethodName.class)
class EspecificacaoHoteleiraTest {
    private InMemoryRepositories repo;
    private HotelService hotel;
    private Quarto quarto;
    private Hospede hospede;
    private final LocalDate hoje = LocalDate.of(2026, 11, 18);
    private final LocalDate entrada = LocalDate.of(2026, 11, 20);
    private final LocalDate saida = LocalDate.of(2026, 11, 22);
    private static final String CHAVE = "11111111-1111-4111-8111-111111111111";
    private static final String OUTRA_CHAVE = "22222222-2222-4222-8222-222222222222";

    private static BigDecimal valor(String v) { return new BigDecimal(v); }
    @BeforeEach void preparar() {
        repo = new InMemoryRepositories();
        Clock clock = Clock.fixed(ZonedDateTime.of(hoje, LocalTime.NOON,
                ZoneId.of("America/Sao_Paulo")).toInstant(), ZoneId.of("America/Sao_Paulo"));
        hotel = new HotelService(repo, clock);
        quarto = hotel.criarQuarto("101", 2, valor("150.00"));
        hospede = hotel.criarHospede("Ana Lima", "HOS001");
        System.out.println("[DADO] Clock fixo=18/11/2026; quarto=101; capacidade=2; diaria=150.00");
    }
    private Reserva reservar(LocalDate inicio, LocalDate fim, String chave) {
        var r = hotel.criarReserva(hospede.id(), quarto.getId(), inicio, fim, 2, chave);
        System.out.printf("[OBTIDO] reserva=%s entrada=%s saida=%s noites=%d total=%s estado=%s%n",
                r.getId(), inicio, fim, r.getNoites(), r.getTotalDiarias(), r.getStatus());
        return r;
    }
    private void dinheiro(String esperado, BigDecimal obtido) {
        System.out.printf("[VERIFICACAO] esperado=%s obtido=%s%n", esperado, obtido);
        assertEquals(0, valor(esperado).compareTo(obtido), "Esperado=" + esperado + "; obtido=" + obtido);
    }
    private void exigirApi(String operacao, String motivo) {
        boolean existe = Arrays.stream(HotelService.class.getMethods()).anyMatch(m -> m.getName().equals(operacao));
        Assumptions.assumeTrue(existe, motivo);
        fail("API " + operacao + " encontrada: completar este caso com chamadas e assercoes comportamentais antes de avaliar o requisito.");
    }

    @Test @DisplayName("CT001 - Quarto valido [RF-002, RN-002/003, CA-003]")
    void ct001() {
        assertSame(quarto, repo.quartos().get(quarto.getId()));
        assertAll(() -> assertEquals("101", quarto.getNumero()),
                () -> assertEquals(2, quarto.getCapacidade()),
                () -> assertTrue(quarto.isAtivo()), () -> dinheiro("150.00", quarto.getDiaria()));
    }

    @Test @DisplayName("CT002 - Rejeitar diaria negativa [RF-002, RN-003, CA-005]")
    void ct002() {
        int antes = repo.quartos().size();
        assertAll(() -> assertThrows(RegraNegocioException.class, () -> {
                    var q = hotel.criarQuarto("102", 1, valor("-0.01"));
                    System.out.println("[OBTIDO] Quarto aceito com diaria=" + q.getDiaria());
                }), () -> assertEquals(antes, repo.quartos().size(), "Cadastro invalido nao deve persistir"));
    }

    @Test @DisplayName("CT003 - Rejeitar servico de preco zero [RF-012, RN-003, CA-023]")
    void ct003() {
        assertAll(() -> assertThrows(RegraNegocioException.class, () -> {
                    var s = hotel.criarServico("Cafe", valor("0.00"));
                    System.out.println("[OBTIDO] Servico aceito com preco=" + s.precoUnitario());
                }), () -> assertTrue(repo.servicos().isEmpty(), "Servico de preco zero nao deve persistir"));
    }

    @Test @DisplayName("CT004 - Arredondar diaria 10.005 [RF-002/006, RN-003/007, CA-013]")
    void ct004() {
        var q = hotel.criarQuarto("102", 2, valor("10.005"));
        var r = hotel.criarReserva(hospede.id(), q.getId(), entrada, saida, 2, CHAVE);
        assertAll(() -> dinheiro("10.01", repo.quartos().get(q.getId()).getDiaria()),
                () -> dinheiro("20.02", r.getTotalDiarias()));
    }

    @Test @DisplayName("CT005 - Reserva confirmada nao abre conta [RF-005/011, RN-011]")
    void ct005() {
        var r = reservar(entrada, saida, CHAVE);
        assertSame(r, repo.reservas().get(r.getId()));
        assertEquals(StatusReserva.CONFIRMADA, r.getStatus());
        dinheiro("300.00", r.getTotalDiarias());
        assertTrue(repo.contas().isEmpty(), "Conta so deve nascer no check-in");
        // A ausencia de conta e verificavel; receita por periodo e tratada no CT011 bloqueado.
    }

    @Test @DisplayName("CT006 - Check-in unico [RF-009/010/011, RN-010/011, CA-020/022]")
    void ct006() {
        reservar(hoje, hoje.plusDays(2), CHAVE);
        exigirApi("checkIn", "Check-in inexistente: nao e possivel iniciar hospedagem, abrir conta e repetir a operacao.");
    }

    @Test @DisplayName("CT007 - Cancelamento de consumo retira valor uma vez [RF-014/015, RN-013/014, CA-026/028]")
    void ct007() {
        // Fixture direta para isolar o cancelamento sem depender do check-in ausente.
        // Nao comprova o fluxo de abertura de conta ou uma hospedagem valida ponta a ponta.
        var conta = new ContaHospedagem(UUID.randomUUID(), valor("300.00"));
        repo.contas().put(conta.getId(), conta);
        System.out.println("[FIXTURE] Conta ABERTA inserida diretamente; totalDiarias=300.00");
        var servico = hotel.criarServico("Lavanderia", valor("100.00"));
        var consumo = hotel.registrarConsumo(conta.getId(), servico.id(), 1);
        dinheiro("400.00", hotel.totalConta(conta.getId()));
        hotel.cancelarConsumo(consumo.getId());
        BigDecimal primeiro = hotel.totalConta(conta.getId());
        hotel.cancelarConsumo(consumo.getId());
        assertAll(() -> dinheiro("300.00", primeiro),
                () -> dinheiro("300.00", hotel.totalConta(conta.getId())),
                () -> assertEquals(primeiro, hotel.totalConta(conta.getId()), "Repeticao nao deve retirar novamente"),
                () -> assertEquals(StatusConsumo.CANCELADO, consumo.getStatus()));
    }

    @Test @DisplayName("CT008 - Rejeitar reserva sobreposta [RF-004/005, RN-006, CA-008]")
    void ct008() {
        var original = reservar(entrada, saida, CHAVE);
        assertAll(() -> {
                    var e = assertThrows(RegraNegocioException.class,
                            () -> reservar(entrada.plusDays(1), saida.plusDays(1), OUTRA_CHAVE));
                    assertEquals("MSG-007", e.getCodigo());
                }, () -> assertEquals(1, repo.reservas().size(), "Conflito nao deve criar segunda reserva"),
                () -> assertFalse(repo.chavesReserva().containsKey(OUTRA_CHAVE), "Rejeicao nao consome chave"),
                () -> assertSame(original, repo.reservas().get(original.getId())));
    }

    @Test @DisplayName("CT009 - Reserva idempotente [RF-009, RN-010, CA-018]")
    void ct009() {
        var primeira = reservar(entrada, saida, CHAVE);
        var segunda = assertDoesNotThrow(() -> reservar(entrada, saida, CHAVE));
        assertAll(() -> assertEquals(primeira.getId(), segunda.getId()),
                () -> assertEquals(1, repo.reservas().size()),
                () -> assertEquals(1, repo.chavesReserva().size()),
                () -> dinheiro("300.00", hotel.totalReservasConfirmadas()));
    }

    @Test @DisplayName("CT010 - Taxa de ocupacao de 25% [RF-021, RN-020, CA-038]")
    void ct010() {
        exigirApi("consultarOcupacao", "Nao existe consulta de quartos aptos/ocupados e taxa por data; check-in tambem ausente. Nao e possivel preparar 1 hospedagem em 4 quartos aptos.");
    }

    @Test @DisplayName("CT011 - Receita por periodo inclusivo [RF-022, RN-021, CA-039]")
    void ct011() {
        exigirApi("consultarReceita", "Nao existem pagamento e consulta de receita por periodo; nao e possivel preparar pagamentos nas datas-limite.");
    }

    @Test @DisplayName("CT012 - Rejeitar saida igual a entrada [RF-005, RN-004, CA-010]")
    void ct012() {
        assertAll(() -> assertThrows(RegraNegocioException.class, () -> reservar(entrada, entrada, CHAVE)),
                () -> assertTrue(repo.reservas().isEmpty(), "Reserva de zero noites nao deve persistir"),
                () -> assertFalse(repo.chavesReserva().containsKey(CHAVE), "Rejeicao nao consome chave"));
    }

    @Test @DisplayName("CT013 - Conta fechada recusa consumo [RF-013/016, RN-012/015, CA-025/029]")
    void ct013() {
        exigirApi("fecharConta", "Existe ContaHospedagem e enum FECHADA, mas nao existe fechamento ou totalFechado. Nao e possivel preparar conta fechada pelo fluxo de negocio.");
    }

    @Test @DisplayName("CT014 - Rejeitar pagamento acima do total [RF-017, RN-016, CA-032]")
    void ct014() {
        exigirApi("pagarConta", "Pagamento e fechamento inexistentes. Nao e possivel preparar conta FECHADA de 320.02 e solicitar 320.03.");
    }

    @Test @DisplayName("CT015 - Observacao de 120 caracteres [RF-026, RN-024, CA-044]")
    void ct015() {
        String observacao = "A".repeat(120);
        assertEquals(120, observacao.codePointCount(0, observacao.length()));
        boolean existe = Arrays.stream(Reserva.class.getMethods()).anyMatch(m -> m.getName().equals("getObservacao"));
        Assumptions.assumeTrue(existe, "Reserva nao possui campo/API de observacao; nao e possivel persistir e conferir os 120 caracteres.");
        fail("API de observacao encontrada: completar chamadas de persistencia e assercoes antes de avaliar o requisito.");
    }
}
