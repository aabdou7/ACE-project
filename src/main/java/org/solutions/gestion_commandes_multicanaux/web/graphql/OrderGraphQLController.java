package org.solutions.gestion_commandes_multicanaux.web.graphql;

import org.solutions.gestion_commandes_multicanaux.model.Client;
import org.solutions.gestion_commandes_multicanaux.model.Order;
import org.solutions.gestion_commandes_multicanaux.model.Product;
import org.solutions.gestion_commandes_multicanaux.service.ClientService;
import org.solutions.gestion_commandes_multicanaux.service.OrderService;
import org.solutions.gestion_commandes_multicanaux.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class OrderGraphQLController {
    
    private final OrderService orderService;
    private final ClientService clientService;
    private final ProductService productService;
    
    @Autowired
    public OrderGraphQLController(OrderService orderService,
                                  ClientService clientService,
                                  ProductService productService) {
        this.orderService = orderService;
        this.clientService = clientService;
        this.productService = productService;
    }
    
    @QueryMapping
    public Order order(@Argument Long id) {
        return orderService.getOrderById(id).orElse(null);
    }
    
    @QueryMapping
    public List<Order> orders() {
        return orderService.getAllOrders();
    }
    
    @QueryMapping
    public List<Order> ordersByClient(@Argument Long clientId) {
        return orderService.getOrdersByClientId(clientId);
    }
    
    @QueryMapping
    public Client client(@Argument Long id) {
        return clientService.getClientById(id).orElse(null);
    }
    
    @QueryMapping
    public List<Client> clients() {
        return clientService.getAllClients();
    }
    
    @QueryMapping
    public Product product(@Argument Long id) {
        return productService.getProductById(id).orElse(null);
    }
    
    @QueryMapping
    public List<Product> products() {
        return productService.getAllProducts();
    }
    
    @QueryMapping
    public Double clientTotal(@Argument Long clientId) {
        return orderService.calculerTotalParClient(clientId);
    }
    
    @MutationMapping
    public Order createOrder(@Argument Long clientId, @Argument List<OrderItemInput> items) {
        List<OrderService.OrderItemRequest> itemRequests = items.stream()
                .map(item -> new OrderService.OrderItemRequest(item.getProductId(), item.getQuantity()))
                .collect(Collectors.toList());
        
        return orderService.createOrder(clientId, itemRequests);
    }
    
    @MutationMapping
    public Order updateOrderStatus(@Argument Long orderId, @Argument String status) {
        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
        return orderService.updateOrderStatus(orderId, orderStatus);
    }
    
    @SchemaMapping
    public Client client(Order order) {
        return order.getClient();
    }
    
    @SchemaMapping
    public List<Order> commandes(Client client) {
        return orderService.getOrdersByClientId(client.getId());
    }
    
    // Classe pour les inputs GraphQL
    public static class OrderItemInput {
        private Long productId;
        private Integer quantity;
        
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






