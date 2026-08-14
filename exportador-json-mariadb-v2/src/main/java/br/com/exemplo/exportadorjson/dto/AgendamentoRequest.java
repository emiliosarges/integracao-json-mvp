package br.com.exemplo.exportadorjson.dto;

import br.com.exemplo.exportadorjson.model.TipoFrequencia;

import java.time.LocalTime;

public record AgendamentoRequest(
        boolean ativo,
        TipoFrequencia tipoFrequencia,
        Integer intervalo,
        LocalTime horario,
        Integer diaMes
) {
}
