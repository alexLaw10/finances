package com.financeiro.despesas.web;

import com.financeiro.despesas.service.PatrimonioItemService;
import com.financeiro.despesas.web.dto.PatrimonioItemRequest;
import com.financeiro.despesas.web.dto.PatrimonioItemResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/patrimonio")
@RequiredArgsConstructor
public class PatrimonioItemController {

    private final PatrimonioItemService service;

    @GetMapping
    public List<PatrimonioItemResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PatrimonioItemResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<PatrimonioItemResponse> criar(@Valid @RequestBody PatrimonioItemRequest request) {
        PatrimonioItemResponse criado = service.criar(request);
        return ResponseEntity.created(URI.create("/api/patrimonio/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public PatrimonioItemResponse atualizar(@PathVariable Long id, @Valid @RequestBody PatrimonioItemRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
