package br.com.exemplo.exportadorjson.repository;

import br.com.exemplo.exportadorjson.dto.PessoaDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PessoaRepository {

    private final JdbcTemplate jdbcTemplate;

    public PessoaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PessoaDTO> buscarTodas() {
        String sql = """
                SELECT id, nome, telefone
                FROM pessoa
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new PessoaDTO(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("telefone")
        ));
    }
}
