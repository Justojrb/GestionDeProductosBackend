package com.gestion;

import com.gestion.model.Producto;
import com.gestion.model.Usuario;
import com.gestion.repository.ProductoRepository;
import com.gestion.repository.UsuarioRepository;
import com.gestion.service.JwtService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GestionProductosTests {

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarioRepo;
    @Autowired ProductoRepository productoRepo;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwtService;

    private String tokenAdmin;

    @BeforeEach
    void setup() {
        // Crea usuario admin de prueba si no existe
        if (usuarioRepo.findByUsername("testadmin").isEmpty()) {
            Usuario u = new Usuario();
            u.setUsername("testadmin");
            u.setPassword(encoder.encode("test123"));
            u.setNombre("Test Admin");
            u.setEmail("test@test.com");
            u.setRol("ADMIN");
            usuarioRepo.save(u);
        }
        tokenAdmin = jwtService.generarToken("testadmin", "ADMIN");
    }

    // ===================== TEST LOGIN =====================

    @Test
    @Order(1)
    @DisplayName("✅ Login correcto devuelve token")
    void testLoginCorrecto() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"testadmin\",\"password\":\"test123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    @Order(2)
    @DisplayName("❌ Login incorrecto devuelve 401")
    void testLoginIncorrecto() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"testadmin\",\"password\":\"wrongpass\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(3)
    @DisplayName("❌ Acceso sin token devuelve 403")
    void testAccesoSinToken() throws Exception {
        mvc.perform(get("/api/productos"))
            .andExpect(status().isForbidden());
    }

    // ===================== TEST PRODUCTOS =====================

    @Test
    @Order(4)
    @DisplayName("✅ Crear producto")
    void testCrearProducto() throws Exception {
        mvc.perform(post("/api/productos")
                .header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Laptop\",\"precio\":999.99,\"stock\":10,\"categoria\":\"Electrónica\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.nombre").value("Laptop"));
    }

    @Test
    @Order(5)
    @DisplayName("✅ Listar productos")
    void testListarProductos() throws Exception {
        mvc.perform(get("/api/productos")
                .header("Authorization", "Bearer " + tokenAdmin))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(6)
    @DisplayName("✅ Actualizar producto")
    void testActualizarProducto() throws Exception {
        Producto p = new Producto();
        p.setNombre("Teclado");
        p.setPrecio(50.0);
        p.setStock(5);
        Producto guardado = productoRepo.save(p);

        mvc.perform(put("/api/productos/" + guardado.getId())
                .header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Teclado Mecánico\",\"precio\":75.0,\"stock\":3}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Teclado Mecánico"));
    }

    @Test
    @Order(7)
    @DisplayName("✅ Borrar producto")
    void testBorrarProducto() throws Exception {
        Producto p = new Producto();
        p.setNombre("Para borrar");
        p.setPrecio(1.0);
        Producto guardado = productoRepo.save(p);

        mvc.perform(delete("/api/productos/" + guardado.getId())
                .header("Authorization", "Bearer " + tokenAdmin))
            .andExpect(status().isNoContent());
    }

    // ===================== TEST USUARIOS =====================

    @Test
    @Order(8)
    @DisplayName("✅ Listar usuarios")
    void testListarUsuarios() throws Exception {
        mvc.perform(get("/api/usuarios")
                .header("Authorization", "Bearer " + tokenAdmin))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(9)
    @DisplayName("✅ Crear usuario")
    void testCrearUsuario() throws Exception {
        mvc.perform(post("/api/usuarios")
                .header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"nuevousuario\",\"password\":\"pass123\",\"nombre\":\"Nuevo\",\"email\":\"nuevo@test.com\",\"rol\":\"USER\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("nuevousuario"));
    }

    @Test
    @Order(10)
    @DisplayName("✅ JWT es válido")
    void testJwtValido() {
        String token = jwtService.generarToken("testUser", "USER");
        Assertions.assertTrue(jwtService.esValido(token));
        Assertions.assertEquals("testUser", jwtService.getUsername(token));
    }
}
