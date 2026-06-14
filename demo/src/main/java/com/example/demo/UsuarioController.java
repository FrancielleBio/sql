package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioRepository repository;

    private Map<String, LocalDateTime> sessoes = new HashMap<>();

    @PostMapping("/cadastro")
    public String cadastrar(@RequestBody Usuario usuario) {
        repository.save(usuario);
        return "Usuário cadastrado com sucesso!";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest login) {

        Usuario usuario = repository.findByEmail(login.getEmail());

        if (usuario != null &&
                usuario.getSenha().equals(login.getSenha())) {

            sessoes.put(
                    usuario.getEmail(),
                    LocalDateTime.now().plusMinutes(1)
            );

            return "Login realizado! Acesso liberado por 1 minuto.";
        }

        return "Email ou senha inválidos!";
    }

    @GetMapping("/acesso")
    public String acessoGarantido(@RequestParam("email") String email) {

        LocalDateTime expiracao = sessoes.get(email);

        if (expiracao != null &&
                LocalDateTime.now().isBefore(expiracao)) {

            return "Acesso garantido!";
        }

        return "Você não fez login ou sua sessão expirou!";
    }
}