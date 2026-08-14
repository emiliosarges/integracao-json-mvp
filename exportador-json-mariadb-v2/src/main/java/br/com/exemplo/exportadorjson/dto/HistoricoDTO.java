package br.com.exemplo.exportadorjson.dto;

import java.time.LocalDateTime;

public record HistoricoDTO(
        Long id,
        LocalDateTime dataExecucao,
        String origem,
        Integer quantidadeRegistros,
        String status,
        String mensagem,
        String arquivo
) {
}
