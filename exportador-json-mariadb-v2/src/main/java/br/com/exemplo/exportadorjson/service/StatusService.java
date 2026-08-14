package br.com.exemplo.exportadorjson.service;

import br.com.exemplo.exportadorjson.dto.AgendamentoDTO;
import br.com.exemplo.exportadorjson.dto.StatusDTO;
import br.com.exemplo.exportadorjson.repository.AgendamentoRepository;
import br.com.exemplo.exportadorjson.repository.HistoricoRepository;
import org.springframework.stereotype.Service;

@Service
public class StatusService {

    private final AgendamentoRepository agendamentoRepository;
    private final HistoricoRepository historicoRepository;

    public StatusService(AgendamentoRepository agendamentoRepository,
                         HistoricoRepository historicoRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.historicoRepository = historicoRepository;
    }

    public StatusDTO buscar() {
        AgendamentoDTO a = agendamentoRepository.buscar();
        return new StatusDTO(a.ativo(), a.ultimaExecucao(), a.proximaExecucao(),
                historicoRepository.buscarUltimo());
    }
}
