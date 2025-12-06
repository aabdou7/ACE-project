package org.solutions.gestion_commandes_multicanaux.service;

import org.solutions.gestion_commandes_multicanaux.model.Product;
import org.solutions.gestion_commandes_multicanaux.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    
    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }
    
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    public List<Product> getProductsByCategorie(String categorie) {
        return productRepository.findByCategorie(categorie);
    }
    
    public List<Product> getAvailableProducts() {
        return productRepository.findByStockGreaterThan(0);
    }
    
    public Product updateProduct(Long id, Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'id: " + id));
        
        product.setNom(productDetails.getNom());
        product.setDescription(productDetails.getDescription());
        product.setPrix(productDetails.getPrix());
        product.setStock(productDetails.getStock());
        product.setCategorie(productDetails.getCategorie());
        
        return productRepository.save(product);
    }
    
    public void updateStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'id: " + productId));
        
        int newStock = product.getStock() - quantity;
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock insuffisant pour le produit: " + product.getNom());
        }
        
        product.setStock(newStock);
        productRepository.save(product);
    }
    
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Produit non trouvé avec l'id: " + id);
        }
        productRepository.deleteById(id);
    }
}


