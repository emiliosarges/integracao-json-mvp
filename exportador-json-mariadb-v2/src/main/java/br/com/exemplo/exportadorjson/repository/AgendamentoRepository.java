package br.com.exemplo.exportadorjson.repository;

import br.com.exemplo.exportadorjson.dto.AgendamentoDTO;
import br.com.exemplo.exportadorjson.dto.AgendamentoRequest;
import br.com.exemplo.exportadorjson.model.TipoFrequencia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Repository
public class AgendamentoRepository {

    private final JdbcTemplate jdbcTemplate;

    public AgendamentoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public AgendamentoDTO buscar() {
        return jdbcTemplate.queryForObject("""
                SELECT ativo, tipo_frequencia, intervalo, horario, dia_mes,
                       ultima_execucao, proxima_execucao
                FROM configuracao_exportacao
                WHERE id = 1
                """, (rs, rowNum) -> new AgendamentoDTO(
                rs.getBoolean("ativo"),
                TipoFrequencia.valueOf(rs.getString("tipo_frequencia")),
                (Integer) rs.getObject("intervalo"),
                rs.getTime("horario") == null ? null : rs.getTime("horario").toLocalTime(),
                (Integer) rs.getObject("dia_mes"),
                rs.getTimestamp("ultima_execucao") == null ? null : rs.getTimestamp("ultima_execucao").toLocalDateTime(),
                rs.getTimestamp("proxima_execucao") == null ? null : rs.getTimestamp("proxima_execucao").toLocalDateTime()
        ));
    }

    public void atualizarConfiguracao(AgendamentoRequest request) {
        jdbcTemplate.update("""
                UPDATE configuracao_exportacao
                   SET ativo = ?, tipo_frequencia = ?, intervalo = ?, horario = ?, dia_mes = ?
                 WHERE id = 1
                """,
                request.ativo(),
                request.tipoFrequencia().name(),
                request.intervalo(),
                request.horario() == null ? null : Time.valueOf(request.horario()),
                request.diaMes());
    }

    public void atualizarProximaExecucao(LocalDateTime proximaExecucao) {
        jdbcTemplate.update("""
                UPDATE configuracao_exportacao
                   SET proxima_execucao = ?
                 WHERE id = 1
                """, proximaExecucao == null ? null : Timestamp.valueOf(proximaExecucao));
    }

    public void atualizarUltimaExecucao(LocalDateTime ultimaExecucao) {
        jdbcTemplate.update("""
                UPDATE configuracao_exportacao
                   SET ultima_execucao = ?
                 WHERE id = 1
                """, Timestamp.valueOf(ultimaExecucao));
    }
}
