package com.financeiro.despesas.web;

import com.financeiro.despesas.domain.Usuario;
import com.financeiro.despesas.repository.UsuarioRepository;
import com.financeiro.despesas.security.CredenciaisInvalidasException;
import com.financeiro.despesas.security.CurrentUserService;
import com.financeiro.despesas.security.EmailJaCadastradoException;
import com.financeiro.despesas.security.JwtAuthFilter;
import com.financeiro.despesas.security.JwtService;
import com.financeiro.despesas.web.dto.LoginRequest;
import com.financeiro.despesas.web.dto.RegistrarRequest;
import com.financeiro.despesas.web.dto.UsuarioResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    @Value("${app.jwt.validade-dias:30}")
    private long validadeDias;

    @PostMapping("/registrar")
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody RegistrarRequest request, HttpServletResponse response) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException(request.email());
        }

        Usuario usuario = Usuario.builder()
                .nome(request.nome())
                .email(request.email())
                .senhaHash(passwordEncoder.encode(request.senha()))
                .build();
        usuario = usuarioRepository.save(usuario);

        emitirCookie(usuario, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.from(usuario));
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .filter(u -> passwordEncoder.matches(request.senha(), u.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);

        emitirCookie(usuario, response);
        return UsuarioResponse.from(usuario);
    }

    @PostMapping("/logout")
    public void logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(JwtAuthFilter.NOME_COOKIE, "")
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    @GetMapping("/me")
    public UsuarioResponse me() {
        Usuario usuario = usuarioRepository.findById(currentUserService.obterUsuarioId())
                .orElseThrow(CredenciaisInvalidasException::new);
        return UsuarioResponse.from(usuario);
    }

    private void emitirCookie(Usuario usuario, HttpServletResponse response) {
        String token = jwtService.gerarToken(usuario);
        ResponseCookie cookie = ResponseCookie.from(JwtAuthFilter.NOME_COOKIE, token)
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(validadeDias))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
