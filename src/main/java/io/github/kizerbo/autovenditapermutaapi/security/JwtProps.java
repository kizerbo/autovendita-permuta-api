package io.github.kizerbo.autovenditapermutaapi.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

// record è una classe speciale introdotta in Java 14 che rappresenta un tipo di dato immutabile
// con campi final e metodi generati automaticamente come costruttore, equals,


//questa annotazione indica che i valori di questa classe saranno popolati dalle proprietà 
//con prefisso "security.jwt" nel file di configurazione (application.properties o application.yml)
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProps(
	String secret,
	String issuer,
	String header,
	String prefix,
	long expirationMinutes
){}

