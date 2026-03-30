package io.github.kizerbo.autovenditapermutaapi.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;

/** Questa classe implementa l'interfaccia UserDetailsService di Spring Security,
 *  che è un componente chiave per l'autenticazione degli utenti.
 */
@Service
public class DbUserDetailsService implements UserDetailsService {
	
	private final UserRepository userRepository;
	
	public DbUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	// UserDetailsService richiede un metodo loadUserByUsername che restituisce un UserDetails dato un username
	// Questo metodo viene chiamato da Spring Security durante il processo di autenticazione
	public UserDetails loadUserByUsername(String username){
		
		User u = userRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found "));
		
		// Converte il nostro User in UserDetails di Spring Security
		return org.springframework.security.core.userdetails.User
				.withUsername(u.getUsername())
				.password(u.getPasswordHash())
				.roles(u.getRole().name()) // Ruolo fisso per semplicità
				.build();
	}
	

}
