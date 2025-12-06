package org.solutions.gestion_commandes_multicanaux.repository;

import org.solutions.gestion_commandes_multicanaux.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RepositoryRestResource(collectionResourceRel = "products", path = "products")
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    List<Product> findByCategorie(String categorie);
    
    List<Product> findByStockGreaterThan(Integer stock);
}


