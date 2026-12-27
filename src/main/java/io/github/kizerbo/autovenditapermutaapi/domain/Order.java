package io.github.kizerbo.autovenditapermutaapi.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table( name = "orders" )
public class Order {
	
	@Id
	@GeneratedValue( strategy = GenerationType.IDENTITY)
	private Long id;
	
	
	@OneToOne(fetch =  FetchType.LAZY, optional = false )
	@JoinColumn(name ="quoteRequest_id", nullable = false, unique = true)
	private QuoteRequest quoteRequest;
	
	private BigDecimal saldoRimanente;
	private BigDecimal accontoPagato; // acconto pagato dall'utente
	private LocalDateTime createdAt= LocalDateTime.now(); 
	private LocalDateTime dataConsegna; 
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OrderStatus statoOrdine;
	
	
	
	public LocalDateTime getCreatedAt() {return createdAt;}
	
	public Long getId() {return id;}

	public QuoteRequest getQuoteRequest() {return quoteRequest;}
	public void setQuoteRequest(QuoteRequest quoteRequest) {this.quoteRequest = quoteRequest;}
	
	public BigDecimal getAccontoPagato() {return accontoPagato;}
	public void setAccontoPagato(BigDecimal accontoPagato) {this.accontoPagato = accontoPagato;}
	
	public LocalDateTime getDataConsegna() {return dataConsegna;}
	public void setDataConsegna(LocalDateTime dataConsegna) {this.dataConsegna = dataConsegna;}
	
	public OrderStatus getStatoOrdine() {return statoOrdine;}
	public void setStatoOrdine(OrderStatus statoOrdine) {this.statoOrdine = statoOrdine;} 	

	public BigDecimal getSaldoRimanente() { return saldoRimanente; }
	public void setSaldoRimanente(BigDecimal saldoRimanente) { this.saldoRimanente = saldoRimanente; }
	
	
	
}
