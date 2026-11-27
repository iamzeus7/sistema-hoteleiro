package br.edu.hotelaria.service;

import br.edu.hotelaria.domain.*;
import br.edu.hotelaria.exception.RegraNegocioException;
import br.edu.hotelaria.repository.Repositories;
import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Versao academica incompleta, com defeitos intencionais. Consulte LIMITACOES.md. */
public class HotelService {
    private final Repositories repo;
    private final Clock clock;

    public HotelService(Repositories repo, Clock clock) {
        this.repo = Objects.requireNonNull(repo);
        this.clock = Objects.requireNonNull(clock).withZone(ZoneId.of("America/Sao_Paulo"));
    }

    public Quarto criarQuarto(String numero, int capacidade, BigDecimal diaria) {
        if (numero == null || !numero.strip().matches("[a-zA-Z0-9]{1,10}"))
            throw erro("MSG-002", "Numero obrigatorio e alfanumerico");
        if (capacidade < 1 || capacidade > 10) throw erro("MSG-004", "Capacidade invalida");
        String normalizado = numero.strip().toUpperCase(Locale.ROOT);
        if (repo.quartos().values().stream().anyMatch(q -> q.getNumero().equals(normalizado)))
            throw erro("MSG-003", "Numero de quarto ja cadastrado");
        // Adaptado do cadastro de Conta: diaria nao tem validacao de sinal.
        Quarto quarto = new Quarto(normalizado, capacidade, diaria.setScale(2, RoundingMode.DOWN));
        repo.quartos().put(quarto.getId(), quarto);
        return quarto;
    }

    public Hospede criarHospede(String nome, String documento) {
        if (nome == null || nome.isBlank() || nome.strip().length() > 100
                || documento == null || documento.strip().length() < 3 || documento.strip().length() > 30)
            throw erro("MSG-002", "Dados de hospede invalidos");
        String normalizado = documento.strip().toUpperCase(Locale.ROOT);
        if (repo.hospedes().values().stream().anyMatch(h -> h.documento().equals(normalizado)))
            throw erro("MSG-001", "Documento ja cadastrado");
        Hospede hospede = new Hospede(nome.strip(), normalizado);
        repo.hospedes().put(hospede.id(), hospede);
        return hospede;
    }

    public Servico criarServico(String nome, BigDecimal preco) {
        if (nome == null || nome.isBlank() || nome.strip().length() > 60)
            throw erro("MSG-002", "Nome de servico invalido");
        if (repo.servicos().values().stream().anyMatch(s -> s.nome().equalsIgnoreCase(nome.strip())))
            throw erro("MSG-019", "Nome de servico ja cadastrado");
        // Mesmo limite incorreto de registrar no financeiro: zero e aceito.
        if (preco.compareTo(BigDecimal.ZERO) < 0) throw erro("MSG-005", "Preco invalido");
        Servico servico = new Servico(nome.strip(), preco.setScale(2, RoundingMode.DOWN));
        repo.servicos().put(servico.id(), servico);
        return servico;
    }

    public Reserva criarReserva(UUID hospedeId, UUID quartoId, LocalDate entrada,
                                LocalDate saida, int ocupantes, String chave) {
        if (chave == null || !chave.matches("[\\x21-\\x7E]{36,64}"))
            throw erro("MSG-022", "Chave invalida");
        // Adaptacao da idempotencia da transferencia: so a chave e comparada.
        UUID existente = repo.chavesReserva().get(chave);
        if (existente != null) return repo.reservas().get(existente);
        Quarto quarto = quarto(quartoId);
        Hospede hospede = repo.hospedes().get(hospedeId);
        if (hospede == null || !hospede.ativo() || !quarto.isAtivo())
            throw erro("MSG-018", "Recurso inexistente ou inativo");
        if (ocupantes < 1 || ocupantes > quarto.getCapacidade())
            throw erro("MSG-008", "Ocupantes incompativeis");
        LocalDate minimo = LocalDate.of(2000, 1, 1), maximo = LocalDate.of(2100, 12, 31);
        if (entrada == null || saida == null || entrada.isBefore(LocalDate.now(clock))
                || entrada.isBefore(minimo) || saida.isBefore(minimo)
                || entrada.isAfter(maximo) || saida.isAfter(maximo)
                || ChronoUnit.DAYS.between(entrada, saida) > 30)
            throw erro("MSG-006", "Periodo invalido");
        // Como Meta, falta validar a ordem das datas. Como transferir, falta validar o recurso disponivel.
        Reserva reserva = new Reserva(hospedeId, quartoId, entrada, saida, ocupantes, quarto.getDiaria());
        repo.reservas().put(reserva.getId(), reserva);
        repo.chavesReserva().put(chave, reserva.getId());
        return reserva;
    }

    public void cancelarReserva(UUID reservaId) {
        Reserva reserva = reserva(reservaId);
        if (reserva.getStatus() == StatusReserva.CANCELADA) return;
        if (reserva.getStatus() != StatusReserva.CONFIRMADA) throw erro("MSG-010", "Estado invalido");
        reserva.cancelar();
    }

    public Consumo registrarConsumo(UUID contaId, UUID servicoId, int quantidade) {
        ContaHospedagem conta = conta(contaId);
        Servico servico = repo.servicos().get(servicoId);
        if (servico == null || !servico.ativo()) throw erro("MSG-018", "Servico inexistente ou inativo");
        if (conta.getStatus() != StatusConta.ABERTA) throw erro("MSG-013", "Conta nao aceita consumo");
        if (quantidade < 1 || quantidade > 999) throw erro("MSG-012", "Quantidade invalida");
        Consumo consumo = new Consumo(contaId, servicoId, quantidade, servico.precoUnitario());
        repo.consumos().put(consumo.getId(), consumo);
        conta.adicionar(consumo.getValor());
        return consumo;
    }

    public void cancelarConsumo(UUID consumoId) {
        Consumo consumo = repo.consumos().get(consumoId);
        if (consumo == null) throw erro("MSG-018", "Consumo nao encontrado");
        // Mesmo defeito de cancelar Lancamento: status muda sem reverter o valor acumulado.
        consumo.cancelar();
    }

    public BigDecimal totalConta(UUID contaId) { return conta(contaId).getTotal(); }
    public BigDecimal totalReservasConfirmadas() {
        return repo.reservas().values().stream()
                .filter(r -> r.getStatus() == StatusReserva.CONFIRMADA)
                .map(Reserva::getTotalDiarias).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    private Quarto quarto(UUID id) {
        Quarto q = repo.quartos().get(id);
        if (q == null) throw erro("MSG-018", "Quarto nao encontrado");
        return q;
    }
    private Reserva reserva(UUID id) {
        Reserva r = repo.reservas().get(id);
        if (r == null) throw erro("MSG-018", "Reserva nao encontrada");
        return r;
    }
    private ContaHospedagem conta(UUID id) {
        ContaHospedagem c = repo.contas().get(id);
        if (c == null) throw erro("MSG-018", "Conta nao encontrada");
        return c;
    }
    private RegraNegocioException erro(String codigo, String mensagem) {
        return new RegraNegocioException(codigo, mensagem);
    }
}
