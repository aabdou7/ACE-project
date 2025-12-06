package org.solutions.gestion_commandes_multicanaux.web.soap;

import org.solutions.gestion_commandes_multicanaux.model.Order;
import org.solutions.gestion_commandes_multicanaux.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.util.List;
import java.util.stream.Collectors;

@Endpoint
public class OrderSoapEndpoint {
    
    private static final String NAMESPACE_URI = "http://solutions.org/gestion-commandes";
    
    private final OrderService orderService;
    
    @Autowired
    public OrderSoapEndpoint(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getOrderRequest")
    @ResponsePayload
    public GetOrderResponse getOrder(@RequestPayload GetOrderRequest request) {
        GetOrderResponse response = new GetOrderResponse();
        
        orderService.getOrderById(request.getId())
                .ifPresent(order -> {
                    OrderInfo orderInfo = mapToOrderInfo(order);
                    response.setOrder(orderInfo);
                });
        
        return response;
    }
    
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getOrdersByClientRequest")
    @ResponsePayload
    public GetOrdersByClientResponse getOrdersByClient(@RequestPayload GetOrdersByClientRequest request) {
        GetOrdersByClientResponse response = new GetOrdersByClientResponse();
        
        List<OrderInfo> orders = orderService.getOrdersByClientId(request.getClientId())
                .stream()
                .map(this::mapToOrderInfo)
                .collect(Collectors.toList());
        
        response.getOrders().addAll(orders);
        return response;
    }
    
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "calculateOrderTotalRequest")
    @ResponsePayload
    public CalculateOrderTotalResponse calculateOrderTotal(@RequestPayload CalculateOrderTotalRequest request) {
        CalculateOrderTotalResponse response = new CalculateOrderTotalResponse();
        
        try {
            response.setTotal(orderService.calculerTotalCommande(request.getOrderId()).doubleValue());
        } catch (IllegalArgumentException e) {
            response.setTotal(0.0);
        }
        
        return response;
    }
    
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "updateOrderStatusRequest")
    @ResponsePayload
    public UpdateOrderStatusResponse updateOrderStatus(@RequestPayload UpdateOrderStatusRequest request) {
        UpdateOrderStatusResponse response = new UpdateOrderStatusResponse();
        
        try {
            Order.OrderStatus status = Order.OrderStatus.valueOf(request.getStatus());
            Order order = orderService.updateOrderStatus(request.getOrderId(), status);
            response.setOrder(mapToOrderInfo(order));
            response.setSuccess(true);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage(e.getMessage());
        }
        
        return response;
    }
    
    private OrderInfo mapToOrderInfo(Order order) {
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setId(order.getId());
        orderInfo.setClientId(order.getClient().getId());
        orderInfo.setClientName(order.getClient().getNom());
        orderInfo.setTotal(order.getTotal().doubleValue());
        orderInfo.setStatus(order.getStatus().name());
        orderInfo.setDateCreation(order.getDateCreation().toString());
        return orderInfo;
    }
    
    // Classes internes pour les requêtes/réponses SOAP
    public static class GetOrderRequest {
        private Long id;
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
    }
    
    public static class GetOrderResponse {
        private OrderInfo order;
        
        public OrderInfo getOrder() {
            return order;
        }
        
        public void setOrder(OrderInfo order) {
            this.order = order;
        }
    }
    
    public static class GetOrdersByClientRequest {
        private Long clientId;
        
        public Long getClientId() {
            return clientId;
        }
        
        public void setClientId(Long clientId) {
            this.clientId = clientId;
        }
    }
    
    public static class GetOrdersByClientResponse {
        private java.util.List<OrderInfo> orders = new java.util.ArrayList<>();
        
        public java.util.List<OrderInfo> getOrders() {
            return orders;
        }
    }
    
    public static class CalculateOrderTotalRequest {
        private Long orderId;
        
        public Long getOrderId() {
            return orderId;
        }
        
        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }
    }
    
    public static class CalculateOrderTotalResponse {
        private Double total;
        
        public Double getTotal() {
            return total;
        }
        
        public void setTotal(Double total) {
            this.total = total;
        }
    }
    
    public static class UpdateOrderStatusRequest {
        private Long orderId;
        private String status;
        
        public Long getOrderId() {
            return orderId;
        }
        
        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
    }
    
    public static class UpdateOrderStatusResponse {
        private OrderInfo order;
        private boolean success;
        private String message;
        
        public OrderInfo getOrder() {
            return order;
        }
        
        public void setOrder(OrderInfo order) {
            this.order = order;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public void setSuccess(boolean success) {
            this.success = success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
    
    public static class OrderInfo {
        private Long id;
        private Long clientId;
        private String clientName;
        private Double total;
        private String status;
        private String dateCreation;
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public Long getClientId() {
            return clientId;
        }
        
        public void setClientId(Long clientId) {
            this.clientId = clientId;
        }
        
        public String getClientName() {
            return clientName;
        }
        
        public void setClientName(String clientName) {
            this.clientName = clientName;
        }
        
        public Double getTotal() {
            return total;
        }
        
        public void setTotal(Double total) {
            this.total = total;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
        
        public String getDateCreation() {
            return dateCreation;
        }
        
        public void setDateCreation(String dateCreation) {
            this.dateCreation = dateCreation;
        }
    }
}






