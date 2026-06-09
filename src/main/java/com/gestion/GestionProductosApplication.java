package com.gestion;

import com.gestion.model.Usuario;
import com.gestion.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class GestionProductosApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionProductosApplication.class, args);
    }

    // Crea un usuario admin por defecto al arrancar
    @Bean
    CommandLineRunner initData(UsuarioRepository usuarioRepo, PasswordEncoder encoder) {
        return args -> {
            if (usuarioRepo.findByUsername("admin").isEmpty()) {
                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setNombre("Administrador");
                admin.setEmail("admin@gestion.com");
                admin.setRol("ADMIN");
                usuarioRepo.save(admin);
                System.out.println("✅ Usuario admin creado: admin / admin123");
            }
        };
    }
}
