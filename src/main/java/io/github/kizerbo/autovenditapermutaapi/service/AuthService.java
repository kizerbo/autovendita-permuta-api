package io.github.kizerbo.autovenditapermutaapi.service;

import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import io.github.kizerbo.autovenditapermutaapi.domain.Role;
import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;
import io.github.kizerbo.autovenditapermutaapi.security.JwtService;


@Service
public class AuthService {

		private final UserRepository userRepository;
		
		// PasswordEncoder è un componente di Spring Security che fornisce metodi per codificare e verificare le password
		private final PasswordEncoder passwordEncoder;
		
		// AuthenticationManager è un componente di Spring Security che gestisce il processo di autenticazione
		private final AuthenticationManager authManager;
		private final JwtService jwtService;
		
		
		public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
				AuthenticationManager authManager, JwtService jwtService) {
			this.userRepository = userRepository;
			this.passwordEncoder = passwordEncoder;
			this.authManager = authManager;
			this.jwtService = jwtService;
			
		}
		
		// Metodo per registrare un nuovo utente
		public void registerUtente(String username,String password) {
		    
			if(userRepository.existsByUsername(username)) {
				throw new IllegalArgumentException("Username already exists");
			}
			
			User u = new User();
			
			u.setUsername(username);
			u.setPasswordHash(passwordEncoder.encode(password));
			u.setRole(Role.USER); // Ruolo fisso per semplicità
			
			userRepository.save(u);
			
			
		}
		
		
		// Metodo per registrare un nuovo admin o segretario, con ruolo specificato
		// Solo gli admin possono registrare altri admin o segretari
		
		@PreAuthorize("hasRole('ADMIN')") 
		public void registerAdminOsegreteria(String username, String password, String role) {
			
			//name() restituisce il nome della costante enum come stringa, ad esempio "ADMIN" o "SEGRETARY"
			if(role == null || (!role.equalsIgnoreCase(Role.ADMIN.name()) && !role.equalsIgnoreCase(Role.SEGRETARY.name()))) {
				throw new IllegalArgumentException("Role must be ADMIN or SEGRETARY");
			}
		    
			if(userRepository.existsByUsername(username)) {
				throw new IllegalArgumentException("Username already exists");
			}
			
			User u = new User();
			
			u.setUsername(username);
			u.setPasswordHash(passwordEncoder.encode(password));
			u.setRole(Role.valueOf(role.toUpperCase())); // Converte la stringa in un valore enum	
			
			userRepository.save(u);
		}
		
		
		public String login(String username, String password) {
			
			/**
			* Qui Spring fa: DB (UserDetailsService) + BCrypt (PasswordEncoder)
			* Effettua l'autenticazione
			* Se le credenziali sono errate, viene lanciata un'eccezione
			* Altrimenti, viene restituito un oggetto Authentication
			* che contiene i dettagli dell'utente autenticato cioè
			* username, ruoli, ecc.
			*
			*/
			Authentication auth = authManager.authenticate(
					new UsernamePasswordAuthenticationToken(username, password)
					);
			
			/** 
			* Estrae i ruoli dell'utente autenticato,
			* auth.getAuthorities() restituisce una collezione di oggetti GrantedAuthority che 
			* rappresentano i ruoli dell'utente,e poi estrare i nomi di ruoli 
			* dall'oggetto GrantedAuthority con un suo metodo getAuthority() 
			* che restituisce il nome del ruolo come stringa
			*
			*/
			List <String> roles = auth.getAuthorities()
					.stream()
					.map(GrantedAuthority::getAuthority)
					.toList();
			
			
			// Genera un token JWT per l'utente autenticato
			return jwtService.createToken(auth.getName(), Map.of("roles", roles));	
					
			
		}
			
}

		
