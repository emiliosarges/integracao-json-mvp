package br.com.exemplo.exportadorjson.controller;

import br.com.exemplo.exportadorjson.dto.AgendamentoDTO;
import br.com.exemplo.exportadorjson.dto.AgendamentoRequest;
import br.com.exemplo.exportadorjson.service.AgendamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/agendamento")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @GetMapping
    public AgendamentoDTO buscar() {
        return service.buscar();
    }

    @PutMapping
    public ResponseEntity<?> salvar(@RequestBody AgendamentoRequest request) {
        try {
            return ResponseEntity.ok(service.salvar(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensagem", e.getMessage()));
        }
    }
}
