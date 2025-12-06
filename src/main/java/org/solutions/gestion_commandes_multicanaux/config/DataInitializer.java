package org.solutions.gestion_commandes_multicanaux.config;

import org.solutions.gestion_commandes_multicanaux.model.Client;
import org.solutions.gestion_commandes_multicanaux.model.Order;
import org.solutions.gestion_commandes_multicanaux.model.Product;
import org.solutions.gestion_commandes_multicanaux.repository.ClientRepository;
import org.solutions.gestion_commandes_multicanaux.repository.OrderRepository;
import org.solutions.gestion_commandes_multicanaux.repository.ProductRepository;
import org.solutions.gestion_commandes_multicanaux.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    
    @Autowired
    public DataInitializer(ClientRepository clientRepository,
                          ProductRepository productRepository,
                          OrderRepository orderRepository,
                          OrderService orderService) {
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }
    
    @Override
    public void run(String... args) {
        // Créer des clients de test
        Client client1 = new Client();
        client1.setNom("Jean Dupont");
        client1.setEmail("jean.dupont@email.com");
        client1.setTelephone("0123456789");
        client1.setAdresse("123 Rue de la Paix, Paris");
        client1 = clientRepository.save(client1);
        
        Client client2 = new Client();
        client2.setNom("Marie Martin");
        client2.setEmail("marie.martin@email.com");
        client2.setTelephone("0987654321");
        client2.setAdresse("456 Avenue des Champs, Lyon");
        client2 = clientRepository.save(client2);
        
        // Créer des produits de test
        Product product1 = new Product();
        product1.setNom("Laptop Dell XPS");
        product1.setDescription("Ordinateur portable haut de gamme");
        product1.setPrix(new BigDecimal("1299.99"));
        product1.setStock(10);
        product1.setCategorie("Informatique");
        product1 = productRepository.save(product1);
        
        Product product2 = new Product();
        product2.setNom("Souris Logitech");
        product2.setDescription("Souris sans fil ergonomique");
        product2.setPrix(new BigDecimal("29.99"));
        product2.setStock(50);
        product2.setCategorie("Informatique");
        product2 = productRepository.save(product2);
        
        Product product3 = new Product();
        product3.setNom("Clavier mécanique");
        product3.setDescription("Clavier mécanique RGB");
        product3.setPrix(new BigDecimal("89.99"));
        product3.setStock(30);
        product3.setCategorie("Informatique");
        product3 = productRepository.save(product3);
        
        // Créer des commandes de test
        OrderService.OrderItemRequest item1 = new OrderService.OrderItemRequest(product1.getId(), 1);
        OrderService.OrderItemRequest item2 = new OrderService.OrderItemRequest(product2.getId(), 2);
        orderService.createOrder(client1.getId(), Arrays.asList(item1, item2));
        
        OrderService.OrderItemRequest item3 = new OrderService.OrderItemRequest(product3.getId(), 1);
        orderService.createOrder(client2.getId(), Arrays.asList(item3));
        
        System.out.println("=== Données initiales créées ===");
        System.out.println("Clients: " + clientRepository.count());
        System.out.println("Produits: " + productRepository.count());
        System.out.println("Commandes: " + orderRepository.count());
    }
}






