# Spring Core --- IoC and Dependency Injection

## 1. Project overview

-   **Project:** `spring-ioc-banking`
-   **Root package:** `com.learning`
-   **Java:** 21
-   **Build:** Maven
-   **Spring Framework:** 6.2.15
-   **Dependencies:** `spring-context`, `jakarta.annotation-api`
-   Standalone Spring Core application; no Spring Boot or Spring Web.

### Maven dependencies

``` xml
<properties>
    <maven.compiler.release>21</maven.compiler.release>
    <spring.version>6.2.15</spring.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>${spring.version}</version>
    </dependency>
    <dependency>
        <groupId>jakarta.annotation</groupId>
        <artifactId>jakarta.annotation-api</artifactId>
        <version>2.1.1</version>
    </dependency>
</dependencies>
```

## 2. Dependency Injection (DI)

Dependency Injection means an object receives its dependencies from
outside instead of creating them itself.

### Without DI

``` java
public class BankingService {
    private final AccountRepository repository =
            new InMemoryAccountRepository();
}
```

The service creates its own dependency, coupling it to that
implementation.

### Constructor injection

``` java
public class BankingService {
    private final AccountRepository repository;

    public BankingService(AccountRepository repository) {
        this.repository = repository;
    }
}
```

The dependency is supplied from outside. The service depends on the
`AccountRepository` abstraction rather than a concrete implementation.

### Dependency Inversion Principle

High-level business logic should depend on abstractions, not concrete
implementations.

``` text
BankingService
      |
      v
AccountRepository (interface)
      |
      +----------------------+
      |                      |
      v                      v
InMemoryAccountRepository  DatabaseAccountRepository
```

The repository implementation can change without changing the business
logic.

## 3. Inversion of Control (IoC)

IoC means transferring control of object creation and dependency
management to an external container or framework.

In traditional Java, application code creates objects and wires
dependencies. With Spring IoC, the container creates beans, resolves
dependencies, injects them, and manages their lifecycle.

A **bean** is an object managed by the Spring container.

## 4. Java-based configuration

### `@Configuration`

Marks a class as a source of bean definitions.

``` java
@Configuration
public class BankConfig {
}
```

### `@Bean`

Marks a method whose returned object should be registered as a Spring
bean.

``` java
@Configuration
public class BankConfig {

    @Bean
    public AccountRepository accountRepository() {
        return new InMemoryAccountRepository();
    }
}
```

By default, the method name becomes the bean name: `accountRepository`.

### Method-parameter injection

``` java
@Bean
public BankingService bankingService(
        AccountRepository accountRepository) {
    return new BankingService(accountRepository);
}
```

Spring resolves the dependency and supplies it as the method argument.

## 5. `AnnotationConfigApplicationContext`

This `ApplicationContext` implementation supports Java-based
configuration.

``` java
AnnotationConfigApplicationContext context =
        new AnnotationConfigApplicationContext(BankConfig.class);
```

Creating the context processes the configuration, registers bean
definitions, creates eagerly initialized singleton beans, and resolves
dependencies.

### Retrieve by type

``` java
BankingService service =
        context.getBean(BankingService.class);
```

### Retrieve by name

``` java
BankingService service =
        (BankingService) context.getBean("bankingService");
```

Name-based lookup returns `Object`, so a cast is needed.

### Close the context

``` java
context.close();
```

Closing the context initiates Spring-managed bean destruction.

## 6. Singleton scope

By default, Spring beans use singleton scope: one instance per bean
definition per application context.

``` java
BankingService first =
        context.getBean(BankingService.class);
BankingService second =
        context.getBean(BankingService.class);

System.out.println(first == second); // true
```

This is not the same as the traditional Singleton design pattern: -
Spring singleton is managed by the container and is per bean definition
per context. - A traditional Singleton class controls its own instance,
commonly one per JVM.

Separate Spring contexts can have separate instances of the same bean
definition.

## 7. Full configuration proxying

With a full `@Configuration` class, Spring enhances the configuration
class using CGLIB by default.

``` java
@Configuration
public class BankConfig {

    @Bean
    public AccountRepository accountRepository() {
        return new InMemoryAccountRepository();
    }

    @Bean
    public BankingService bankingService() {
        return new BankingService(accountRepository());
    }
}
```

The call to `accountRepository()` from another `@Bean` method is
intercepted. Spring returns the managed bean according to its scope,
rather than creating another singleton instance.

### `proxyBeanMethods = false`

``` java
@Configuration(proxyBeanMethods = false)
public class BankConfig {
}
```

With proxying disabled, a direct call to another `@Bean` method is an
ordinary Java method call and may create another object.

### Preferred approach

``` java
@Bean
public BankingService bankingService(
        AccountRepository accountRepository) {
    return new BankingService(accountRepository);
}
```

Method-parameter injection makes dependencies explicit and does not rely
on configuration-class method interception.

**Remember:** `@Bean` registers objects with Spring; configuration-class
proxying controls interception of direct calls between `@Bean` methods.

## 8. Multiple beans of the same type

Suppose two beans implement `AccountRepository`:

``` java
@Bean
public AccountRepository inMemoryAccountRepository() {
    return new InMemoryAccountRepository();
}

@Bean
public AccountRepository databaseAccountRepository() {
    return new DatabaseAccountRepository();
}
```

This injection is ambiguous:

``` java
@Bean
public BankingService bankingService(AccountRepository repository) {
    return new BankingService(repository);
}
```

Spring finds two candidates and may throw
`NoUniqueBeanDefinitionException`.

Requesting a concrete type can resolve the dependency if exactly one
matching bean exists:

``` java
@Bean
public BankingService bankingService(
        DatabaseAccountRepository repository) {
    return new BankingService(repository);
}
```

However, keeping business logic dependent on the interface is generally
preferable.

## 9. `@Primary`

`@Primary` marks the preferred candidate when multiple beans match a
type-based dependency.

``` java
@Bean
@Primary
public AccountRepository inMemoryAccountRepository() {
    return new InMemoryAccountRepository();
}

@Bean
public AccountRepository databaseAccountRepository() {
    return new DatabaseAccountRepository();
}
```

An unqualified `AccountRepository` dependency receives the in-memory
implementation.

-   `@Primary` does not remove other beans.
-   Both beans remain registered.
-   It establishes the default candidate for type-based resolution.

It also applies to:

``` java
context.getBean(AccountRepository.class);
```

It does not change explicit name-based lookup:

``` java
context.getBean("databaseAccountRepository");
```

## 10. `@Qualifier`

`@Qualifier` explicitly identifies the bean to inject.

``` java
@Bean
public BankingService bankingService(
        @Qualifier("databaseAccountRepository")
        AccountRepository repository) {
    return new BankingService(repository);
}
```

Import:

``` java
import org.springframework.beans.factory.annotation.Qualifier;
```

The database implementation is selected even if the in-memory
implementation is marked `@Primary`.

  -----------------------------------------------------------------------
  `@Primary`                          `@Qualifier`
  ----------------------------------- -----------------------------------
  Establishes a default candidate     Explicitly narrows/selects a
                                      candidate

  Used when multiple candidates match Identifies the required candidate

  Can be overridden by a qualifier    Takes precedence over the primary
                                      preference
  -----------------------------------------------------------------------

**Remember:** `@Primary` means default choice; `@Qualifier` means
explicit choice.

## 11. Bean lifecycle

Spring manages bean initialization and destruction callbacks.

### `@PostConstruct`

Runs during bean initialization, after dependency injection.

``` java
import jakarta.annotation.PostConstruct;

@PostConstruct
public void initialize() {
    System.out.println("Repository initialized");
}
```

Typical uses include initializing resources and validating
configuration.

### `@PreDestroy`

Runs when Spring destroys the managed bean.

``` java
import jakarta.annotation.PreDestroy;

@PreDestroy
public void destroy() {
    System.out.println("Repository destroyed");
}
```

Typical uses include closing connections and releasing resources.

### Lifecycle sequence

``` text
Spring creates bean
       |
       v
Constructor executes
       |
       v
Dependencies injected
       |
       v
@PostConstruct executes
       |
       v
Bean available for use
       |
       v
Application context closes
       |
       v
@PreDestroy executes
```

### Spring lifecycle vs. garbage collection

Spring manages bean lifecycle callbacks; the JVM manages garbage
collection.

-   `context.close()` initiates Spring's destruction callbacks.
-   Garbage collection does not invoke `@PreDestroy`.
-   Setting an application-level reference to `null` does not make a
    singleton bean collectible while the Spring context still holds its
    reference.

### Context management with try-with-resources

``` java
try (var context =
        new AnnotationConfigApplicationContext(BankConfig.class)) {

    BankingService service =
            context.getBean(BankingService.class);

    // Application logic
}
```

`AnnotationConfigApplicationContext` implements `AutoCloseable`, so Java
closes it when execution leaves the try block, including when an
exception occurs.

## 12. Practical observations

During the project experiments:

1.  Two beans of the same interface caused
    `NoUniqueBeanDefinitionException`.
2.  `@Primary` resolved the ambiguity by selecting the default
    candidate.
3.  `@Qualifier` explicitly selected a bean even when another bean was
    primary.
4.  Two `@Bean` methods each returning `new InMemoryAccountRepository()`
    created two separate objects.
5.  `@PostConstruct` and `@PreDestroy` began working after reloading the
    VS Code window and refreshing Maven dependencies.
6.  The Jakarta Annotations API dependency is needed for the Jakarta
    lifecycle annotations used in this project.

## 13. Revision checklist

-   [x] Dependency Injection
-   [x] Constructor injection
-   [x] Dependency Inversion Principle
-   [x] Inversion of Control
-   [x] Spring IoC container and beans
-   [x] `@Configuration` and `@Bean`
-   [x] `AnnotationConfigApplicationContext`
-   [x] Bean retrieval by name and type
-   [x] Singleton scope
-   [x] Full configuration proxying
-   [x] `proxyBeanMethods = false`
-   [x] Multiple beans of the same type
-   [x] `@Primary` and `@Qualifier`
-   [x] `@PostConstruct` and `@PreDestroy`
-   [x] Spring bean destruction vs. JVM garbage collection

## 14. Next topics

Continue with annotation-based configuration:

1.  `@Component` --- registering a class as a Spring bean.
2.  `@ComponentScan` --- discovering beans automatically.
3.  `@Service` and `@Repository` --- specialized component annotations.
4.  Constructor injection with component scanning.
5.  Dependency resolution during component scanning.
6.  Singleton and prototype scopes.
7.  Configuration and environment management.

After these fundamentals, move to Spring Boot and understand how it
builds on Spring Core.

## Core principle

Spring IoC is fundamentally about managing object creation, dependency
resolution, and bean lifecycle. Spring Boot builds on these capabilities
and reduces the amount of configuration developers need to write.
