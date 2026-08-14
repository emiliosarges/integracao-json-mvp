package br.com.exemplo.exportadorjson.dto;

import br.com.exemplo.exportadorjson.model.TipoFrequencia;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record AgendamentoDTO(
        boolean ativo,
        TipoFrequencia tipoFrequencia,
        Integer intervalo,
        LocalTime horario,
        Integer diaMes,
        LocalDateTime ultimaExecucao,
        LocalDateTime proximaExecucao
) {
}
