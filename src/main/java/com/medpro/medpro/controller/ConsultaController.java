package com.medpro.medpro.controller;

import com.medpro.medpro.domain.consulta.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Rotas de consultas. O controller só recebe e devolve dados:
 * as regras de negócio ficam nos validadores injetados em AgendaDeConsultas.
 */
@RestController
@RequestMapping("/consultas")
public class ConsultaController {

    private final AgendaDeConsultas agenda;
    private final ConsultaRepository repository;

    public ConsultaController(AgendaDeConsultas agenda, ConsultaRepository repository) {
        this.agenda = agenda;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<DadosDetalhamentoConsulta> agendar(@RequestBody @Valid DadosAgendamentoConsulta dados,
                                                             UriComponentsBuilder uriBuilder) {
        var consulta = agenda.agendar(dados);
        var uri = uriBuilder.path("/consultas/{id}").buildAndExpand(consulta.id()).toUri();
        return ResponseEntity.created(uri).body(consulta);
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemConsulta>> listar(
            @PageableDefault(size = 10, sort = {"data"}, direction = Sort.Direction.ASC) Pageable paginacao) {
        var page = repository.findAllBy(paginacao).map(DadosListagemConsulta::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DadosListagemConsulta> detalhar(@PathVariable Long id) {
        var consulta = repository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Consulta não encontrada"));
        return ResponseEntity.ok(new DadosListagemConsulta(consulta));
    }

    @DeleteMapping
    public ResponseEntity<Void> cancelar(@RequestBody @Valid DadosCancelamentoConsulta dados) {
        agenda.cancelar(dados);
        return ResponseEntity.noContent().build();
    }
}
