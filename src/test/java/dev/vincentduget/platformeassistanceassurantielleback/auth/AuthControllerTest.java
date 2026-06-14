package dev.vincentduget.platformeassistanceassurantielleback.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.vincentduget.platformeassistanceassurantielleback.auth.controller.AuthController;
import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.AuthResponse;
import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.LoginRequest;
import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.RegisterRequest;
import dev.vincentduget.platformeassistanceassurantielleback.auth.service.AuthService;
import dev.vincentduget.platformeassistanceassurantielleback.auth.service.JwtService;
import dev.vincentduget.platformeassistanceassurantielleback.config.ApplicationConfig;
import dev.vincentduget.platformeassistanceassurantielleback.config.SecurityConfig;
import dev.vincentduget.platformeassistanceassurantielleback.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests du contrôleur d'authentification.
 * On importe notre SecurityConfig (CSRF désactivé, /auth/** public) plutôt
 * que d'exclure l'auto-configuration, ce qui évite les 403 liés au CSRF.
 * Toutes les dépendances de SecurityConfig et JwtAuthFilter sont mockées.
 */
@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, ApplicationConfig.class})
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    AuthService authService;

    @MockitoBean
    JwtService jwtService;

    // UserService implémente UserDetailsService — requis par ApplicationConfig et JwtAuthFilter
    @MockitoBean
    UserService userService;

    @Test
    void register_retourneCreatedEtToken() throws Exception {
        RegisterRequest request = new RegisterRequest("alice@example.com", "motdepasse8");
        when(authService.register(any())).thenReturn(new AuthResponse("jwt-token-test"));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token-test"));
    }

    @Test
    void login_retourneOkEtToken() throws Exception {
        LoginRequest request = new LoginRequest("alice@example.com", "motdepasse8");
        when(authService.login(any())).thenReturn(new AuthResponse("jwt-token-test"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-test"));
    }

    @Test
    void register_emailInvalide_retourne400() throws Exception {
        RegisterRequest request = new RegisterRequest("pas-un-email", "motdepasse8");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
