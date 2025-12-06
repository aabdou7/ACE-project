package org.solutions.gestion_commandes_multicanaux.service;

import org.solutions.gestion_commandes_multicanaux.model.Order;
import org.solutions.gestion_commandes_multicanaux.model.OrderItem;
import org.solutions.gestion_commandes_multicanaux.model.Product;
import org.solutions.gestion_commandes_multicanaux.repository.ClientRepository;
import org.solutions.gestion_commandes_multicanaux.repository.OrderRepository;
import org.solutions.gestion_commandes_multicanaux.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    
    @Autowired
    public OrderService(OrderRepository orderRepository, 
                       ClientRepository clientRepository,
                       ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
    }
    
    public Order createOrder(Long clientId, List<OrderItemRequest> itemsRequest) {
        // Vérifier que le client existe
        var client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client non trouvé avec l'id: " + clientId));
        
        // Créer la commande
        Order order = new Order();
        order.setClient(client);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setDateCreation(LocalDateTime.now());
        
        BigDecimal total = BigDecimal.ZERO;
        
        // Ajouter les items
        for (OrderItemRequest itemRequest : itemsRequest) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé avec l'id: " + itemRequest.getProductId()));
            
            // Vérifier le stock
            if (product.getStock() < itemRequest.getQuantity()) {
                throw new IllegalArgumentException("Stock insuffisant pour le produit: " + product.getNom());
            }
            
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setPrixUnitaire(product.getPrix());
            item.calculerSousTotal();
            
            order.addItem(item);
            total = total.add(item.getSousTotal());
            
            // Mettre à jour le stock
            product.setStock(product.getStock() - itemRequest.getQuantity());
            productRepository.save(product);
        }
        
        order.setTotal(total);
        return orderRepository.save(order);
    }
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    public List<Order> getOrdersByClientId(Long clientId) {
        return orderRepository.findByClientId(clientId);
    }
    
    public BigDecimal calculerTotalCommande(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée avec l'id: " + orderId));
        return order.getTotal();
    }
    
    public Double calculerTotalParClient(Long clientId) {
        Double total = orderRepository.calculerTotalParClient(clientId);
        return total != null ? total : 0.0;
    }
    
    public Order updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée avec l'id: " + orderId));
        
        order.setStatus(newStatus);
        order.setDateModification(LocalDateTime.now());
        
        return orderRepository.save(order);
    }
    
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new IllegalArgumentException("Commande non trouvée avec l'id: " + id);
        }
        orderRepository.deleteById(id);
    }
    
    // Classe interne pour les requêtes
    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;
        
        public OrderItemRequest() {}
        
        public OrderItemRequest(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
        
        public Long getProductId() {
            return productId;
        }
        
        public void setProductId(Long productId) {
            this.productId = productId;
        }
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}


