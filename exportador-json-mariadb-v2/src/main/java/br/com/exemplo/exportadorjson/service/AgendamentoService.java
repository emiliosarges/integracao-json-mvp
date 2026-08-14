package br.com.exemplo.exportadorjson.service;

import br.com.exemplo.exportadorjson.dto.AgendamentoDTO;
import br.com.exemplo.exportadorjson.dto.AgendamentoRequest;
import br.com.exemplo.exportadorjson.model.TipoFrequencia;
import br.com.exemplo.exportadorjson.repository.AgendamentoRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.concurrent.ScheduledFuture;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;
    private final ExportacaoService exportacaoService;
    private final TaskScheduler taskScheduler;
    private final ZoneId zoneId;
    private ScheduledFuture<?> tarefaAtual;

    public AgendamentoService(AgendamentoRepository repository,
                              ExportacaoService exportacaoService,
                              TaskScheduler taskScheduler,
                              @Value("${exportacao.timezone:America/Sao_Paulo}") String timezone) {
        this.repository = repository;
        this.exportacaoService = exportacaoService;
        this.taskScheduler = taskScheduler;
        this.zoneId = ZoneId.of(timezone);
    }

    @PostConstruct
    public void inicializar() {
        reagendar();
    }

    public synchronized AgendamentoDTO buscar() {
        return repository.buscar();
    }

    public synchronized AgendamentoDTO salvar(AgendamentoRequest request) {
        validar(request);
        repository.atualizarConfiguracao(request);
        reagendar();
        return repository.buscar();
    }

    public synchronized void reagendar() {
        cancelarAtual();

        AgendamentoDTO config = repository.buscar();
        if (!config.ativo()) {
            repository.atualizarProximaExecucao(null);
            return;
        }

        LocalDateTime agora = LocalDateTime.now(zoneId);
        LocalDateTime proxima = calcularProxima(config, agora);
        repository.atualizarProximaExecucao(proxima);

        Instant instante = proxima.atZone(zoneId).toInstant();
        tarefaAtual = taskScheduler.schedule(() -> {
            try {
                exportacaoService.exportar("AGENDADO");
            } finally {
                reagendar();
            }
        }, instante);
    }

    private void cancelarAtual() {
        if (tarefaAtual != null && !tarefaAtual.isDone()) {
            tarefaAtual.cancel(false);
        }
        tarefaAtual = null;
    }

    private LocalDateTime calcularProxima(AgendamentoDTO config, LocalDateTime agora) {
        return switch (config.tipoFrequencia()) {
            case HORAS -> agora.plusHours(valorPositivo(config.intervalo(), 1))
                    .withSecond(0).withNano(0);
            case DIAS -> proximaPorDias(agora, valorPositivo(config.intervalo(), 1),
                    config.horario() == null ? LocalTime.of(8, 0) : config.horario());
            case MENSAL -> proximaMensal(agora,
                    config.diaMes() == null ? 1 : config.diaMes(),
                    config.horario() == null ? LocalTime.of(8, 0) : config.horario());
        };
    }

    private LocalDateTime proximaPorDias(LocalDateTime agora, int intervalo, LocalTime horario) {
        LocalDateTime candidata = LocalDateTime.of(agora.toLocalDate(), horario);
        if (!candidata.isAfter(agora)) {
            candidata = candidata.plusDays(intervalo);
        }
        return candidata.withSecond(0).withNano(0);
    }

    private LocalDateTime proximaMensal(LocalDateTime agora, int diaMes, LocalTime horario) {
        int dia = Math.max(1, Math.min(diaMes, 31));
        YearMonth mes = YearMonth.from(agora);
        LocalDateTime candidata = dataMensal(mes, dia, horario);
        if (!candidata.isAfter(agora)) {
            candidata = dataMensal(mes.plusMonths(1), dia, horario);
        }
        return candidata.withSecond(0).withNano(0);
    }

    private LocalDateTime dataMensal(YearMonth mes, int dia, LocalTime horario) {
        int diaValido = Math.min(dia, mes.lengthOfMonth());
        return LocalDateTime.of(mes.atDay(diaValido), horario);
    }

    private int valorPositivo(Integer valor, int padrao) {
        return valor == null || valor < 1 ? padrao : valor;
    }

    private void validar(AgendamentoRequest request) {
        if (request.tipoFrequencia() == null) {
            throw new IllegalArgumentException("Tipo de frequência é obrigatório.");
        }
        if ((request.tipoFrequencia() == TipoFrequencia.HORAS || request.tipoFrequencia() == TipoFrequencia.DIAS)
                && (request.intervalo() == null || request.intervalo() < 1)) {
            throw new IllegalArgumentException("O intervalo deve ser maior ou igual a 1.");
        }
        if ((request.tipoFrequencia() == TipoFrequencia.DIAS || request.tipoFrequencia() == TipoFrequencia.MENSAL)
                && request.horario() == null) {
            throw new IllegalArgumentException("O horário é obrigatório para essa frequência.");
        }
        if (request.tipoFrequencia() == TipoFrequencia.MENSAL
                && (request.diaMes() == null || request.diaMes() < 1 || request.diaMes() > 31)) {
            throw new IllegalArgumentException("O dia do mês deve estar entre 1 e 31.");
        }
    }
}
