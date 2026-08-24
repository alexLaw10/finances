package com.financeiro.despesas.assistente;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistente")
@RequiredArgsConstructor
public class AssistenteController {

    private final AssistenteService assistenteService;

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String resposta = assistenteService.conversar(request.sessionId(), request.mensagem());
        return new ChatResponse(resposta);
    }
}
