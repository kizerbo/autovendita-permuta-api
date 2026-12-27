package io.github.kizerbo.autovenditapermutaapi.service;

import org.springframework.stereotype.Service;

import io.github.kizerbo.autovenditapermutaapi.dto.AccountStatsDto;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarConfigRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OrderRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.QuoteRequestRepository;

@Service
public class AccountService {
	
    private final CarConfigRepository carConfigRepository;
    private final QuoteRequestRepository quoteRepository;
    private final OrderRepository orderRepository;


    public AccountService(
            CarConfigRepository carConfigRepository,
            QuoteRequestRepository quoteRepository,
            OrderRepository orderRepository) {

        this.carConfigRepository = carConfigRepository;
        this.quoteRepository = quoteRepository;
        this.orderRepository = orderRepository;
    }

	
	public AccountStatsDto getStats(String username) {

	    long configurationsCount =
	        carConfigRepository.countByUsername(username);

	    long quotesCount =
	        quoteRepository.countByUsername(username);

	    long ordersCount =
	        orderRepository.countByUsername(username);

	    return new AccountStatsDto(
	        configurationsCount,
	        quotesCount,
	        ordersCount
	    );
	}

}
