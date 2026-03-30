package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.kizerbo.autovenditapermutaapi.service.AuthService;

@RestController
@RequestMapping("/authenticationctr")
public class AuthenticationController {

  private final AuthService authService;

  public AuthenticationController(AuthService authService) {
    this.authService = authService;
  }

  public record RegisterInput(String username, String password) {}
  public record registerAdminSegrInput(String username, String password, String role) {}
  public record LoginInput(String username, String password) {}
  public record LoginOutput(String token) {}

  // endpoint per registrare un nuovo utente
  
  @PostMapping("/registerUtente")
  public ResponseEntity<?> register(@RequestBody RegisterInput body) {
	   authService.registerUtente(body.username(), body.password());
	   return ResponseEntity.ok(Map.of("status", "registered"));
  }
  
  // endpoint per registrare un nuovo admin o segreteria
  
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping("/registerAdminOsegreteria")
  public ResponseEntity<?> registerAdminOsegreteria(@RequestBody registerAdminSegrInput body) {
	  authService.registerAdminOsegreteria(body.username(), body.password(), body.role);
	  return ResponseEntity.ok(Map.of("status", "registered"));
	  
  }

  // endpoint per il login
  
  @PostMapping("/login")
  public ResponseEntity<LoginOutput> login(@RequestBody LoginInput body) {
	  String token = authService.login(body.username(), body.password());
	  return ResponseEntity.ok(new LoginOutput(token));
  }
  
  
  
}

