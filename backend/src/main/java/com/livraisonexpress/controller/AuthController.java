package com.livraisonexpress.controller;

import com.livraisonexpress.model.Personnel;
import com.livraisonexpress.repository.PersonnelRepository;
import com.livraisonexpress.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final PersonnelRepository personnelRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(PersonnelRepository personnelRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.personnelRepository = personnelRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Optional<Personnel> optionalPersonnel = personnelRepository.findByLogin(request.getLogin());
            if (optionalPersonnel.isPresent()) {
                Personnel personnel = optionalPersonnel.get();
                if (passwordEncoder.matches(request.getPassword(), personnel.getMotP())) {
                    String role = personnel.getPoste() != null ? personnel.getPoste().getLibelle() : "UNKNOWN";
                    String token = jwtService.generateToken(personnel.getCodepers(), role);

                    Map<String, Object> response = new HashMap<>();
                    response.put("token", token);
                    response.put("role", role);
                    response.put("userId", personnel.getCodepers());
                    response.put("nom", personnel.getNom());

                    return ResponseEntity.ok(response);
                }
            }
            Map<String, String> error = new HashMap<>();
            error.put("error", "Identifiants invalides");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Erreur interne du serveur");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    public static class LoginRequest {
        private String login;
        private String password;

        public String getLogin() { return login; }
        public void setLogin(String login) { this.login = login; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}
