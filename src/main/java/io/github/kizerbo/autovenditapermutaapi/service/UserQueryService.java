package io.github.kizerbo.autovenditapermutaapi.service;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;
import io.github.kizerbo.autovenditapermutaapi.dto.UserOptionDto;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;


@Service
@Transactional(readOnly = true)
public class UserQueryService {
	
	private final UserRepository userRepository;
	
	public UserQueryService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	
	// Restituisce tutti gli utenti per il filtro dell'area admin.
	@PreAuthorize("hasRole('ADMIN')")
	public List<UserOptionDto> listAllUserOptions(){
		return userRepository.findUserOptions(false, QuoteStatus.PENDING, QuoteType.WITH_TRADEIN);
	}
	
	// Restituisce gli utenti con almeno una permuta da valutare.
	@PreAuthorize("hasAnyRole('ADMIN','SEGRETARY')")
	public List<UserOptionDto> listUsersWithPendingTradeInQuotes(){
		return userRepository.findUserOptions(true, QuoteStatus.PENDING, QuoteType.WITH_TRADEIN);
	}
}
