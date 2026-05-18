# 🚀 Spring Boot Comprehensive Demo Project

A **production-grade** Spring Boot application demonstrating every major Java + SQL + Spring Boot concept in one cohesive e-commerce domain.

---

## 📐 Architecture

```
com.demo/
├── SpringBootDemoApplication.java   ← Entry point
├── entity/           ← JPA Entities (DB model)
│   ├── BaseEntity    ← @MappedSuperclass + JPA Auditing
│   ├── User          ← @ManyToMany, lifecycle callbacks
│   ├── Product       ← @Version (optimistic locking), @NamedQuery
│   ├── Category      ← @OneToMany
│   ├── Order         ← @Enumerated, business methods
│   ├── OrderItem     ← @Transient computed field
│   ├── Review        ← @UniqueConstraint
│   └── Role
├── repository/       ← Spring Data JPA Repositories
│   ├── UserRepository      ← JPQL, Native SQL, @Modifying, @EntityGraph
│   ├── ProductRepository   ← Pagination, Specifications, Projections
│   ├── OrderRepository     ← JOIN FETCH, Aggregates
│   ├── CategoryRepository
│   ├── ReviewRepository
│   └── RoleRepository
├── service/          ← Business Logic Layer
│   ├── ProductService      ← @Cacheable, @CacheEvict, @CachePut
│   ├── OrderService        ← @Transactional(SERIALIZABLE), @Async
│   ├── UserService         ← Auth, Registration, BCrypt
│   ├── CategoryService     ← Caching
│   ├── ReviewService
│   └── ScheduledTaskService ← @Scheduled (fixed rate, cron)
├── controller/       ← REST API Layer
│   ├── AuthController      ← /api/auth/login, /register
│   ├── ProductController   ← Full CRUD + Search + Pagination
│   ├── OrderController     ← Order lifecycle
│   ├── CategoryController  ← Category CRUD
│   ├── ReviewController    ← Nested resource
│   └── AdminController     ← Dashboard, native SQL stats
├── security/
│   ├── JwtUtils            ← Token generation/validation
│   ├── AuthTokenFilter     ← OncePerRequestFilter
│   └── UserDetailsServiceImpl
├── aop/
│   └── LoggingAspect       ← @Before, @After, @Around, @AfterThrowing
├── config/
│   ├── SecurityConfig      ← JWT, CSRF, @EnableMethodSecurity
│   └── OpenApiConfig       ← Swagger with Bearer Auth
├── dto/
│   └── DTOs.java           ← All DTOs, Request/Response classes
└── exception/
    ├── ResourceNotFoundException
    └── GlobalExceptionHandler ← @RestControllerAdvice
```

---

## 🧠 Concepts Covered

### ☕ Core Java
| Concept | Where |
|---------|-------|
| **Generics** | `ApiResponse<T>`, `PageResponse<T>` |
| **Lambdas & Streams** | All service mapping (`.stream().map()`) |
| **Optional** | Repository return types |
| **Records** | `ErrorResponse` in exception handler |
| **Sealed/Switch Expressions** | Order.Status enum |
| **Text Blocks** | Native SQL in repositories |
| **Builder Pattern** | All entity builders (@Builder) |
| **Functional Interfaces** | JPA Specification lambdas |
| **CompletableFuture** | Async email notification |

### 🗄️ SQL & JPA
| Concept | Where |
|---------|-------|
| **JPQL** | Custom `@Query` in all repositories |
| **Native SQL** | `nativeQuery = true` queries |
| **JOIN FETCH** | Avoiding N+1 problem |
| **Projections** | `ProductSummary` interface |
| **Specifications** | Dynamic filtering in `ProductService` |
| **Pagination** | `Pageable`, `Page<T>` |
| **Auditing** | `@CreatedDate`, `@LastModifiedDate` |
| **@Version** | Optimistic locking on Product |
| **Cascade** | `CascadeType.ALL` on Order→Items |
| **@EntityGraph** | Fetching user roles without N+1 |
| **@Modifying** | Bulk UPDATE queries |
| **@NamedQuery** | Defined on Product entity |
| **Indexes** | `@Index` on products table |
| **Relationships** | @OneToMany, @ManyToOne, @ManyToMany |

### 🌱 Spring Boot
| Concept | Where |
|---------|-------|
| **Auto-configuration** | `@SpringBootApplication` |
| **Dependency Injection** | `@RequiredArgsConstructor` (constructor DI) |
| **@Bean** | SecurityConfig, OpenApiConfig |
| **@Value** | JWT secret/expiry injection |
| **@Profile** | `@ActiveProfiles("test")` in tests |
| **@Transactional** | Service layer, read-only optimization |
| **@Cacheable / @CacheEvict** | ProductService, CategoryService |
| **@Async** | Order confirmation email |
| **@Scheduled** | Stats logging, daily maintenance |
| **@PreAuthorize** | Method-level security |
| **AOP** | LoggingAspect (all pointcut types) |
| **Spring Security** | JWT, BCrypt, stateless session |
| **Validation** | `@Valid`, `@NotBlank`, `@Min`, etc. |
| **@ControllerAdvice** | GlobalExceptionHandler |
| **Actuator** | Health, metrics endpoints |
| **OpenAPI** | Swagger UI with JWT support |

---

## 🚀 Running the Application

### Prerequisites
- Java 17+
- Maven 3.6+

### Start
```bash
cd springboot-demo
mvn spring-boot:run
```

### Test
```bash
mvn test
```

---

## 🌐 API Endpoints

### Auth (Public)
```
POST /api/auth/login      ← Get JWT token
POST /api/auth/register   ← Create account
```

### Products (GET = public, POST/PUT/DELETE = ADMIN)
```
GET    /api/products               ← Paginated list
GET    /api/products/search        ← Filter by keyword, price, category
GET    /api/products/{id}          ← Single product
GET    /api/products/summaries     ← Projection demo
POST   /api/products               ← Create (ADMIN/MOD)
PUT    /api/products/{id}          ← Update (ADMIN/MOD)
DELETE /api/products/{id}          ← Soft delete (ADMIN)
```

### Categories
```
GET    /api/categories             ← All categories (cached)
GET    /api/categories/{id}
POST   /api/categories             ← ADMIN only
PUT    /api/categories/{id}        ← ADMIN only
DELETE /api/categories/{id}        ← ADMIN only
```

### Orders
```
POST   /api/orders                 ← Create order (authenticated)
GET    /api/orders/{id}
GET    /api/orders/user/{userId}   ← Paginated user orders
PATCH  /api/orders/{id}/status     ← Update status (ADMIN)
```

### Reviews
```
GET    /api/products/{id}/reviews
POST   /api/products/{id}/reviews  ← Authenticated
DELETE /api/products/{id}/reviews/{reviewId}  ← ADMIN
```

### Admin
```
GET    /api/admin/dashboard        ← Full stats (ADMIN)
GET    /api/admin/users            ← All users (ADMIN)
```

---

## 🔧 Dev Tools

| URL | Description |
|-----|-------------|
| `http://localhost:8080/swagger-ui.html` | **Interactive API docs** |
| `http://localhost:8080/h2-console`      | **SQL browser** (JDBC URL: `jdbc:h2:mem:demodb`) |
| `http://localhost:8080/actuator/health` | **Health check** |
| `http://localhost:8080/actuator/metrics`| **Metrics** |

---

## 🔑 Test Credentials

| Username | Password | Roles |
|----------|----------|-------|
| `admin`  | `password` | ADMIN, USER |
| `john`   | `password` | USER |

**Flow:**
1. `POST /api/auth/login` with credentials → get `token`
2. Click **Authorize** in Swagger UI → paste token
3. Call protected endpoints

---

## 🗃️ Database Schema

```
users ──────┐
            ├──< user_roles >── roles
            │
            ├──< orders ──< order_items >── products ──< reviews
            │                                   │
            └──< reviews              categories ┘
```
