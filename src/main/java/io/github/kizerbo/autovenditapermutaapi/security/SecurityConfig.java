package io.github.kizerbo.autovenditapermutaapi.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableConfigurationProperties(JwtProps.class)// Registra JwtProps come Bean e lo popola da application.yml
@EnableMethodSecurity // abilita le annotazioni di sicurezza a livello di metodo come @PreAuthorize
public class SecurityConfig {

    @Bean
    // crea un'istanza di JwtAuthFilter come Bean perché non ha l'annotazione @Service
    JwtAuthFilter jwtAuthFilter(JwtService jwtService) {
    	return new JwtAuthFilter(jwtService);
	}
    
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter)throws Exception {
		
		http
			// Abilita il supporto CORS in Spring Security.
			// La lambda è volutamente vuota perché non configuriamo le regole qui.
			// Spring cerca automaticamente il bean CorsConfigurationSource()
			// e utilizza quella configurazione per aggiungere gli header CORS
			// (es. Access-Control-Allow-Origin) alle risposte HTTP.
			.cors(cors -> {})
			// perché uso JWT e non cookie
			.csrf(csrf -> csrf.disable()) // perché uso JWT e non cookie
			
			// aggiungo il filtro per l'autenticazione JWT prima del filtro di autenticazione standard
			// perché uso JWT
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) 
			
			//configuro le autorizzazioni per le rotte HTTP
			.authorizeHttpRequests(auth -> auth
					//permetti l'accesso senza autenticazione a queste rotte
					.requestMatchers("/authenticationctr/**").permitAll()
					//
					.requestMatchers("/api/cars/**").permitAll()   // pubblico
					.requestMatchers("/api/configurations/**").permitAll() // pubblico
					// tutto il resto richiede token valido
					.anyRequest().authenticated() //tutte le altre rotte richiedono autenticazione
					
		     )

			// IMPORTANT: JWT filter deve stare prima del filtro standard username/password
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

			return http.build();
			
	}
    
    @Bean
    // fornisce l'AuthenticationManager necessario per l'autenticazione,va iniettata dove?
    // viene usata in Authenservice al momento dell'autenticazione nel metodo .authenticate(...)
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
      return config.getAuthenticationManager();
    }
    
    
    @Bean
    // fornisce un PasswordEncoder per l'hashing delle password,
    // viene usato in AuthService .login dentro il metodo .authenticate() per decodificare
    //il pswd, e anche in AuthService .register per codificare il pswd
    PasswordEncoder passwordEncoder() {
      return new BCryptPasswordEncoder();
    }
    
    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Frontend React
        configuration.setAllowedOrigins(
                List.of("http://localhost:5173"));

        // Metodi HTTP consentiti
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Header consentiti
        configuration.setAllowedHeaders(
                List.of("*"));

        // Consente l'header Authorization (JWT) e gli eventuali cookie
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
    
}


