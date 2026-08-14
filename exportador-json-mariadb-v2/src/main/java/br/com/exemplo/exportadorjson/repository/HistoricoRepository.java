package br.com.exemplo.exportadorjson.repository;

import br.com.exemplo.exportadorjson.dto.HistoricoDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class HistoricoRepository {

    private final JdbcTemplate jdbcTemplate;

    public HistoricoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void registrar(LocalDateTime dataExecucao, String origem, Integer quantidade,
                          String status, String mensagem, String arquivo) {
        jdbcTemplate.update("""
                INSERT INTO historico_exportacao
                    (data_execucao, origem, quantidade_registros, status, mensagem, arquivo)
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                Timestamp.valueOf(dataExecucao), origem, quantidade, status, mensagem, arquivo);
    }

    public List<HistoricoDTO> listar(int limite) {
        int limiteSeguro = Math.max(1, Math.min(limite, 100));
        return jdbcTemplate.query("""
                SELECT id, data_execucao, origem, quantidade_registros, status, mensagem, arquivo
                  FROM historico_exportacao
                 ORDER BY id DESC
                 LIMIT ?
                """, (rs, rowNum) -> new HistoricoDTO(
                rs.getLong("id"),
                rs.getTimestamp("data_execucao").toLocalDateTime(),
                rs.getString("origem"),
                (Integer) rs.getObject("quantidade_registros"),
                rs.getString("status"),
                rs.getString("mensagem"),
                rs.getString("arquivo")
        ), limiteSeguro);
    }

    public HistoricoDTO buscarUltimo() {
        List<HistoricoDTO> itens = listar(1);
        return itens.isEmpty() ? null : itens.get(0);
    }
}
