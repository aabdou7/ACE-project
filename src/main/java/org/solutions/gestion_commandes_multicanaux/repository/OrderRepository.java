package org.solutions.gestion_commandes_multicanaux.repository;

import org.solutions.gestion_commandes_multicanaux.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RepositoryRestResource(collectionResourceRel = "orders", path = "orders")
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByClientId(Long clientId);
    
    List<Order> findByStatus(Order.OrderStatus status);
    
    @Query("SELECT SUM(o.total) FROM Order o WHERE o.client.id = :clientId")
    Double calculerTotalParClient(@Param("clientId") Long clientId);
}


