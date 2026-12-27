package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;
import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.dto.UserOptionDto;

public interface JpaUserRepository extends JpaRepository<User, Long>{
	
	//save and findById sono gia definiti in JpaRepository quindi 
	// non serve ridefinirli qui
	Optional<User> findByUsername(String username);
	Optional<User> findIdByUsername(String username);
	boolean existsByUsername(String username);
	
	
	// Recupera l'ID e lo username degli utenti tramite una DTO Projection.
	// Se onlyPendingTradeIns è false, restituisce tutti gli utenti.
	// Se è true, utilizza una sottoquery correlata con EXISTS per
	// selezionare soltanto gli utenti che possiedono almeno un preventivo
	// con lo stato e il tipo specificati nei parametri.
	// EXISTS evita di duplicare gli utenti con più preventivi validi.
	// Ordina i risultati per username ignorando maiuscole e minuscole
	// e, a parità di username, per ID.
	
	@Query("""
			
			SELECT new io.github.kizerbo.autovenditapermutaapi.dto.UserOptionDto(
			u.id,
			u.username)
			FROM User u
			WHERE (
				:onlyPendingTradeIns = false
				OR EXISTS (
					SELECT q.id
					FROM QuoteRequest q
					WHERE q.carConfig.user = u
						AND q.status = :status
						AND q.quoteType = :quoteType	
				
				)
			)
			ORDER BY LOWER(u.username), id
			
			""" )
	List<UserOptionDto> findUserOptions(
			
			@Param("onlyPendingTradeIns") Boolean onlyPendingTradeIns,
			@Param("status") QuoteStatus status,
			@Param("quoteType") QuoteType quoteType
	)
				
	
;}