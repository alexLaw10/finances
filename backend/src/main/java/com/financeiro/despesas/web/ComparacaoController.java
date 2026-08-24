package com.financeiro.despesas.web;

import com.financeiro.despesas.service.ComparacaoService;
import com.financeiro.despesas.web.dto.ComparacaoRequest;
import com.financeiro.despesas.web.dto.ComparacaoResponse;
import com.financeiro.despesas.web.dto.ComprarItemRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/comparacoes")
@RequiredArgsConstructor
public class ComparacaoController {

    private final ComparacaoService service;

    @GetMapping
    public List<ComparacaoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ComparacaoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<ComparacaoResponse> criar(@Valid @RequestBody ComparacaoRequest request) {
        ComparacaoResponse criada = service.criar(request);
        return ResponseEntity.created(URI.create("/api/comparacoes/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public ComparacaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ComparacaoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }

    @PatchMapping("/{id}/itens/{indice}/comprado")
    public ComparacaoResponse alternarComprado(
            @PathVariable Long id, @PathVariable int indice, @RequestBody ComprarItemRequest request) {
        return service.alternarComprado(id, indice, request.comprado());
    }
}
