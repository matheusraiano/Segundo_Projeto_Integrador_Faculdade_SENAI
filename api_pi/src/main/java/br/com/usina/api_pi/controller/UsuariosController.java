package br.com.usina.api_pi.controller;

import br.com.usina.api_pi.model.Usuarios;
import br.com.usina.api_pi.repository.UsuariosRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usuarios")
public class UsuariosController {

    private final UsuariosRepository repository;
    private final BCryptPasswordEncoder encoder;

    public UsuariosController(UsuariosRepository repository, BCryptPasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    // Login: o front chama POST /usuarios/login com { email, senha }
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String email = body.get("email") == null ? "" : body.get("email").trim();
        String senha = body.get("senha") == null ? "" : body.get("senha");

        Usuarios usuario = autenticar(email, senha);

        if (usuario == null) {
            Map<String, Object> resposta = new LinkedHashMap<>();
            resposta.put("success", false);
            resposta.put("message", "Email ou senha inválidos");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resposta);
        }

        // Nunca devolve a senha para o front
        Map<String, Object> usuarioResposta = new LinkedHashMap<>();
        usuarioResposta.put("id", usuario.getId());
        usuarioResposta.put("nome", usuario.getNome());
        usuarioResposta.put("email", usuario.getEmail());
        usuarioResposta.put("tipo", usuario.getTipo());

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("success", true);
        resposta.put("usuario", usuarioResposta);
        return ResponseEntity.ok(resposta);
    }

    /**
     * Autentica comparando o hash BCrypt. Usuários criados antes do hash
     * (senha em texto plano no banco) entram pelo caminho legado e são
     * migrados para hash na hora do login.
     */
    private Usuarios autenticar(String email, String senha) {
        if (email.isEmpty() || senha.isEmpty()) {
            return null;
        }

        // 1) Busca só pelo e-mail e valida o hash
        Usuarios usuario = repository.findFirstByEmailIgnoreCase(email).orElse(null);
        if (usuario != null && usuario.getSenha() != null) {
            if (usuario.getSenha().startsWith("$2")) {
                // Já é hash BCrypt
                if (encoder.matches(senha, usuario.getSenha())) {
                    completarTipo(usuario);
                    return usuario;
                }
                return null;
            }

            // 2) Legado: senha em texto plano — compara e migra para hash
            if (usuario.getSenha().equals(senha)) {
                usuario.setSenha(encoder.encode(senha));
                completarTipo(usuario);
                return repository.save(usuario);
            }
        }

        return null;
    }

    /** Garante o tipo preenchido (coluna nova pode estar vazia) */
    private void completarTipo(Usuarios usuario) {
        if (usuario.getTipo() == null || usuario.getTipo().isBlank()) {
            usuario.setTipo(
                usuario.getEmail().toLowerCase().startsWith("admin") ? "admin" : "operador"
            );
            repository.save(usuario);
        }
    }

    @GetMapping
    public List<Usuarios> listar() {
        return repository.findAll(); // senha nunca sai (WRITE_ONLY na entidade)
    }

    @PostMapping
    public ResponseEntity<Usuarios> criar(@RequestBody Usuarios usuario) {
        // Hash da senha antes de salvar
        usuario.setSenha(encoder.encode(usuario.getSenha()));
        if (usuario.getTipo() == null || usuario.getTipo().isBlank()) {
            usuario.setTipo("operador");
        }

        Usuarios salvo = repository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuarios> atualizar(
            @PathVariable Long id,
            @RequestBody Usuarios usuario) {

        return repository.findById(id)
                .map(existente -> {
                    existente.setNome(usuario.getNome());
                    existente.setEmail(usuario.getEmail());
                    // Se mandou senha nova, aplica hash; senão mantém a atual
                    if (usuario.getSenha() != null && !usuario.getSenha().isBlank()) {
                        existente.setSenha(encoder.encode(usuario.getSenha()));
                    }
                    if (usuario.getTipo() != null && !usuario.getTipo().isBlank()) {
                        existente.setTipo(usuario.getTipo());
                    }

                    Usuarios atualizado = repository.save(existente);
                    return ResponseEntity.ok(atualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Troca de senha (o admin usa no gerenciamento de usuários)
    // PUT /usuarios/{id}/senha com { "senha": "novaSenha" }
    @PutMapping("/{id}/senha")
    public ResponseEntity<Map<String, Object>> trocarSenha(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String senha = body.get("senha");
        if (senha == null || senha.trim().length() < 6) {
            Map<String, Object> erro = new LinkedHashMap<>();
            erro.put("success", false);
            erro.put("message", "A senha deve ter pelo menos 6 caracteres");
            return ResponseEntity.badRequest().body(erro);
        }

        return repository.findById(id)
                .map(usuario -> {
                    usuario.setSenha(encoder.encode(senha.trim()));
                    repository.save(usuario);

                    Map<String, Object> resposta = new LinkedHashMap<>();
                    resposta.put("success", true);
                    resposta.put("message", "Senha atualizada");
                    return ResponseEntity.ok(resposta);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuarios> buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
