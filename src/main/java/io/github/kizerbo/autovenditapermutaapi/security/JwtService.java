package io.github.kizerbo.autovenditapermutaapi.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;



@Service
// servizio per la creazione e verifica di token JWT
public class JwtService {
	
	//final perché iniettato tramite costruttore e non deve cambiare
	private final JwtProps props;
	//Algorithm viene dalla libreria Auth0 (java-jwt), non da Spring
	private final Algorithm algorithm;
	
	public JwtService(JwtProps props) {
		this.props = props;
		this.algorithm = Algorithm.HMAC256(props.secret());
	}
	
	// crea un token JWT con subject e claims
	//in claims c'è object perché può contenere vari tipi di dati
	public String createToken(String subject, Map<String, Object> claims) {
		
		Instant now = Instant.now();
		// calcola la data di scadenza del token
		Instant expirationAt = now.plus(props.expirationMinutes(), ChronoUnit.MINUTES);
		
		//Con var io non scrivo il tipo, ma il compilatore lo conosce comunque.
		//builder è un oggetto che mi permette di costruire il token JWT passo dopo passo, 
		//aggiungendo le informazioni necessarie come issuer, subject, issuedAt, expiresAt e claims.
		var builder = JWT.create()
				.withIssuer(props.issuer())
				.withSubject(subject)
				.withIssuedAt(now)
				.withExpiresAt(expirationAt);
		
		// aggiunge i claims al token
		
		/**queste condizioni servono per gestire i diversi tipi di dati che possono essere presenti
		* nei claims (String, Integer, Long, Boolean, List<String>),
		* e per assicurarsi che vengano aggiunti correttamente al token JWT utilizzando i metodi 
		* appropriati del builder.
		* se passiamo direttamente un oggetto di tipo Object al metodo withClaim, potrebbe non 
		* essere gestito correttamente e potrebbe causare errori durante la creazione del token JWT.
		*/
		if(claims != null) {
			claims.forEach((k, v) -> {
			    if (v instanceof String s) {
			        builder.withClaim(k, s);
			    } else if (v instanceof Integer i) {
			        builder.withClaim(k, i);
			    } else if (v instanceof Long l) {
			        builder.withClaim(k, l);
			    } else if (v instanceof Boolean b) {
			        builder.withClaim(k, b);
			    } else if (v instanceof List<?> list) {
			        List<String> stringList = list.stream()
			            .map(String::valueOf)
			            .toList();
			        builder.withClaim(k, stringList);
			    } else {
			        throw new IllegalArgumentException("Unsupported claim type: " + k);
			    }
			});
		}
		
		return builder.sign(algorithm);
	
	}
	
	//verifica il token JWT e restituisce il DecodedJWT
	public DecodedJWT verify(String token) {
		
		// JWT.require(algorithm) crea un oggetto JWTVerifier che utilizza l'algoritmo 
		// specificato per verificare la firma del token.
		return JWT.require(algorithm)
				.withIssuer(props.issuer())
				.build()
				.verify(token);	
	}
	
	public String headerName() {
        return props.header();
    }

    public String prefixWithSpace() {
        // es: "Bearer " (spazio incluso)
        return props.prefix() + " ";
    }
	
}

