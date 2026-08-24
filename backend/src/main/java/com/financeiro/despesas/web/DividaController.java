package com.financeiro.despesas.web;

import com.financeiro.despesas.service.DividaService;
import com.financeiro.despesas.web.dto.DividaRequest;
import com.financeiro.despesas.web.dto.DividaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/dividas")
@RequiredArgsConstructor
public class DividaController {

    private final DividaService service;

    @GetMapping
    public List<DividaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public DividaResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<DividaResponse> criar(@Valid @RequestBody DividaRequest request) {
        DividaResponse criada = service.criar(request);
        return ResponseEntity.created(URI.create("/api/dividas/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public DividaResponse atualizar(@PathVariable Long id, @Valid @RequestBody DividaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
