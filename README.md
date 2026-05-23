# SOLID Principles with Spring Boot - @Configuration-Based Approach

## 📚 Overview

This project demonstrates **SOLID principles** implementation in a **Spring Boot** application using **@Configuration** with **@ConditionalOnProperty** to dynamically select between **JDBC** and **JPA** data access patterns. This approach provides a **clean, factory-pattern alternative** that is more explicit and testable than using Spring Profiles alone.

**Key Feature:** Dynamic bean selection based on property configuration using `@Configuration` and `@ConditionalOnProperty` 🎯

---

## 🎯 Project Highlights

- ✅ Spring Boot 3.4.x with Jakarta Persistence API
- ✅ **@Configuration-Based Bean Factory Pattern**
- ✅ **@ConditionalOnProperty** for dynamic bean selection
- ✅ Zero code changes to switch between JDBC/JPA
- ✅ Explicit, centralized configuration management
- ✅ SOLID principles with production-ready design
- ✅ Dependency Injection with loose coupling
- ✅ Repository Pattern with Strategy design
- ✅ Custom exception handling
- ✅ Clean architecture

---

## 🔑 Core Concept: @Configuration-Based Approach

### **Why This Approach is Superior**

Instead of using:
- ❌ `@Qualifier` string literals (magic strings)
- ❌ `@Profile` (limited for complex conditions)
- ❌ `if/else` logic in constructors (tight coupling)

This project uses:
- ✅ `@Configuration` class (explicit factory)
- ✅ `@ConditionalOnProperty` (declarative selection)
- ✅ `@Bean` methods (centralized bean creation)
- ✅ Clean separation of bean creation logic

**Benefits:**
- Centralized bean management
- Clear visibility of what gets instantiated
- Easy to test different configurations
- More flexible conditional logic
- Production-ready approach

---

## 📁 Project Structure

```
src/main/java/com/cf/
├── MyDataApplication.java           ← @SpringBootApplication
│                                      @ComponentScan
│                                      @EntityScan
│
├── entity/
│   └── UserEntity.java              ← JPA Entity
│
├── exception/
│   └── UserRepositoryException.java  ← Custom Exception
│
├── mapper/
│   └── UserRowMapper.java            ← JDBC Row Mapping
│
├── repo/
│   ├── UserRepository.java           ← Repository Interface
│   ├── JDBCUserRepository.java       ← JDBC Implementation
│   ├── JPAUserRepository.java        ← JPA Implementation
│   └── RepositoryConfig.java         ← @Configuration (KEY FILE)
│
├── service/
│   └── UserService.java              ← Business Logic (@Service)
│
└── vo/
    └── UserVO.java                   ← Value Object

src/main/resources/
└── application.properties             ← app.repo.type=jpa|jdbc
```

---

## 🎓 Effective SOLID Patterns & Diagrams

### **1. Single Responsibility Principle (SRP)** ✅ 9/10

**Definition:** Each class has only one reason to change.

#### SOLID Diagram:
```
┌─────────────────────────────────────────────┐
│   Single Responsibility Breakdown            │
├─────────────────────────────────────────────┤
│                                             │
│  UserEntity           → JPA Mapping         │
│  UserVO               → Data Transfer       │
│  UserRowMapper        → JDBC Row Mapping    │
│  JDBCUserRepository   → JDBC Data Access    │
│  JPAUserRepository    → JPA Data Access     │
│  UserService          → Business Logic      │
│  RepositoryConfig     → Bean Creation       │
│  UserRepositoryException → Exception Handling│
│                                             │
└─────────────────────────────────────────────┘
```

#### How It's Applied:

```java
// ✓ Each class has ONE responsibility
@Configuration  // ← Only responsible for bean creation
public class RepositoryConfig {
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jdbc")
    public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate) {
        return new JDBCUserRepository(jdbcTemplate);
    }
    
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jpa", matchIfMissing = true)
    public UserRepository jpaRepo(EntityManager em) {
        return new JPAUserRepository(em);
    }
}

// ✓ Service only orchestrates business logic
@Service
public class UserService {
    private final UserRepository repo;  // Uses abstraction
    
    public UserService(UserRepository repo) {
        this.repo = repo;
    }
    
    @Transactional
    public List<UserVO> getUsers() {
        return repo.getUsers();
    }
}
```

**Benefit:** Each class is focused, easy to test, and maintain.

---

### **2. Open/Closed Principle (OCP)** ✅ 9/10

**Definition:** Open for extension, closed for modification.

#### OCP Diagram:
```
┌──────────────────────────────────────────────┐
│   Open/Closed Principle Flow                 │
├──────────────────────────────────────────────┤
│                                              │
│  UserRepository Interface (Closed)           │
│         ↑ (implements)                       │
│         │                                    │
│    ┌────┴─────┐                             │
│    │           │                             │
│  JDBC    ✓     │    ✓    JPA               │
│  (Closed Impl) │  (Closed Impl)            │
│                │                             │
│   Add MongoDB ✓│✓ (No changes to existing)  │
│   Add REST  ✓│✓ (No changes to existing)    │
│                                              │
└──────────────────────────────────────────────┘
```

#### How It's Applied:

```java
// ✓ Interface is closed for modification
public interface UserRepository {
    void saveUser();
    List<UserVO> getUsers();
}

// ✓ Can add new implementations without touching existing code
// Implementation 1: JDBC (Closed Modification)
public class JDBCUserRepository implements UserRepository { }

// Implementation 2: JPA (Closed Modification)
public class JPAUserRepository implements UserRepository { }

// Implementation 3: MongoDB (Open Extension - no changes to above!)
public class MongoUserRepository implements UserRepository {
    // New implementation without modifying anything
}

// Configuration registers all implementations
@Configuration
public class RepositoryConfig {
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jdbc")
    public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate) {
        return new JDBCUserRepository(jdbcTemplate);
    }
    
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jpa", matchIfMissing = true)
    public UserRepository jpaRepo(EntityManager em) {
        return new JPAUserRepository(em);
    }
    
    // Add new implementation without modifying existing beans!
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "mongo")
    public UserRepository mongoRepo(MongoTemplate mongoTemplate) {
        return new MongoUserRepository(mongoTemplate);
    }
}
```

**Benefit:** Add new implementations by just adding a new `@Bean` method!

---

### **3. Liskov Substitution Principle (LSP)** ✅ 9/10

**Definition:** Derived classes are substitutable without breaking behavior.

#### LSP Diagram:
```
┌────────────────────────────────────────────────┐
│   Liskov Substitution - Seamless Switching    │
├────────────────────────────────────────────────┤
│                                               │
│  UserService (High-Level Module)             │
│         │                                     │
│    Uses │ UserRepository (Abstraction)       │
│         │                                     │
│    ┌────┴──────┐                             │
│    │            │                             │
│  JDBC        JPA                             │
│ ✓ Same interface │ ✓ Same interface          │
│ ✓ Same behavior  │ ✓ Same behavior           │
│ ✓ No code change │ ✓ Switch via config       │
│                                               │
│ Both return List<UserVO> without issues!     │
└────────────────────────────────────────────────┘
```

#### How It's Applied:

```java
// ✓ Service doesn't know which implementation it gets
@Service
public class UserService {
    private final UserRepository repo;
    
    public UserService(UserRepository repo) {
        this.repo = repo;  // Could be JDBC, JPA, MongoDB...
    }
    
    // Same method works regardless of implementation
    public List<UserVO> getUsers() {
        return repo.getUsers();
    }
}

// Switch implementations by changing config, NOT code!
// app.repo.type=jdbc  → JDBCUserRepository injected
// app.repo.type=jpa   → JPAUserRepository injected
```

**Benefit:** Swap implementations without violating contract!

---

### **4. Interface Segregation Principle (ISP)** ✅ 8/10

**Definition:** Clients depend only on interfaces they use.

#### ISP Diagram:
```
┌──────────────────────────────────────────┐
│   Interface Segregation                  │
├──────────────────────────────────────────┤
│                                          │
│  UserRepository Interface (Lean)         │
│  ├─ void saveUser()                     │
│  └─ List<UserVO> getUsers()             │
│                                          │
│  UserService depends on:                │
│  ├─ getUsers() ✓ (uses this)            │
│  ├─ saveUser() ✗ (NOT used)             │
│                                          │
│  Problem: UserService forced to          │
│  depend on saveUser() even if unused    │
│                                          │
│  Solution: Create segregated interface  │
│  ├─ UserQueryRepository (read-only)     │
│  └─ UserCommandRepository (write-only)  │
│                                          │
└──────────────────────────────────────────┘
```

#### Current Implementation:
```java
// ✓ Lean interface (good start)
public interface UserRepository {
    void saveUser();
    List<UserVO> getUsers();
}
```

#### Recommended Improvement:
```java
// Better: Segregated interfaces
public interface UserQueryRepository {
    List<UserVO> getUsers();
}

public interface UserCommandRepository {
    void saveUser(UserVO user);
    void updateUser(UserVO user);
    void deleteUser(Integer id);
}

// Or keep combined but ensure separation in implementations
```

---

### **5. Dependency Inversion Principle (DIP)** ✅ 9/10

**Definition:** Depend on abstractions, not concretions.

#### DIP Diagram:
```
┌────────────────────────────────────────────────┐
│   Dependency Inversion - Flow                 │
├────────────────────────────────────────────────┤
│                                               │
│  High-Level Module (UserService)             │
│         │                                     │
│    Depends on (abstraction)                  │
│         │                                     │
│  ┌──────▼─────────────────┐                 │
│  │  UserRepository Interface                 │
│  │  (Abstraction Layer)                      │
│  └──────┬──────┬──────────┘                 │
│         │      │                             │
│    Implemented by (concrete)                 │
│         │      │                             │
│    ┌────▼──┐  │  ┌────────┐                │
│    │ JDBC  │  └─►│  JPA   │                │
│    │ Impl  │     │ Impl   │                │
│    └────────┘     └────────┘                │
│                                               │
│  Dependency Flow:                            │
│  Service → Interface ← JDBC/JPA              │
│                                               │
│  NOT: Service → JDBC/JPA directly ✗         │
│                                               │
└────────────────────────────────────────────────┘
```

#### How It's Applied:

```java
// ✓ High-level depends on abstraction
@Service
public class UserService {
    private final UserRepository repo;  // Interface, NOT implementation!
    
    public UserService(UserRepository repo) {
        this.repo = repo;
    }
}

// ✓ Configuration manages the inversion
@Configuration
public class RepositoryConfig {
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jdbc")
    public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate) {
        return new JDBCUserRepository(jdbcTemplate);  // Spring injects concrete impl
    }
}

// ✓ Spring controls which concrete impl to inject
// Service never knows it's using JDBC or JPA!
```

**Benefit:** Loose coupling enables easy testing and swapping!

---

## 🔧 @Configuration-Based Bean Activation (Advanced Feature)

### **How @Configuration Works:**

```java
@Configuration  // ← Marks this class as a Spring configuration source
public class RepositoryConfig {
    
    // ✓ JDBC Bean - only created when app.repo.type=jdbc
    @Bean
    @ConditionalOnProperty(
        name = "app.repo.type",      // Property to check
        havingValue = "jdbc"          // Value to match
    )
    public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate) {
        System.out.println("✓ JDBC Repository Bean Created");
        return new JDBCUserRepository(jdbcTemplate);
    }
    
    // ✓ JPA Bean - created when app.repo.type=jpa OR if property is missing
    @Bean
    @ConditionalOnProperty(
        name = "app.repo.type",
        havingValue = "jpa",
        matchIfMissing = true   // ← Default if property not set
    )
    public UserRepository jpaRepo(EntityManager em) {
        System.out.println("✓ JPA Repository Bean Created");
        return new JPAUserRepository(em);
    }
}
```

### **Configuration Activation Flow:**

```
1. Application starts
   ↓
2. Spring reads application.properties
   → app.repo.type=jpa
   ↓
3. Scans for @Configuration classes
   → Finds RepositoryConfig
   ↓
4. Evaluates @ConditionalOnProperty conditions
   → jdbcRepo: app.repo.type==jdbc? ❌ NO
   → jpaRepo: app.repo.type==jpa? ✅ YES
   ↓
5. Creates matching beans
   → Instantiates JPAUserRepository bean ONLY
   ↓
6. Spring dependency injection
   → Injects JPAUserRepository into UserService
   ↓
7. Service ready with JPA implementation
```

### **Advantages Over Alternatives:**

| Approach | Pros | Cons |
|----------|------|------|
| **@Configuration (This Project)** | Explicit factory pattern, Clear visibility, Easy testing, Flexible conditions | Requires understanding of @Bean, Slightly more code |
| @Qualifier strings | Simple, Direct | Magic strings, Type-unsafe, Not discoverable |
| @Profile | Spring-native, Simple | Less flexible, Limited conditional logic |
| Factory class | Explicit, Testable | Manual dependency management, Not Spring-aware |
| if/else in constructor | Direct control | Tight coupling, Hard to test, Violates SRP |

---

## 🏗️ Complete Architecture Diagram

```
┌──────────────────────────────────────────────────────┐
│           Application Flow with @Configuration       │
├──────────────────────────────────────────────────────┤
│                                                      │
│  1. Spring Boot Startup                            │
│     ↓                                                │
│  2. Read application.properties                    │
│     → app.repo.type=jpa                            │
│     ↓                                                │
│  3. Component Scanning (@ComponentScan)            │
│     → Finds @Configuration classes                 │
│     → Finds @Service classes                       │
│     ↓                                                │
│  4. Process @Configuration Class                   │
│     ├─ RepositoryConfig                            │
│     │  ├─ @Bean jdbcRepo() (@ConditionalOnProperty)│
│     │  │  → app.repo.type==jdbc? ❌ SKIP          │
│     │  │                                            │
│     │  └─ @Bean jpaRepo() (@ConditionalOnProperty)│
│     │     → app.repo.type==jpa? ✅ CREATE         │
│     │     → Creates JPAUserRepository bean         │
│     ↓                                                │
│  5. Dependency Resolution                          │
│     UserService needs UserRepository              │
│     → Available bean: JPAUserRepository            │
│     → INJECT! ✓                                    │
│     ↓                                                │
│  6. Application Ready                              │
│     MyDataApplication.run() →                      │
│     UserService.getUsers() →                       │
│     JPAUserRepository.getUsers() →                 │
│     Returns List<UserVO> ✓                         │
│                                                      │
└──────────────────────────────────────────────────────┘
```

---

## 💡 @ConditionalOnProperty Effectiveness

### **Why It's Effective:**

```java
@ConditionalOnProperty(
    name = "app.repo.type",      // ✓ Clear property name
    havingValue = "jpa",          // ✓ Explicit expected value
    matchIfMissing = true         // ✓ Smart default behavior
)
public UserRepository jpaRepo(EntityManager em) {
    return new JPAUserRepository(em);
}
```

**Key Benefits:**

1. **Declarative** - Intention is clear from annotation
2. **Centralized** - All bean creation in one place
3. **Testable** - Easy to test with different properties
4. **Flexible** - Condition logic in annotation, not code
5. **Type-Safe** - No magic strings in bean references
6. **Discoverable** - IDEs can help navigate beans

### **Supported Condition Types:**

```java
// Exact match
@ConditionalOnProperty(name = "app.repo.type", havingValue = "jpa")

// Default if missing
@ConditionalOnProperty(name = "app.repo.type", havingValue = "jpa", matchIfMissing = true)

// Property exists
@ConditionalOnProperty(name = "app.repo.type")

// Property NOT set
@ConditionalOnProperty(name = "app.repo.type", matchIfMissing = false)

// Multiple properties
@ConditionalOnProperties({
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jpa"),
    @ConditionalOnProperty(name = "app.db.enabled", havingValue = "true")
})
```

---

## 🚀 Getting Started

### **Prerequisites**

- Java 17+
- Maven 3.8+
- PostgreSQL 12+
- Spring Boot 3.4.12

### **Installation & Configuration**

1. **Clone & Setup:**
```bash
git clone https://github.com/rahulshivsharan/solidPatternsSpringBootJDBCJPA03.git
cd solidPatternsSpringBootJDBCJPA03
```

2. **Database Setup:**
```sql
CREATE TABLE userstbl (
    id INTEGER PRIMARY KEY,
    username VARCHAR(100),
    password VARCHAR(100)
);

INSERT INTO userstbl VALUES 
(1, 'rahul', 'password1'),
(2, 'john', 'password2');
```

3. **Configure application.properties:**
```properties
# Choose one: jdbc or jpa
app.repo.type=jpa

spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=rahul
```

4. **Build & Run:**
```bash
mvn clean install
mvn spring-boot:run
```

### **Switch Implementations:**

```properties
# Switch to JDBC
app.repo.type=jdbc

# Switch to JPA (default)
app.repo.type=jpa

# No code changes needed! ✓
```

---

## 💻 Code Examples

### **@Configuration Class (The Heart):**

```java
@Configuration
public class RepositoryConfig {
    
    // ✓ Explicitly create JDBC bean when configured
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jdbc")
    public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate) {
        return new JDBCUserRepository(jdbcTemplate);
    }
    
    // ✓ Explicitly create JPA bean when configured (or by default)
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jpa", matchIfMissing = true)
    public UserRepository jpaRepo(EntityManager em) {
        return new JPAUserRepository(em);
    }
}
```

### **JDBC Implementation (No @Repository):**

```java
// ✓ Plain class - instantiated by @Configuration, not Spring stereotype
public class JDBCUserRepository implements UserRepository {
    
    private final JdbcTemplate jdbcTemplate;
    
    // ✓ Constructor injection
    public JDBCUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    @Override
    public List<UserVO> getUsers() {
        try {
            String sql = "select id, username, password from userstbl";
            return jdbcTemplate.query(sql, new UserRowMapper());
        } catch(Exception e) {
            throw new UserRepositoryException("Failed to fetch users", e);
        }
    }
}
```

### **Service Layer (Profile Agnostic):**

```java
@Service
public class UserService {
    
    private final UserRepository repo;  // Interface-based dependency
    
    // ✓ Spring injects the active profile's bean
    public UserService(UserRepository repo) {
        this.repo = repo;
    }
    
    @Transactional
    public List<UserVO> getUsers() {
        return repo.getUsers();  // Works with JDBC or JPA
    }
}
```

---

## 🎨 Design Patterns Used

| Pattern | Class | Purpose |
|---------|-------|---------|
| **Factory** | `RepositoryConfig` | Creates beans conditionally |
| **Strategy** | `UserRepository` + impls | Multiple data access strategies |
| **Dependency Injection** | Spring `@Bean`, constructor | Loose coupling |
| **Conditional Bean Registration** | `@ConditionalOnProperty` | Dynamic bean selection |
| **Data Transfer Object** | `UserVO` | Data transfer between layers |
| **Repository** | `*Repository` | Data access abstraction |
| **Service** | `UserService` | Business logic layer |
| **Exception Wrapping** | `UserRepositoryException` | Custom exceptions |

---

## 🔧 Code Improvements Required

### **Issue 1: Missing @PersistenceContext Annotation**

**Problem:** JPAUserRepository constructor injection should use @PersistenceContext for consistency.

**Current Code:**
```java
public class JPAUserRepository implements UserRepository {
    private EntityManager em;
    
    public JPAUserRepository(EntityManager em) {
        this.em = em;
    }
}
```

**Recommended Fix:**
```java
public class JPAUserRepository implements UserRepository {
    @PersistenceContext
    private EntityManager em;  // More explicit for JPA
    
    public JPAUserRepository() {}  // For framework instantiation
    
    // Override with constructor for testing
    public JPAUserRepository(EntityManager em) {
        this.em = em;
    }
}
```

---

### **Issue 2: Incomplete UserRepository Interface**

**Problem:** `saveUser()` has no parameter - incomplete CRUD.

**Current Code:**
```java
public interface UserRepository {
    void saveUser();
    List<UserVO> getUsers();
}
```

**Recommended Fix:**
```java
public interface UserRepository {
    // Read operations
    List<UserVO> getUsers();
    UserVO getUserById(Integer id);
    
    // Write operations
    void saveUser(UserVO user);
    void updateUser(UserVO user);
    void deleteUser(Integer id);
}
```

---

### **Issue 3: Missing Exception Handling in JPAUserRepository**

**Problem:** No exception handling in JPAUserRepository.

**Current Code:**
```java
public List<UserVO> getUsers() {
    TypedQuery<UserEntity> query = em.createQuery(
        "select u from UserEntity u", 
        UserEntity.class
    ); 
    List<UserEntity> userList = query.getResultList();
    
    return userList.stream()
        .map(entity -> new UserVO(entity))
        .collect(Collectors.toList());
}
```

**Recommended Fix:**
```java
public List<UserVO> getUsers() {
    try {
        TypedQuery<UserEntity> query = em.createQuery(
            "select u from UserEntity u", 
            UserEntity.class
        ); 
        List<UserEntity> userList = query.getResultList();
        
        return userList.stream()
            .map(UserVO::new)
            .collect(Collectors.toList());
    } catch(Exception e) {
        throw new UserRepositoryException("Failed to fetch users from JPA", e);
    }
}
```

---

### **Issue 4: Typo in Application Log**

**Problem:** "Fetcing uder data" typo in MyDataApplication.

**Current Code:**
```java
System.out.println("---- Fetcing uder data -----");
```

**Recommended Fix:**
```java
System.out.println("---- Fetching user data -----");
```

---

### **Issue 5: Unused @Qualifier in UserService**

**Problem:** UserService imports @Qualifier but doesn't use it.

**Current Code:**
```java
import org.springframework.beans.factory.annotation.Qualifier;
// ... but not used in class
```

**Recommended Fix:**
```java
// Remove the unused import
// The @Configuration handles bean selection, not @Qualifier
```

---

### **Issue 6: Add Logging for Configuration Selection**

**Problem:** No visibility into which bean is actually selected.

**Recommended Addition:**
```java
@Configuration
@Slf4j  // Add Lombok or use Logger
public class RepositoryConfig {
    
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jdbc")
    public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate) {
        log.info("✓ Initializing JDBC Repository Implementation");
        return new JDBCUserRepository(jdbcTemplate);
    }
    
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jpa", matchIfMissing = true)
    public UserRepository jpaRepo(EntityManager em) {
        log.info("✓ Initializing JPA Repository Implementation");
        return new JPAUserRepository(em);
    }
}
```

---

### **Issue 7: Missing Property Validation**

**Problem:** No validation if invalid `app.repo.type` is provided.

**Recommended Solution:**
```java
@Component
@ConditionalOnProperty(name = "app.repo.type")
public class RepositoryConfigValidator {
    
    public RepositoryConfigValidator(
        @Value("${app.repo.type:jpa}") String repoType) {
        
        if (!List.of("jdbc", "jpa").contains(repoType.toLowerCase())) {
            throw new IllegalArgumentException(
                "Invalid app.repo.type: " + repoType + 
                ". Must be 'jdbc' or 'jpa'"
            );
        }
        log.info("Repository type: {}", repoType);
    }
}
```

---

### **Issue 8: Add Method Contracts**

**Problem:** Missing `@Transactional` on write operations.

**Recommended Fix:**
```java
public interface UserRepository {
    // Read operations (no transaction needed)
    List<UserVO> getUsers();
    UserVO getUserById(Integer id);
    
    // Write operations (transaction required)
    @Transactional
    void saveUser(UserVO user);
    
    @Transactional
    void updateUser(UserVO user);
    
    @Transactional
    void deleteUser(Integer id);
}
```

---

### **Issue 9: Consider @Primary Annotation**

**Problem:** If both beans somehow get created, there's no @Primary.

**Recommended Addition:**
```java
@Configuration
public class RepositoryConfig {
    
    @Bean
    @Primary  // ← Fallback if multiple beans matched
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jpa", matchIfMissing = true)
    public UserRepository jpaRepo(EntityManager em) {
        return new JPAUserRepository(em);
    }
    
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jdbc")
    public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate) {
        return new JDBCUserRepository(jdbcTemplate);
    }
}
```

---

### **Issue 10: Add ConfigurationProperties Class**

**Problem:** Property name is a magic string.

**Recommended Addition:**
```java
@Configuration
@ConfigurationProperties(prefix = "app")
@Data
@Validated
public class AppConfig {
    
    @NotBlank(message = "app.repo.type cannot be blank")
    @Pattern(regexp = "jdbc|jpa", message = "app.repo.type must be 'jdbc' or 'jpa'")
    private String repoType = "jpa";
}

// Then use in config:
@Configuration
public class RepositoryConfig {
    
    @Bean
    @ConditionalOnProperty(name = "app.repo.type", havingValue = "jdbc")
    public UserRepository jdbcRepo(JdbcTemplate jdbcTemplate, AppConfig config) {
        log.info("Creating {} repository", config.getRepoType());
        return new JDBCUserRepository(jdbcTemplate);
    }
}
```

---

## ✅ SOLID Compliance Scorecard

```
┌──────────────────────────────────────────┐
│ SOLID Principles Assessment              │
├──────────────────────────────────────────┤
│ S - Single Responsibility      ████████████░░ 9/10
│ O - Open/Closed                █████████░░░░ 9/10
│ L - Liskov Substitution        ████████████░░ 9/10
│ I - Interface Segregation      ████████░░░░░ 8/10
│ D - Dependency Inversion       ████████████░░ 9/10
├──────────────────────────────────────────┤
│ Overall SOLID Score            ███████░░░░░░ 8.8/10
└──────────────────────────────────────────┘
```

---

## 📊 Improvements Summary Table

| Issue | Priority | Difficulty | Impact | Fix Time |
|-------|----------|-----------|--------|----------|
| Incomplete CRUD in interface | 🔴 High | Easy | Medium | 10 min |
| Missing exception handling (JPA) | 🔴 High | Easy | High | 5 min |
| No logging in configuration | 🟡 Medium | Easy | Medium | 10 min |
| Property validation | 🟡 Medium | Medium | High | 20 min |
| ConfigurationProperties class | 🟡 Medium | Medium | High | 30 min |
| Typos in messages | 🟢 Low | Easy | Low | 2 min |
| Unused imports | 🟢 Low | Easy | Low | 2 min |

---

## 🎯 Advanced Configuration Features

### **Profile-Specific Properties Files:**

Create separate files for each configuration:

**application-jdbc.properties:**
```properties
spring.datasource.max-idle=10
spring.datasource.pool-name=HikariPool-JDBC
```

**application-jpa.properties:**
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

---

## 🧪 Testing Different Configurations

### **Test with JDBC:**
```bash
mvn test -Dapp.repo.type=jdbc
```

### **Test with JPA:**
```bash
mvn test -Dapp.repo.type=jpa
```

### **Unit Test Example:**
```java
@SpringBootTest(properties = "app.repo.type=jdbc")
class UserServiceJDBCTest {
    
    @Autowired
    private UserService service;
    
    @Autowired
    private UserRepository repository;
    
    @Test
    void verifyJDBCRepositoryInjected() {
        assertThat(repository).isInstanceOf(JDBCUserRepository.class);
    }
}
```

---

## 📚 References

- [Spring @Configuration](https://spring.io/blog/2011/06/10/spring-3-1-m1-introducing-component-scan/)
- [ConditionalOnProperty](https://docs.spring.io/spring-boot/docs/current/api/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html)
- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)
- [Factory Pattern](https://refactoring.guru/design-patterns/factory-method)

---

## 📄 License

Open source for educational purposes.

---

## 👨‍💻 Author

**Rahul Shivsharan**

---

**Last Updated:** 2026-05-23  
**SOLID Score:** 8.8/10 ✅  
**Spring Boot Version:** 3.4.12  
**Java Version:** 17+  
**Key Feature:** @Configuration-Based Factory Pattern 🎯
