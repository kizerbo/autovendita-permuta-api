package io.github.kizerbo.autovenditapermutaapi.config.bootstrap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import io.github.kizerbo.autovenditapermutaapi.domain.Role;
import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;
import jakarta.annotation.PostConstruct;

@Component// componente gestito da Spring, viene creato all'avvio dell'applicazione
public class AdminBootstrap {
	@Value("${app.admin1.username}") 
	private String adminUsername;
	
	@Value("${app.admin1.password}")
	private String adminPassword;

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public AdminBootstrap(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @PostConstruct // viene eseguito dopo la costruzione del bean, quindi all'avvio dell'applicazione
    public void init() {

        if (!repo.existsByUsername(adminUsername)) {

            User admin = new User();
            admin.setUsername("admin");
            admin.setPasswordHash(encoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);

            repo.save(admin);
        }
    }
}