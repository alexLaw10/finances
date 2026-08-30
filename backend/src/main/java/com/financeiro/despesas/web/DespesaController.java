package com.financeiro.despesas.web;

import com.financeiro.despesas.domain.CategoriaDespesa;
import com.financeiro.despesas.domain.Despesa;
import com.financeiro.despesas.domain.EscopoEdicao;
import com.financeiro.despesas.domain.StatusDespesa;
import com.financeiro.despesas.service.DespesaService;
import com.financeiro.despesas.web.dto.DespesaRequest;
import com.financeiro.despesas.web.dto.DespesaResponse;
import com.financeiro.despesas.web.dto.ResumoDespesasResponse;
import com.financeiro.despesas.web.dto.StatusUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/despesas")
@RequiredArgsConstructor
public class DespesaController {

    private final DespesaService service;

    @GetMapping
    public List<DespesaResponse> listar(
            @RequestParam(required = false) String mes,
            @RequestParam(required = false) StatusDespesa status,
            @RequestParam(required = false) CategoriaDespesa categoria
    ) {
        return service.listar(mes, status, categoria);
    }

    @GetMapping("/{id}")
    public DespesaResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/resumo")
    public ResumoDespesasResponse resumo(@RequestParam(required = false) String mes) {
        String mesReferencia = (mes != null) ? mes : YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return service.resumir(mesReferencia);
    }

    @PostMapping
    public ResponseEntity<DespesaResponse> criar(@Valid @RequestBody DespesaRequest request) {
        DespesaResponse criada = service.criar(request);
        return ResponseEntity.created(URI.create("/api/despesas/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public DespesaResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody DespesaRequest request,
            @RequestParam(defaultValue = "ESTE") EscopoEdicao escopo) {
        return service.atualizar(id, request, escopo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }

    @PatchMapping("/{id}/status")
    public DespesaResponse atualizarStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return service.atualizarStatus(id, request.status());
    }

    @PostMapping(value = "/{id}/nota-fiscal", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DespesaResponse anexarNotaFiscal(@PathVariable Long id, @RequestParam("arquivo") MultipartFile arquivo) {
        try {
            String contentType = arquivo.getContentType() != null ? arquivo.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
            return service.anexarNotaFiscal(id, arquivo.getOriginalFilename(), contentType, arquivo.getBytes());
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler o arquivo enviado", e);
        }
    }

    @GetMapping("/{id}/nota-fiscal")
    public ResponseEntity<byte[]> baixarNotaFiscal(@PathVariable Long id) {
        Despesa despesa = service.buscarEntidadeComNotaFiscal(id);

        String nome = despesa.getNotaFiscalNome() != null ? despesa.getNotaFiscalNome() : "nota-fiscal";
        String tipo = despesa.getNotaFiscalTipo() != null ? despesa.getNotaFiscalTipo() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(tipo))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(nome).build().toString())
                .body(despesa.getNotaFiscalConteudo());
    }

    @DeleteMapping("/{id}/nota-fiscal")
    public DespesaResponse removerNotaFiscal(@PathVariable Long id) {
        return service.removerNotaFiscal(id);
    }
}
