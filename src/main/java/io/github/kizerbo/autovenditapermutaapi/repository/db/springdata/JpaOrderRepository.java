package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.kizerbo.autovenditapermutaapi.domain.Order;
import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;

public interface JpaOrderRepository extends JpaRepository<Order, Long>{
	
	List <Order> findByQuoteRequestCarConfigUserUsernameOrderByCreatedAtDesc(String username);
	
	@EntityGraph(attributePaths = {
		    "quoteRequest",
		    "quoteRequest.carConfig",
		    "quoteRequest.carConfig.car",
		    "quoteRequest.carConfig.car.carImages"
		})	Optional<Order> findByIdAndQuoteRequestCarConfigUserUsername(Long orderId, String username);
	
    @EntityGraph(attributePaths = {
            "quoteRequest",
            "quoteRequest.carConfig",
            "quoteRequest.carConfig.car"
    })
    @Query("""
            SELECT o FROM Order o
            JOIN o.quoteRequest q
            JOIN q.carConfig cfg
            JOIN cfg.car car
            WHERE (:status IS NULL OR o.statoOrdine = :status)
              AND (:userId IS NULL OR cfg.user.id = :userId)
              AND (:brand = '' OR LOWER(car.brand) = LOWER(:brand))
              AND (:pickupLocationId IS NULL OR q.pickupLocation.id = :pickupLocationId)
              AND (:search = '' OR LOCATE(
                    LOWER(:search),
                    LOWER(CONCAT(CONCAT(car.brand, ' '), car.model))
                  ) > 0)
            """)
    Page<Order> findOrdersByFilters(
            @Param("status") OrderStatus status,
            @Param("userId") Long userId,
            @Param("brand") String brand,
            @Param("pickupLocationId") Long pickupLocationId,
            @Param("search") String search,
            Pageable pageable
    );

	Long countByQuoteRequestCarConfigUserUsername(String username);
	
	boolean existsByQuoteRequest_Id(Long quoteRequestId);
}
