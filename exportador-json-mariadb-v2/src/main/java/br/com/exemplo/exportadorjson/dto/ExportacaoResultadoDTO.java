package br.com.exemplo.exportadorjson.dto;

import java.time.LocalDateTime;

public record ExportacaoResultadoDTO(
        boolean sucesso,
        String origem,
        LocalDateTime executadoEm,
        int quantidadeRegistros,
        String arquivo,
        String mensagem
) {
}
