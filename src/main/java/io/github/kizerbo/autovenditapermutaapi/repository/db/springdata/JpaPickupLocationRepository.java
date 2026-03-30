package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.kizerbo.autovenditapermutaapi.domain.PickupLocation;


// This interface extends JpaRepository to provide CRUD operations for PickupLocation entities.
//è vuoto perche non ci sono query personalizzate da definire, ma estende JpaRepository per ereditare 
//i metodi di base come findById, findAll, save, delete, etc.


public interface JpaPickupLocationRepository extends JpaRepository<PickupLocation, Long> {}
