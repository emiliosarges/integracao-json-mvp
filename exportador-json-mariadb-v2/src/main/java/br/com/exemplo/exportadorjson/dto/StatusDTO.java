package br.com.exemplo.exportadorjson.dto;

import java.time.LocalDateTime;

public record StatusDTO(
        boolean agendamentoAtivo,
        LocalDateTime ultimaExecucao,
        LocalDateTime proximaExecucao,
        HistoricoDTO ultimoResultado
) {
}
