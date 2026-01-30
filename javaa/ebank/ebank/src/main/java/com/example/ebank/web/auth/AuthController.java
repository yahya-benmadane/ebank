package com.example.ebank.web.auth;

import com.example.ebank.dto.AuthResponse;
import com.example.ebank.dto.LoginRequest;
import com.example.ebank.entities.AppUser;
import com.example.ebank.repositories.AppUserRepository;
import com.example.ebank.security.JwtService;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4200"})
public class AuthController {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(AppUserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<AppUser> optionalUser = userRepository.findByLogin(request.getLogin());
        AppUser user = optionalUser.orElse(null);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Login ou mot de passe erronés");
        }

        String token = jwtService.generateToken(user);

        AuthResponse response =
                new AuthResponse(token, user.getRole(), user.getLogin(), user.isMustChangePassword());
        return ResponseEntity.ok(response);
    }

    // 🔥 UC changement de mot de passe
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request,
                                            Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Session invalide, veuillez vous authentifier");
        }

        String login = authentication.getName();

        AppUser user = userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Ancien mot de passe incorrect");
        }

        if (request.getNewPassword() == null || request.getNewPassword().length() < 4) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Le nouveau mot de passe doit contenir au moins 4 caractères");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);

        return ResponseEntity.ok("Mot de passe mis à jour avec succès");
    }
}
