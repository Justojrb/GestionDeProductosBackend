package com.gestion.controller;

import com.gestion.model.Usuario;
import com.gestion.repository.UsuarioRepository;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    // GET /api/usuarios - listar todos
    @GetMapping
    public List<Usuario> listar() {
        return repo.findAll();
    }

    // GET /api/usuarios/{id} - obtener uno
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtener(@PathVariable Long id) {
        return repo.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/usuarios - crear
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Usuario usuario) {
        if (repo.findByUsername(usuario.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El username ya existe"));
        }
        usuario.setPassword(encoder.encode(usuario.getPassword()));
        return ResponseEntity.ok(repo.save(usuario));
    }

    // PUT /api/usuarios/{id} - actualizar
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Usuario datos) {
        return repo.findById(id).map(u -> {
            u.setNombre(datos.getNombre());
            u.setEmail(datos.getEmail());
            u.setRol(datos.getRol());
            // Solo actualiza password si se envía uno nuevo
            if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
                u.setPassword(encoder.encode(datos.getPassword()));
            }
            return ResponseEntity.ok(repo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/usuarios/{id} - borrar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
