# 🛍️ Shop & Product Microservices - Developer Guide

A complete Java microservices system demonstrating modern enterprise architecture patterns, service-to-service communication, and multiple API protocols.

---

## 📚 Table of Contents

1. [Project Overview](#-project-overview)
2. [Java Concepts Explained](#-java-concepts-explained)
3. [Architecture Design](#-architecture-design)
4. [Microservice Interactions](#-microservice-interactions)
5. [Technology Stack](#-technology-stack)
6. [Getting Started](#-getting-started)
7. [API Documentation](#-api-documentation)
8. [Developer Guide](#-developer-guide)
9. [Testing](#-testing)
10. [Troubleshooting](#-troubleshooting)

---

## 🎯 Project Overview

This project consists of **two independent microservices** working together to create a complete e-commerce system:

### 1. Shop Management Service (Port 8081)
- Manages **customers** and **orders**
- Coordinates order creation workflow
- Communicates with Product Service to check and reduce stock

### 2. Product Stock Service (Port 8082)
- Manages **products** and **inventory**
- Tracks stock quantities
- Provides product information to Shop Service

### Why Microservices?

**Microservices** break a large application into smaller, independent services. Each service:
- Runs separately (can restart one without affecting others)
- Has its own database (data independence)
- Can be developed by different teams
- Can use different technologies if needed
- Scales independently (add more instances of busy services)

---

## 💡 Java Concepts Explained

### 1. **Spring Boot**
Think of Spring Boot as a **pre-configured kitchen** for building Java applications. Instead of setting up everything from scratch, Spring Boot gives you:
- Automatic configuration (sensible defaults)
- Built-in web server (Tomcat)
- Easy dependency management
- Ready-to-use features (database access, security, etc.)

### 2. **Dependency Injection (DI)**
Imagine you need a tool to do your job. Instead of making the tool yourself:
- **Without DI**: You create your own tool every time (tightly coupled)
- **With DI**: Someone hands you the tool when you need it (loose coupling)

```java
// Spring automatically "injects" ProductService into ProductController
@RestController
@RequiredArgsConstructor  // Lombok creates constructor for injection
public class ProductController {
    private final ProductService productService;  // Injected dependency
}
```

### 3. **Annotations**
Annotations are **labels** that tell Spring what to do with your code:

- `@RestController` - "This class handles web requests"
- `@Service` - "This class contains business logic"
- `@Repository` - "This class talks to the database"
- `@Entity` - "This class represents a database table"
- `@GetMapping` - "This method handles GET requests"
- `@PostMapping` - "This method handles POST requests"

### 4. **JPA (Java Persistence API)**
JPA is a **translator** between Java objects and database tables:

```java
@Entity  // This class maps to a database table
public class Product {
    @Id  // Primary key
    private Long id;
    private String name;
    private Integer stockQuantity;
}
```

You don't write SQL - JPA generates it for you!

### 5. **REST API**
REST uses standard HTTP methods like browsing the web:
- **GET** - Read data (like viewing a page)
- **POST** - Create data (like submitting a form)
- **PUT** - Update data (like editing a profile)
- **DELETE** - Remove data (like deleting a comment)

### 6. **DTO (Data Transfer Object)**
DTOs are like **containers** for moving data between layers:

```java
@Data  // Lombok generates getters, setters, toString, etc.
public class ProductResponse {
    private Long id;
    private String name;
    private Double price;
    // This travels from Service → Controller → Client
}
```

### 7. **Lombok**
Lombok writes **boring code** for you automatically:
- `@Data` - Creates getters, setters, toString, equals, hashCode
- `@RequiredArgsConstructor` - Creates constructor with required fields
- `@Builder` - Creates builder pattern for object creation
- `@Slf4j` - Creates logger instance

### 8. **MapStruct**
MapStruct is a **copy machine** that converts objects:
```java
// Converts Entity → DTO automatically at compile time
ProductResponse response = productMapper.toResponse(product);
```

---

## 🏗️ Architecture Design

### System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                         Client Layer                         │
│  (Postman, Web Browser, Mobile App, GraphQL Playground)     │
└────────────────┬────────────────────────┬───────────────────┘
                 │                        │
        ┌────────▼────────┐      ┌───────▼────────┐
        │  REST / GraphQL │      │  REST / GraphQL │
        │      SOAP       │      │      SOAP       │
        └────────┬────────┘      └───────┬─────────┘
                 │                        │
┌────────────────▼─────────────┐ ┌───────▼──────────────────┐
│  Shop Management Service     │ │  Product Stock Service   │
│        Port: 8081           │◄─┤       Port: 8082         │
│                             │──┤                           │
│  ┌──────────────────┐      │  │  ┌──────────────────┐   │
│  │   Controllers    │      │  │  │   Controllers    │   │
│  │  - Order         │      │  │  │  - Product       │   │
│  │  - Customer      │      │  │  │  - Stock         │   │
│  └────────┬─────────┘      │  │  └────────┬─────────┘   │
│           │                 │  │           │              │
│  ┌────────▼─────────┐      │  │  ┌────────▼─────────┐   │
│  │    Services      │      │  │  │    Services      │   │
│  │  - Business Logic│      │  │  │  - Business Logic│   │
│  └────────┬─────────┘      │  │  └────────┬─────────┘   │
│           │                 │  │           │              │
│  ┌────────▼─────────┐      │  │  ┌────────▼─────────┐   │
│  │   Repositories   │      │  │  │   Repositories   │   │
│  │  - Data Access   │      │  │  │  - Data Access   │   │
│  └────────┬─────────┘      │  │  └────────┬─────────┘   │
│           │                 │  │           │              │
│  ┌────────▼─────────┐      │  │  ┌────────▼─────────┐   │
│  │  H2 Database     │      │  │  │  H2 Database     │   │
│  │  (shopdb)        │      │  │  │  (productdb)     │   │
│  └──────────────────┘      │  │  └──────────────────┘   │
└────────────────────────────┘  └──────────────────────────┘
       ▲                                    ▲
       │    RestTemplate Communication      │
       └────────────────────────────────────┘
```

### Layered Architecture (Within Each Service)

```
┌─────────────────────────────────────────────────┐
│  1. Controller Layer (HTTP Entry Point)        │
│     - Receives HTTP requests                    │
│     - Validates input                           │
│     - Returns HTTP responses                    │
│     - @RestController, @RequestMapping          │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│  2. Service Layer (Business Logic)              │
│     - Implements business rules                 │
│     - Orchestrates workflows                    │
│     - Calls other services                      │
│     - @Service                                  │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│  3. Repository Layer (Data Access)              │
│     - Database operations (CRUD)                │
│     - JPA queries                               │
│     - @Repository                               │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│  4. Database Layer (H2 In-Memory)               │
│     - Stores entities                           │
│     - Manages transactions                      │
└─────────────────────────────────────────────────┘
```

### Design Patterns Used

#### 1. **MVC Pattern (Model-View-Controller)**
- **Model**: Entities (Product, Order, Customer)
- **View**: JSON/XML responses
- **Controller**: RestControllers handle requests

#### 2. **Repository Pattern**
- Separates data access logic from business logic
- Uses Spring Data JPA for automatic implementation

#### 3. **DTO Pattern**
- Decouples internal models from API responses
- Prevents exposing sensitive data

#### 4. **Service Facade Pattern**
- Service layer provides simple interface to complex subsystems
- Hides implementation details

#### 5. **Singleton Pattern**
- Spring beans are singletons by default
- One instance shared across the application

---

## 🔄 Microservice Interactions

### How Services Communicate

#### Method 1: REST API (Synchronous)
When Shop Service needs product information:

```
1. Client creates order → POST /orders
2. Shop Service receives request
3. Shop Service calls Product Service → PUT /stock/reduce
4. Product Service reduces stock and responds
5. Shop Service creates order
6. Shop Service responds to client
```

**Code Example:**
```java
// In OrderService (Shop Service)
@Service
public class OrderService {
    private final RestTemplate restTemplate;
    
    public OrderResponse createOrder(CreateOrderRequest request) {
        // Call Product Service to reduce stock
        String url = productServiceUrl + "/stock/reduce";
        StockReduceResponse response = restTemplate.postForObject(
            url, 
            new ReduceStockRequest(productId, quantity),
            StockReduceResponse.class
        );
        
        // Create order after successful stock reduction
        return saveOrder(request);
    }
}
```

#### Communication Flow Diagram

```
Order Creation Flow:
──────────────────

Client                Shop Service              Product Service
  │                       │                          │
  │─────POST /orders─────▶│                          │
  │                       │                          │
  │                       │─────PUT /stock/reduce───▶│
  │                       │                          │
  │                       │                          │─Check Stock
  │                       │                          │─Reduce Stock
  │                       │                          │─Save to DB
  │                       │                          │
  │                       │◀────200 OK (Success)─────│
  │                       │                          │
  │                       │─Save Order to DB         │
  │                       │                          │
  │◀────200 OK (Order)────│                          │
  │                       │                          │
```

### Bidirectional Interaction Pattern

Every API call triggers a **cross-service notification** for tracking:

```java
// After processing request, notify other service
serviceInteractionClient.notifyInteraction(
    new ServiceInteractionEvent(
        apiName: "GET /products",
        timestamp: now(),
        requestId: "unique-id"
    )
);
```

**Why?**
- Audit trail (track all service communications)
- Monitoring (detect failures)
- Debugging (trace request flow)

### API Protocols Supported

#### 1. REST (Primary)
- Standard HTTP methods
- JSON request/response
- Easy to use and test

#### 2. GraphQL
- Query exactly what you need
- Single endpoint: `/graphql`
- Reduces over-fetching

```graphql
query {
  getProducts {
    id
    name
    price
  }
}
```

#### 3. SOAP (Enterprise Integration)
- XML-based protocol
- Endpoint: `/ws`
- Contract-first with XSD schemas

---

## 🛠️ Technology Stack

### Core Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming language |
| Spring Boot | 3.3.5 | Application framework |
| Spring Web | 3.3.5 | REST API support |
| Spring Data JPA | 3.3.5 | Database access |
| Spring GraphQL | 3.3.5 | GraphQL API |
| Spring Web Services | 3.3.5 | SOAP API |
| H2 Database | Runtime | In-memory database |
| Lombok | Latest | Reduces boilerplate code |
| MapStruct | 1.5.5 | Object mapping |
| Maven | 3.x | Build tool |

### Why These Technologies?

**Java 17**: Long-term support, modern features (records, text blocks, pattern matching)

**Spring Boot**: Industry standard, huge ecosystem, production-ready

**H2 Database**: 
- In-memory (fast, no setup needed)
- Perfect for development and demos
- Can be replaced with MySQL/PostgreSQL in production

**Lombok**: Reduces code by 40-60% (no manual getters/setters)

**MapStruct**: Compile-time mapping (type-safe, fast, no reflection)

---

## 🚀 Getting Started

### Prerequisites

Before you begin, ensure you have:

1. **Java 17 or higher**
   ```bash
   java -version
   # Should show: java version "17.x.x"
   ```

2. **Maven 3.6+**
   ```bash
   mvn -version
   # Should show: Apache Maven 3.x.x
   ```

3. **IDE** (Optional but recommended)
   - IntelliJ IDEA
   - Eclipse
   - VS Code with Java extensions

### Installation Steps

#### Step 1: Clone/Download the Project
```bash
cd "E:\Advanced Projects\Microservice"
```

#### Step 2: Build the Project
```bash
# Build both services
mvn clean package

# This will:
# - Compile Java code
# - Run tests
# - Create JAR files in target/ folders
```

#### Step 3: Start Both Services

**Option A: Using PowerShell Script (Recommended)**
```powershell
.\start-microservices.ps1

# This opens two terminal windows:
# - Window 1: Shop Service (port 8081)
# - Window 2: Product Service (port 8082)
```

**Option B: Manual Start**
```bash
# Terminal 1 - Start Shop Service
mvn -pl shop-management-service spring-boot:run

# Terminal 2 - Start Product Service (open new terminal)
mvn -pl product-stock-service spring-boot:run
```

**Option C: Run JAR Files**
```bash
# Terminal 1
java -jar shop-management-service/target/shop-management-service-1.0.0.jar

# Terminal 2
java -jar product-stock-service/target/product-stock-service-1.0.0.jar
```

#### Step 4: Verify Services are Running

**Check Shop Service:**
```bash
curl http://localhost:8081/customers
```

**Check Product Service:**
```bash
curl http://localhost:8082/products
```

You should see JSON responses with sample data!

### Quick Health Check

Both services include H2 console for database inspection:

- **Shop Service DB**: http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:shopdb`
  - Username: `sa`
  - Password: (leave empty)

- **Product Service DB**: http://localhost:8082/h2-console
  - JDBC URL: `jdbc:h2:mem:productdb`
  - Username: `sa`
  - Password: (leave empty)

---

## 📖 API Documentation

### Shop Management Service (Port 8081)

#### 1. Create Order
```http
POST http://localhost:8081/orders
Content-Type: application/json

{
  "customerId": 1,
  "productId": 1,
  "quantity": 2
}
```

**Response:**
```json
{
  "id": 1,
  "customerId": 1,
  "productId": 1,
  "quantity": 2,
  "status": "PENDING",
  "createdAt": "2026-02-08T10:30:00"
}
```

#### 2. Get Order by ID
```http
GET http://localhost:8081/orders/1
```

#### 3. Get All Customers
```http
GET http://localhost:8081/customers
```

#### 4. GraphQL - Get Orders
```http
POST http://localhost:8081/graphql
Content-Type: application/json

{
  "query": "{ getOrders { id customerId productId quantity status } }"
}
```

#### 5. SOAP - Create Customer
```http
POST http://localhost:8081/ws
Content-Type: text/xml

<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:cus="http://example.com/customer">
   <soapenv:Header/>
   <soapenv:Body>
      <cus:createCustomerRequest>
         <cus:name>John Doe</cus:name>
         <cus:email>john@example.com</cus:email>
      </cus:createCustomerRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

### Product Stock Service (Port 8082)

#### 6. Get All Products
```http
GET http://localhost:8082/products
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 999.99,
    "stockQuantity": 50
  }
]
```

#### 7. Get Product by ID
```http
GET http://localhost:8082/products/1
```

#### 8. Reduce Stock
```http
PUT http://localhost:8082/stock/reduce
Content-Type: application/json

{
  "productId": 1,
  "quantity": 5
}
```

#### 9. GraphQL - Get Products
```http
POST http://localhost:8082/graphql
Content-Type: application/json

{
  "query": "{ getProducts { id name price stockQuantity } }"
}
```

#### 10. SOAP - Update Stock
```http
POST http://localhost:8082/ws
Content-Type: text/xml

<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:stk="http://example.com/stock">
   <soapenv:Header/>
   <soapenv:Body>
      <stk:updateStockRequest>
         <stk:productId>1</stk:productId>
         <stk:quantity>10</stk:quantity>
      </stk:updateStockRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

### Interaction Tracking

View service-to-service communication logs:

```http
# Shop Service received interactions
GET http://localhost:8081/integration/interactions

# Product Service received interactions  
GET http://localhost:8082/integration/interactions
```

---

## 👨‍💻 Developer Guide

### Project Structure Explained

```
shop-management-service/
├── src/main/java/.../shopmanagementservice/
│   ├── ShopManagementServiceApplication.java   # Main entry point
│   ├── config/
│   │   ├── DataInitializer.java                # Loads sample data
│   │   └── RestTemplateConfig.java             # HTTP client config
│   ├── controller/
│   │   ├── OrderController.java                # REST endpoints for orders
│   │   ├── CustomerController.java             # REST endpoints for customers
│   │   └── GlobalExceptionHandler.java         # Centralized error handling
│   ├── dto/
│   │   ├── CreateOrderRequest.java             # Input for order creation
│   │   ├── OrderResponse.java                  # Output for orders
│   │   └── ...                                 # Other DTOs
│   ├── entity/
│   │   ├── OrderEntity.java                    # Database model for orders
│   │   └── Customer.java                       # Database model for customers
│   ├── repository/
│   │   ├── OrderRepository.java                # Data access for orders
│   │   └── CustomerRepository.java             # Data access for customers
│   ├── service/
│   │   ├── OrderService.java                   # Business logic for orders
│   │   └── CustomerService.java                # Business logic for customers
│   ├── graphql/resolver/                       # GraphQL query handlers
│   ├── soap/                                   # SOAP endpoint handlers
│   ├── logging/                                # Request/response logging
│   └── mapper/                                 # MapStruct converters
│   
├── src/main/resources/
│   ├── application.yml                         # Configuration file
│   ├── graphql/schema.graphqls                 # GraphQL schema
│   └── wsdl/customer.xsd                       # SOAP contract
│
└── pom.xml                                     # Maven dependencies

# Product Service has identical structure
```

### Adding a New REST Endpoint

**Step 1: Create DTO**
```java
// dto/NewFeatureRequest.java
@Data
public class NewFeatureRequest {
    private String field1;
    private Integer field2;
}
```

**Step 2: Add Service Method**
```java
// service/MyService.java
@Service
@RequiredArgsConstructor
public class MyService {
    public MyResponse processFeature(NewFeatureRequest request) {
        // Your business logic here
        return new MyResponse();
    }
}
```

**Step 3: Create Controller Endpoint**
```java
// controller/MyController.java
@RestController
@RequestMapping("/myfeature")
@RequiredArgsConstructor
public class MyController {
    
    private final MyService myService;
    
    @PostMapping
    public ResponseEntity<MyResponse> create(@RequestBody NewFeatureRequest request) {
        return ResponseEntity.ok(myService.processFeature(request));
    }
}
```

### Calling Another Microservice

```java
@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final RestTemplate restTemplate;
    
    @Value("${product.service.base-url}")  // From application.yml
    private String productServiceUrl;
    
    public void checkProductStock(Long productId) {
        // Build URL
        String url = productServiceUrl + "/products/" + productId;
        
        // Make HTTP GET request
        ProductResponse product = restTemplate.getForObject(
            url, 
            ProductResponse.class
        );
        
        // Use the response
        if (product.getStockQuantity() > 0) {
            // Process order
        }
    }
}
```

### Database Operations

```java
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Spring generates implementation automatically!
    
    // Method name defines query
    List<Product> findByNameContaining(String keyword);
    
    // Custom query
    @Query("SELECT p FROM Product p WHERE p.stockQuantity > :minStock")
    List<Product> findInStockProducts(@Param("minStock") Integer minStock);
    
    // Native SQL
    @Query(value = "SELECT * FROM product WHERE price < ?1", nativeQuery = true)
    List<Product> findAffordableProducts(Double maxPrice);
}
```

### Exception Handling

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse(ex.getMessage()));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("An error occurred"));
    }
}
```

### Configuration Management

```yaml
# application.yml
spring:
  application:
    name: my-service
  datasource:
    url: jdbc:h2:mem:mydb
    username: sa
    password: 

server:
  port: 8080

# Custom properties
product:
  service:
    base-url: http://localhost:8082
```

Access in code:
```java
@Value("${product.service.base-url}")
private String productServiceUrl;
```

---

## 🧪 Testing

### Running Tests

```bash
# Run all tests in both services
mvn test

# Run tests for specific service
mvn -pl shop-management-service test
mvn -pl product-stock-service test

# Run with coverage
mvn clean test jacoco:report
```

### Testing with Postman

1. Import the collection: `postman/Shop-Product-Microservices.postman_collection.json`
2. Run all requests in sequence
3. Verify responses

### Manual API Testing

**Test Order Creation Flow:**
```bash
# 1. Check available products
curl http://localhost:8082/products

# 2. Create order
curl -X POST http://localhost:8081/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":1,"productId":1,"quantity":2}'

# 3. Verify stock was reduced
curl http://localhost:8082/products/1

# 4. View interaction logs
curl http://localhost:8081/integration/interactions
curl http://localhost:8082/integration/interactions
```

### GraphQL Testing

Open GraphQL Playground:
- Shop Service: http://localhost:8081/graphiql
- Product Service: http://localhost:8082/graphiql

Test query:
```graphql
query {
  getProducts {
    id
    name
    price
    stockQuantity
  }
}
```

---

## 🔧 Troubleshooting

### Common Issues

#### 1. Port Already in Use
**Error**: `Port 8081 is already in use`

**Solution**:
```powershell
# Find process using port
netstat -ano | findstr :8081

# Kill process (replace PID)
taskkill /PID <PID> /F
```

#### 2. Maven Build Fails
**Error**: `Cannot resolve dependencies`

**Solution**:
```bash
# Clear Maven cache
mvn clean install -U

# Or delete .m2 repository
rm -rf ~/.m2/repository
mvn clean install
```

#### 3. Services Can't Communicate
**Error**: `Connection refused`

**Check**:
1. Both services are running
2. Ports are correct (8081, 8082)
3. URLs in `application.yml` are correct

#### 4. H2 Console Not Working
**Solution**:
- Ensure `spring.h2.console.enabled: true` in application.yml
- Use correct JDBC URL: `jdbc:h2:mem:shopdb` or `jdbc:h2:mem:productdb`

### Logging

Enable debug logging:
```yaml
# application.yml
logging:
  level:
    root: INFO
    com.example: DEBUG
    org.springframework.web: DEBUG
```

View logs:
- Logs appear in console where service is running
- Check for ERROR or WARN messages

---

## 📚 Learning Resources

### Next Steps

1. **Add Authentication**: Secure APIs with Spring Security
2. **Add Service Discovery**: Use Eureka for dynamic service lookup
3. **Add API Gateway**: Use Spring Cloud Gateway
4. **Add Message Queue**: Use RabbitMQ or Kafka for async communication
5. **Add Database**: Replace H2 with PostgreSQL or MySQL
6. **Add Docker**: Containerize services
7. **Add Kubernetes**: Orchestrate containers

### Recommended Reading

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Microservices Patterns](https://microservices.io/patterns/index.html)
- [REST API Best Practices](https://restfulapi.net/)
- [GraphQL Documentation](https://graphql.org/learn/)

---

## 📝 Summary

### What You've Built

✅ Two independent microservices with separate databases  
✅ Multiple API protocols (REST, GraphQL, SOAP)  
✅ Service-to-service communication with RestTemplate  
✅ Bidirectional interaction tracking  
✅ Layered architecture with separation of concerns  
✅ Exception handling and validation  
✅ Auto-generated code with Lombok and MapStruct  
✅ In-memory database with sample data  

### Key Takeaways

1. **Microservices** = Small, independent, focused services
2. **Spring Boot** = Makes Java development fast and easy
3. **Layered Architecture** = Organized, maintainable code
4. **REST API** = Standard way for services to communicate
5. **JPA** = No need to write SQL manually
6. **Dependency Injection** = Loose coupling, easy testing

---

## 🤝 Contributing

To extend this project:
1. Create a new branch
2. Make your changes
3. Test thoroughly
4. Submit pull request

---

## 📄 License

This project is for educational purposes.

---

**Happy Coding! 🚀**

## Start both services (two terminals)

```powershell
.\start-microservices.ps1
```

If script execution is blocked:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\start-microservices.ps1
```

## WSDL URLs

- Shop: `http://localhost:8081/ws/customers.wsdl`
- Product: `http://localhost:8082/ws/stock.wsdl`

## Quick curl checks

```bash
curl -X POST http://localhost:8081/orders -H "Content-Type: application/json" -H "X-Request-ID: req-2001" -d '{"customerId":1,"productId":1,"quantity":2}'
curl http://localhost:8082/integration/interactions
```

```bash
curl -X GET http://localhost:8082/products -H "X-Request-ID: req-3001"
curl http://localhost:8081/integration/interactions
```

## Postman

Import:

- `postman/Shop-Product-Microservices.postman_collection.json`

The collection includes all 10 APIs plus interaction-log verification requests.
