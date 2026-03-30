package io.github.kizerbo.autovenditapermutaapi.security;

import java.io.IOException;
import java.util.Collections;
import java.util.List;


import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.exceptions.JWTVerificationException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;



// Filtro di autenticazione JWT che viene eseguito una volta per ogni richiesta HTTP
// Estende OncePerRequestFilter per garantire che venga eseguito solo una volta per richiesta
// Il filtro estrae il token JWT dall'header Authorization, lo verifica e, se valido,
// imposta l'autenticazione nel contesto di sicurezza di Spring
// e gli serve un'istanza di JwtService per verificare i token JWT. Viene istanziato manualmente


public class JwtAuthFilter extends OncePerRequestFilter {
	
	// non serve @Bean perché viene istanziato manualmente.
	//e perche è final deve essere inizializzato nel costruttore
	private final JwtService jwtService;
	
	public JwtAuthFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}
	
	// metodo che viene eseguito una volta per ogni richiesta HTTP
	// protected perché è un metodo che viene chiamato da Spring Security, non da altre classi del nostro progetto
	// se non fosse protected, non potrebbe essere sovrascritto da questa classe e non funzionerebbe come filtro di autenticazione JWT
	// solo le sottoclassi di OncePerRequestFilter possono sovrascrivere questo metodo per implementare la logica di filtraggio personalizzata
	// nella classe padre OncePerRequestFilter, doFilterInternal è un metodo astratto che deve essere implementato dalle sottoclassi per definire la logica di filtraggio specifica per ogni richiesta HTTP
	
	//abstract → la sotto classe deve implementarlo
	//protected → solo la sotto classe (o altre sottoclassi) possono usarlo
	// Quando sovrascrivi un metodo non puoi ridurre la visibilita(esempio da protected a private) 
	// ma puoi aumentarla (da protected a public)
	
	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain chain
	)
	throws ServletException, IOException {
		
		// prendi l'header dalla richiesta HTTP con il nome specificato in jwtService.headerName() (esempio "Authorization")
		String headerValue = request.getHeader(jwtService.headerName());
		
		//prefixWithSpace()) perche c'è uno spazio dopo il Bearer
		//esempio: Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
		if(headerValue == null || !headerValue.startsWith(jwtService.prefixWithSpace())) {
			
			// se l'header non è presente o non inizia con il prefisso corretto,
			// continua la catena di filtri senza fare nulla
			chain.doFilter(request, response);
			return;// fa uscire dal metodo non dalla classe
		}
		
		// se l'header è presente e inizia con il prefisso corretto, estrai il token JWT rimuovendo il prefisso e gli spazi
		String token = headerValue.substring(jwtService.prefixWithSpace().length()).trim();
		
		try {
			
			var decoded = jwtService.verify(token);
			String username = decoded.getSubject();	
			
			List<String> roles = decoded.getClaim("roles").asList(String.class);
			if(roles == null) {
				roles = Collections.emptyList();
			}
			
			List<GrantedAuthority> authorities = roles.stream()
					.map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role))
					.toList();
			
			
			//Creo Authentication (qui senza ruoli; se li voglio,li prendo 
			//dai claims con getClaim dal token.ovviamenete devo averli 
			//messi dentro in fase di creazione del token passato nei 
			//parametri della createToken)
			var auth = new UsernamePasswordAuthenticationToken(
					username,
					null,//password non serve perché già autenticato
					
					authorities
			);
			
			// Imposta l'Authentication nel contesto di sicurezza di Spring
			// Serve a dire a Spring Security: “questo utente è autenticato”.
			// Da quel momento in poi, tutto il resto dell’app lo sa.
			
			SecurityContextHolder.getContext().setAuthentication(auth);
			
			chain.doFilter(request, response);// continua la catena di filtri
			
			} catch (JWTVerificationException ex) {
				// Token non valido/scaduto -> 401
	            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	            response.setContentType("application/json");
	            response.getWriter().write("{\"error\":\"Invalid or expired token\"}");
			}
	}
}
