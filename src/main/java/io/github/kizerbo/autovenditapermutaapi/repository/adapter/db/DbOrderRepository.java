package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.Order;
import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;
import io.github.kizerbo.autovenditapermutaapi.repository.db.springdata.JpaOrderRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OrderRepository;

@Repository
public class DbOrderRepository implements OrderRepository{
	
	
	private final JpaOrderRepository jpa;

	public DbOrderRepository(JpaOrderRepository jpa) {
		this.jpa = jpa;
	}

	@Override
	public Order save(Order order) {
		return jpa.save(order);
	}

	@Override
	public List<Order> findAllForBackoffice() {
		return jpa.findAll();
	}

    @Override
    public Page<Order> findOrdersByFilters(
            OrderStatus status,
            Long userId,
            String brand,
            Long pickupLocationId,
            String search,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(
                page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );

        return jpa.findOrdersByFilters(
                status, userId, brand, pickupLocationId, search, pageable
        );
    }

	@Override
	public Optional<Order> findById(Long orderId) {
		return jpa.findById(orderId);
	}

	@Override
	public List<Order> findAllByUsername(String username) {
		return jpa.findByQuoteRequestCarConfigUserUsernameOrderByCreatedAtDesc(username);
	}

	@Override
	public Optional<Order> findDetailsByIdAndUsername(Long oderId, String username) {
		return jpa.findByIdAndQuoteRequestCarConfigUserUsername(oderId, username);
	}
	
	@Override
	public Long countByUsername(String username) {
		return jpa.countByQuoteRequestCarConfigUserUsername(username);
	}

	@Override
	public boolean existsByQuoteRequest_Id(Long quoteRequestId) {
		return jpa.existsByQuoteRequest_Id(quoteRequestId);
	}
	
	
}
