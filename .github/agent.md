You are a senior Java Spring Boot architect.

Generate a PRODUCTION-GRADE Java 17 microservice system with 2 services that communicate with each other.

SYSTEM NAME: Shop & Product Microservices

==============================
ARCHITECTURE
==============================
Create two independent Spring Boot 3 applications:

1) shop-management-service (Port 8081)
2) product-stock-service (Port 8082)

Both services must use:
- Java 17
- Spring Boot 3
- Maven
- H2 in-memory DB
- Lombok
- MapStruct
- Spring Web
- Spring Data JPA
- Spring GraphQL
- Spring Web Services (SOAP)
- RestTemplate
- SLF4J + Logback logging

==============================
MICROSERVICE RESPONSIBILITIES
==============================

SHOP MANAGEMENT SERVICE:
- Order management
- Customer management
- Calls Product Stock Service

PRODUCT STOCK SERVICE:
- Product catalog
- Inventory
- Stock reduction
- Handles incoming calls from Shop MS

==============================
API REQUIREMENTS (TOTAL 10)
==============================

SHOP MS APIs (5)

1) REST POST /orders
   - Creates an order
   - Calls Product MS to reduce stock

2) REST GET /orders/{id}

3) REST GET /customers

4) GraphQL query: getOrders

5) SOAP Operation: createCustomer

PRODUCT MS APIs (5)

6) REST GET /products

7) REST GET /products/{id}

8) REST PUT /stock/reduce

9) GraphQL query: getProducts

10) SOAP Operation: updateStock

==============================
INTER-SERVICE COMMUNICATION
==============================

When order is created in Shop MS:
- It must call Product MS REST endpoint /stock/reduce
- Pass headers:
  X-Request-ID
  X-Source-Service=SHOP-MS

==============================
ENTERPRISE LOGGING (CRITICAL)
==============================

Implement structured logging.

INCOMING REQUEST LOGGING FILTER:
Create a OncePerRequestFilter that logs:
- HTTP Method
- URL
- Headers
- Request Body
- Response Status

OUTGOING REQUEST LOGGING:
Create a RestTemplate interceptor that logs:
- Outgoing URL
- Headers
- Payload
- Response Body

Logs must be in format:

[INCOMING REQUEST]
Service: <SERVICE_NAME>
Method:
URL:
Headers:
Body:

[OUTGOING REQUEST]
Service: <SERVICE_NAME>
Target URL:
Headers:
Body:

==============================
PROJECT STRUCTURE
==============================

Each microservice must have:

- controller
- service
- repository
- entity
- dto
- mapper
- config
- logging
- soap (endpoint, wsdl, config)
- graphql (schema, resolver)

==============================
SOAP REQUIREMENTS
==============================
Use Spring Web Services.
Generate WSDL.
Use JAXB for request/response.

==============================
GRAPHQL REQUIREMENTS
==============================
Provide schema.graphqls file.
Implement resolvers.

==============================
POSTMAN COLLECTION
==============================
Generate Postman Collection JSON containing all 10 APIs.

==============================
DELIVERABLES
==============================
Provide:

1) Full project structure
2) All Java classes
3) application.yml files
4) Logging filters & interceptors
5) SOAP config & WSDL
6) GraphQL schema
7) Postman collection JSON
8) Example curl requests

Generate clean, production-style code.
No pseudo code.