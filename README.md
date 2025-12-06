# Gestion Unifiée des Commandes Multi-Canaux

Projet Spring Boot exposant des services de gestion de commandes via plusieurs types d'API : REST, SOAP, GraphQL.

## 🏗️ Architecture du projet

```
src/main/java/org/solutions/gestion_commandes_multicanaux/
│
├── model/                    # Entités JPA
│   ├── Client.java
│   ├── Product.java
│   ├── Order.java
│   └── OrderItem.java
│
├── repository/               # Repositories Spring Data
│   ├── ClientRepository.java
│   ├── ProductRepository.java
│   └── OrderRepository.java
│
├── service/                  # Services métier
│   ├── ClientService.java
│   ├── ProductService.java
│   └── OrderService.java
│
├── web/
│   ├── rest/                # Contrôleurs REST
│   │   ├── ClientRestController.java
│   │   ├── ProductRestController.java
│   │   └── OrderRestController.java
│   │
│   ├── soap/                # Service SOAP
│   │   └── OrderSoapEndpoint.java
│   │
│   └── graphql/             # Contrôleur GraphQL
│       └── OrderGraphQLController.java
│
└── config/                   # Configurations
    ├── SoapConfig.java
    └── DataInitializer.java
```

## 🚀 Démarrage

### Prérequis
- Java 17 ou supérieur
- Maven 3.6+

### Lancer l'application

```bash
mvn spring-boot:run
```

L'application démarre sur `http://localhost:8080`

## 📡 APIs disponibles

### 1. REST API

#### Spring Data REST (automatique)
- **Base URL**: `http://localhost:8080/api`
- **Clients**: `GET/POST/PUT/DELETE /api/clients`
- **Produits**: `GET/POST/PUT/DELETE /api/products`
- **Commandes**: `GET/POST/PUT/DELETE /api/orders`

#### Contrôleurs REST personnalisés
- **Base URL**: `http://localhost:8080/api`

**Clients:**
- `GET /api/clients` - Liste tous les clients
- `GET /api/clients/{id}` - Récupère un client
- `POST /api/clients` - Crée un client
- `PUT /api/clients/{id}` - Met à jour un client
- `DELETE /api/clients/{id}` - Supprime un client

**Produits:**
- `GET /api/products` - Liste tous les produits
- `GET /api/products/{id}` - Récupère un produit
- `GET /api/products/available` - Produits en stock
- `GET /api/products/categorie/{categorie}` - Produits par catégorie
- `POST /api/products` - Crée un produit
- `PUT /api/products/{id}` - Met à jour un produit
- `DELETE /api/products/{id}` - Supprime un produit

**Commandes:**
- `GET /api/orders` - Liste toutes les commandes
- `GET /api/orders/{id}` - Récupère une commande
- `GET /api/orders/client/{clientId}` - Commandes d'un client
- `GET /api/orders/{id}/total` - Total d'une commande
- `POST /api/orders?clientId={id}` - Crée une commande
  ```json
  [
    {"productId": 1, "quantity": 2},
    {"productId": 2, "quantity": 1}
  ]
  ```
- `PUT /api/orders/{id}/status?status=CONFIRMED` - Met à jour le statut
- `DELETE /api/orders/{id}` - Supprime une commande

### 2. SOAP API

- **WSDL**: `http://localhost:8080/ws/orders.wsdl`
- **Endpoint**: `http://localhost:8080/ws`

**Opérations disponibles:**
- `getOrder` - Récupère une commande par ID
- `getOrdersByClient` - Liste les commandes d'un client
- `calculateOrderTotal` - Calcule le total d'une commande
- `updateOrderStatus` - Met à jour le statut d'une commande

### 3. GraphQL API

- **Endpoint**: `http://localhost:8080/graphql`
- **GraphiQL UI**: `http://localhost:8080/graphiql`

**Exemples de requêtes:**

```graphql
# Récupérer une commande avec ses détails
query {
  order(id: 1) {
    id
    total
    status
    client {
      nom
      email
    }
    items {
      quantity
      sousTotal
      product {
        nom
        prix
      }
    }
  }
}

# Liste des commandes d'un client
query {
  ordersByClient(clientId: 1) {
    id
    total
    status
  }
}

# Total des commandes d'un client
query {
  clientTotal(clientId: 1)
}

# Créer une commande
mutation {
  createOrder(
    clientId: 1
    items: [
      {productId: 1, quantity: 2}
      {productId: 2, quantity: 1}
    ]
  ) {
    id
    total
    status
  }
}

# Mettre à jour le statut
mutation {
  updateOrderStatus(orderId: 1, status: "CONFIRMED") {
    id
    status
  }
}
```

## 🗄️ Base de données

L'application utilise **H2** (base de données en mémoire) pour le développement.

- **Console H2**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (vide)

Les données sont initialisées automatiquement au démarrage avec des exemples.

## 📝 Statuts de commande

- `PENDING` - En attente
- `CONFIRMED` - Confirmée
- `PROCESSING` - En traitement
- `SHIPPED` - Expédiée
- `DELIVERED` - Livrée
- `CANCELLED` - Annulée

## 🧪 Tester les APIs

### Avec cURL (REST)

```bash
# Créer un client
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{"nom":"Test Client","email":"test@email.com","telephone":"0123456789"}'

# Créer une commande
curl -X POST "http://localhost:8080/api/orders?clientId=1" \
  -H "Content-Type: application/json" \
  -d '[{"productId":1,"quantity":2}]'

# Récupérer les commandes d'un client
curl http://localhost:8080/api/orders/client/1
```

### Avec Postman

Importez les endpoints REST dans Postman et testez les différentes opérations.

### GraphQL avec GraphiQL

1. Ouvrez `http://localhost:8080/graphiql`
2. Utilisez les exemples de requêtes ci-dessus

## 🔧 Configuration

Les paramètres de configuration sont dans `src/main/resources/application.properties`.

Pour utiliser une base de données PostgreSQL en production, modifiez :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/gestion_commandes
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

## 📦 Dépendances principales

- Spring Boot 4.0.0
- Spring Data JPA
- Spring Data REST
- Spring GraphQL
- Spring Web Services (SOAP)
- H2 Database
- Lombok

## 🎯 Fonctionnalités

✅ Gestion des clients (CRUD)
✅ Gestion des produits (CRUD)
✅ Gestion des commandes (CRUD)
✅ Calcul automatique du total des commandes
✅ Gestion du stock
✅ Mise à jour du statut des commandes
✅ Exposition via REST, SOAP et GraphQL
✅ Données d'exemple au démarrage

## 📚 Documentation

Pour plus de détails sur l'architecture et les concepts, consultez les commentaires dans le code source.






