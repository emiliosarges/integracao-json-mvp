package br.com.exemplo.exportadorjson.controller;

import br.com.exemplo.exportadorjson.dto.ExportacaoResultadoDTO;
import br.com.exemplo.exportadorjson.dto.HistoricoDTO;
import br.com.exemplo.exportadorjson.dto.StatusDTO;
import br.com.exemplo.exportadorjson.repository.HistoricoRepository;
import br.com.exemplo.exportadorjson.service.ExportacaoService;
import br.com.exemplo.exportadorjson.service.StatusService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exportacao")
public class ExportacaoController {

    private final ExportacaoService exportacaoService;
    private final HistoricoRepository historicoRepository;
    private final StatusService statusService;

    public ExportacaoController(ExportacaoService exportacaoService,
                                HistoricoRepository historicoRepository,
                                StatusService statusService) {
        this.exportacaoService = exportacaoService;
        this.historicoRepository = historicoRepository;
        this.statusService = statusService;
    }

    @PostMapping("/executar")
    public ResponseEntity<ExportacaoResultadoDTO> executarAgora() {
        ExportacaoResultadoDTO resultado = exportacaoService.exportar("MANUAL");
        return ResponseEntity.status(resultado.sucesso() ? HttpStatus.OK : HttpStatus.INTERNAL_SERVER_ERROR)
                .body(resultado);
    }

    @GetMapping("/status")
    public StatusDTO status() {
        return statusService.buscar();
    }

    @GetMapping("/historico")
    public List<HistoricoDTO> historico(@RequestParam(defaultValue = "20") int limit) {
        return historicoRepository.listar(limit);
    }
}
