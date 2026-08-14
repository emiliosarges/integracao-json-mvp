package br.com.exemplo.exportadorjson.service;

import br.com.exemplo.exportadorjson.dto.ExportacaoResultadoDTO;
import br.com.exemplo.exportadorjson.dto.PessoaDTO;
import br.com.exemplo.exportadorjson.repository.AgendamentoRepository;
import br.com.exemplo.exportadorjson.repository.HistoricoRepository;
import br.com.exemplo.exportadorjson.repository.PessoaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class ExportacaoService {

    private final PessoaRepository pessoaRepository;
    private final HistoricoRepository historicoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final ObjectMapper objectMapper;
    private final Path diretorioSaida;
    private final String nomeArquivo;
    private final ReentrantLock lock = new ReentrantLock();

    public ExportacaoService(PessoaRepository pessoaRepository,
                             HistoricoRepository historicoRepository,
                             AgendamentoRepository agendamentoRepository,
                             ObjectMapper objectMapper,
                             @Value("${exportacao.diretorio}") String diretorioSaida,
                             @Value("${exportacao.arquivo:pessoas.json}") String nomeArquivo) {
        this.pessoaRepository = pessoaRepository;
        this.historicoRepository = historicoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.objectMapper = objectMapper;
        this.diretorioSaida = Path.of(diretorioSaida);
        this.nomeArquivo = nomeArquivo;
    }

    public ExportacaoResultadoDTO exportar(String origem) {
        LocalDateTime inicio = LocalDateTime.now();

        if (!lock.tryLock()) {
            return new ExportacaoResultadoDTO(false, origem, inicio, 0, null,
                    "Já existe uma exportação em andamento.");
        }

        Path temporario = null;
        try {
            List<PessoaDTO> pessoas = pessoaRepository.buscarTodas();
            Files.createDirectories(diretorioSaida);

            Path arquivoFinal = diretorioSaida.resolve(nomeArquivo).toAbsolutePath();
            temporario = diretorioSaida.resolve(nomeArquivo + ".tmp").toAbsolutePath();

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temporario.toFile(), pessoas);
            Files.move(temporario, arquivoFinal, StandardCopyOption.REPLACE_EXISTING);

            LocalDateTime fim = LocalDateTime.now();
            agendamentoRepository.atualizarUltimaExecucao(fim);
            historicoRepository.registrar(fim, origem, pessoas.size(), "SUCESSO",
                    "Arquivo JSON atualizado com sucesso.", arquivoFinal.toString());

            return new ExportacaoResultadoDTO(true, origem, fim, pessoas.size(),
                    arquivoFinal.toString(), "Arquivo JSON atualizado com sucesso.");
        } catch (Exception e) {
            LocalDateTime fim = LocalDateTime.now();
            String mensagem = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            try {
                agendamentoRepository.atualizarUltimaExecucao(fim);
                historicoRepository.registrar(fim, origem, null, "ERRO", mensagem, null);
            } catch (Exception ignored) {
                // Evita mascarar o erro principal se o próprio banco estiver indisponível.
            }
            if (temporario != null) {
                try { Files.deleteIfExists(temporario); } catch (Exception ignored) { }
            }
            return new ExportacaoResultadoDTO(false, origem, fim, 0, null, mensagem);
        } finally {
            lock.unlock();
        }
    }
}
