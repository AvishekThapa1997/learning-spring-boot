# Spring Core — Learning Notes

## 1. Annotation-based bean registration

Spring supports explicit bean registration and component scanning.

### Explicit registration with `@Bean`

A method annotated with `@Bean` declares an object for Spring to manage:

```java
@Bean
public BankingService bankingService(AccountRepository accountRepository) {
    return new BankingService(accountRepository);
}
```

The returned object becomes a Spring bean. By default, the method name is its bean name.

### Component scanning

`@Component` marks a class as a candidate for automatic bean registration. It does not, by itself, make Spring scan the project.

`@ComponentScan` tells Spring where to search:

```java
@Configuration
@ComponentScan(basePackages = "com.learning")
public class BankConfig {
}
```

Without an explicit package, `@ComponentScan` scans the package containing the configuration class and its subpackages—not sibling packages.

### Stereotype annotations

| Annotation | Intended responsibility |
|---|---|
| `@Component` | Generic Spring-managed component |
| `@Service` | Business/service layer |
| `@Repository` | Persistence/data-access layer |

`@Service` and `@Repository` are specialized forms of `@Component`. All three support component scanning. `@Repository` also participates in Spring's persistence exception-translation infrastructure when configured.

Use the annotation that communicates the class's role:
- `BankingService` → `@Service`
- `InMemoryAccountRepository` → `@Repository`

Avoid registering the same class through both component scanning and an explicit `@Bean` method with the same bean name. This can cause a bean-definition name conflict; Spring does not merge the definitions.

It is valid to mix approaches—for example, component scanning for services and repositories, and `@Bean` methods for objects requiring explicit construction.

## 2. Constructor injection

Spring resolves constructor dependencies by type.

- With exactly one constructor, Spring can use it for injection without `@Autowired` (Spring Framework 4.3+).
- With multiple constructors, mark the intended injection constructor with `@Autowired`, or otherwise configure construction so Spring can determine which to use.
- If multiple beans match a dependency type, use `@Primary` or `@Qualifier`.
- If only one bean matches, `@Primary` is unnecessary.

### Why constructor injection?

Constructor injection makes required dependencies explicit and allows them to be `final`:

```java
@Service
public class BankingService {
    private final AccountRepository accountRepository;

    public BankingService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
}
```

Ordinary field injection happens after object construction, so a field injected that way cannot be initialized as `final`.

## 3. Bean scopes

A bean's scope determines how Spring resolves instances.

### Singleton — default scope

Spring maintains one singleton instance per bean per application context.

```java
ScopeDemoBean bean1 = context.getBean(ScopeDemoBean.class);
ScopeDemoBean bean2 = context.getBean(ScopeDemoBean.class);

System.out.println(bean1 == bean2); // true
```

Singleton means one instance per Spring container, not one instance globally in the JVM.

### Prototype

Use `@Scope("prototype")` to have Spring create a new instance whenever the bean is resolved:

```java
@Component
@Scope("prototype")
public class ScopeDemoBean {
}
```

Repeated direct lookups return different instances:

```java
ScopeDemoBean bean1 = context.getBean(ScopeDemoBean.class);
ScopeDemoBean bean2 = context.getBean(ScopeDemoBean.class);

System.out.println(bean1 == bean2); // false
```

Spring creates and initializes prototype beans, but does not manage their destruction callbacks after handing them to the caller. The caller is responsible for cleaning up resources held by prototype instances.

## 4. Singleton–prototype dependency problem

If a singleton constructor-injects a prototype bean, Spring resolves that prototype dependency when it creates the singleton.

The singleton then retains that injected instance. Retrieving the singleton again does not cause its prototype dependency to be recreated.

**Key point:** Prototype scope does not automatically mean a new dependency instance on every use by a singleton.

## 5. `ObjectProvider`

`ObjectProvider<T>` gives a bean a way to ask the Spring container to resolve another bean on demand.

```java
@Component
public class SingletonBean {
    private final ObjectProvider<ScopeDemoBean> provider;

    public SingletonBean(ObjectProvider<ScopeDemoBean> provider) {
        this.provider = provider;
    }

    public ScopeDemoBean getNewInstance() {
        return provider.getObject();
    }
}
```

Each `getObject()` call asks Spring to resolve the bean at that moment.

| Scope of `ScopeDemoBean` | Repeated `getObject()` calls |
|---|---|
| Singleton | Same instance |
| Prototype | New instance each time |

`ObjectProvider` does not create objects itself and does not determine scope. It delegates resolution to Spring; the bean's scope determines whether an instance is reused or created.

This is useful when a long-lived singleton needs fresh prototype instances on demand.

## 6. Web-specific scopes

Spring also provides `request`, `session`, `application`, and `websocket` scopes. These are intended for web-aware application contexts and are outside our current standalone banking application.

## 7. Spring Core properties vs Spring Boot YAML

Spring Core supports loading `.properties` files using `@PropertySource`.

Example `bank.properties`:

```properties
bank.initial-balance=1000.00
bank.currency=INR
```

Spring Framework Core does not natively parse YAML through `@PropertySource`; a plain Spring Core application needs additional parsing/configuration for YAML.

Spring Boot provides built-in YAML configuration support, so we'll use `application.yml` when we reach Spring Boot.

**Next topic:** Load `bank.properties` using `@PropertySource`, then understand Spring's `Environment` abstraction and how to read configured values.

---

## Practical reminders

- `@Component` marks a class; `@ComponentScan` defines where Spring searches.
- One matching bean can be injected by type without `@Primary`.
- `@Primary` and `@Qualifier` resolve ambiguity when multiple candidates match.
- Constructor injection supports required, `final` dependencies.
- Singleton is the default scope; prototype creates a new instance on each container resolution.
- A prototype injected directly into a singleton is resolved when that singleton is created.
- `ObjectProvider` enables on-demand resolution; the bean's scope still controls instance reuse.
