package dev.vincentduget.platformeassistanceassurantielleback.auth.service;

import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.AuthResponse;
import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.LoginRequest;
import dev.vincentduget.platformeassistanceassurantielleback.auth.dto.RegisterRequest;
import dev.vincentduget.platformeassistanceassurantielleback.user.entity.Role;
import dev.vincentduget.platformeassistanceassurantielleback.user.entity.User;
import dev.vincentduget.platformeassistanceassurantielleback.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Logique métier d'authentification : inscription et connexion.
 * Retourne un token JWT dans les deux cas.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Cet email est déjà utilisé.");
        }
        User user = new User(
                request.email(),
                passwordEncoder.encode(request.password()),
                Role.USER
        );
        userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user.getEmail()));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        return new AuthResponse(jwtService.generateToken(request.email()));
    }
}
