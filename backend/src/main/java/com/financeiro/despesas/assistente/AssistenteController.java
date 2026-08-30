package com.financeiro.despesas.assistente;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/assistente")
@RequiredArgsConstructor
public class AssistenteController {

    private static final int MAX_ARQUIVOS = 5;
    private static final List<String> IMAGENS_OK =
            List.of("image/png", "image/jpeg", "image/jpg", "image/gif", "image/webp");

    private final AssistenteService assistenteService;
    private final RevisorTextoService revisorTextoService;

    @PostMapping(value = "/chat", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ChatResponse chat(
            @RequestParam String sessionId,
            @RequestParam(required = false) String mensagem,
            @RequestParam(name = "arquivos", required = false) List<MultipartFile> arquivos) {

        List<Anexo> anexos = lerAnexos(arquivos);

        if ((mensagem == null || mensagem.isBlank()) && anexos.isEmpty()) {
            throw new IllegalArgumentException("Envie uma mensagem ou pelo menos um arquivo.");
        }

        String resposta = assistenteService.conversar(sessionId, mensagem, anexos);
        return new ChatResponse(resposta);
    }

    /** "Melhorar texto": revisa ortografia/escrita de um texto curto. */
    @PostMapping("/revisar-texto")
    public RevisarTextoResponse revisarTexto(@Valid @RequestBody RevisarTextoRequest request) {
        String sugerido = revisorTextoService.revisar(request.texto(), request.contexto());
        return new RevisarTextoResponse(request.texto(), sugerido);
    }

    private List<Anexo> lerAnexos(List<MultipartFile> arquivos) {
        List<Anexo> anexos = new ArrayList<>();
        if (arquivos == null) {
            return anexos;
        }
        if (arquivos.size() > MAX_ARQUIVOS) {
            throw new IllegalArgumentException("Máximo de " + MAX_ARQUIVOS + " arquivos por mensagem.");
        }
        for (MultipartFile f : arquivos) {
            if (f == null || f.isEmpty()) {
                continue;
            }
            String contentType = f.getContentType() == null ? "" : f.getContentType().toLowerCase();
            String nome = f.getOriginalFilename() == null ? "arquivo" : f.getOriginalFilename();
            if (!tipoSuportado(contentType, nome)) {
                throw new IllegalArgumentException(
                        "Tipo não suportado: " + nome + ". Aceito: imagem (PNG/JPG/GIF/WEBP), PDF, CSV ou TXT.");
            }
            try {
                anexos.add(new Anexo(nome, contentType, f.getBytes()));
            } catch (IOException e) {
                throw new UncheckedIOException("Falha ao ler o anexo " + nome, e);
            }
        }
        return anexos;
    }

    private boolean tipoSuportado(String contentType, String nome) {
        String n = nome.toLowerCase();
        return IMAGENS_OK.contains(contentType)
                || contentType.equals("application/pdf") || n.endsWith(".pdf")
                || contentType.startsWith("text/") || n.endsWith(".csv") || n.endsWith(".txt");
    }
}
