package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.List;
import java.util.Optional;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;
import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.dto.UserOptionDto;

public interface UserRepository {
	Optional<User> findIdByUsername(String username);
    Optional<User> findByUsername(String username);
    User save(User user);
    boolean existsByUsername(String username);
    List<User> findAll();
    
    List<UserOptionDto> findUserOptions(Boolean onlyPendingTradeIns, QuoteStatus status, QuoteType quoteType );
}