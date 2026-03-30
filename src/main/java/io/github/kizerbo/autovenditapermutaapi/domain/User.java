package io.github.kizerbo.autovenditapermutaapi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {
	
	//L’id viene generato dal database (id BIGINT AUTO_INCREMENT PRIMARY KEY)
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	//Lo username deve essere unico e non nullo
	@Column(unique = true, nullable = false)
	private String username;
	
	
	@Column(nullable = false)
    private String passwordHash;
	
	@Enumerated(EnumType.STRING)//salva l'enum come stringa nel database
    @Column(nullable = false)
    private Role role;
	
	
	public String getPasswordHash() {return passwordHash;}
	public void setPasswordHash(String passwordHash) {this.passwordHash = passwordHash;}
	
	public Role getRole() {return role;}
	public void setRole(Role role) {this.role = role;}
	
	public Long getId() {return id;}
	public void setId(Long id) {this.id = id;}

	public String getUsername() {return username;}
	public void setUsername(String username) {this.username = username;}

	
}
